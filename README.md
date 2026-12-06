# regional-preferences

Kotlin Multiplatform library for reading **OS-level regional preferences**
(measurement system, first day of week, calendar type, and number separators)
without bundling CLDR data or JNI/JNA binaries.

## Why

Mobile OSes expose user-configurable regional preferences, but Desktop JVM
misses most of them:

- **Linux:** The JDK builds its format locale from `LC_CTYPE` and ignores
  `LC_MEASUREMENT`, `LC_NUMERIC`, and `LC_TIME`.
- **macOS and Windows:** The default JDK locale provider uses bundled CLDR data
  and ignores user overrides from System Settings or Control Panel unless
  `-Djava.locale.providers=HOST` is set process-wide (which still does not
  expose measurement systems or Linux categories).

Existing Kotlin Multiplatform locale libraries look up CLDR defaults from a
locale tag rather than querying the operating system. `regional-preferences`
calls the platform's own APIs directly — using JDK 25+ `java.lang.foreign` (FFM)
on Desktop JVM and native platform APIs everywhere else.

## Contract

Every reader follows the same rule:

- Returns what the operating system or runtime reports for the active regional
  format (incorporating user overrides wherever the platform supports them).
- Returns `null` when the platform exposes no API for that preference or the
  underlying query fails. Readers never throw.
- Does not synthesize CLDR fallbacks behind your back. When you need a non-null
  default from an ISO 3166-1 alpha-2 region code, call `RegionDefaults`
  explicitly.

## Installation

### Gradle (Kotlin Multiplatform)

```kotlin
kotlin {
  sourceSets {
    commonMain.dependencies {
      implementation("dev.sargunv:regional-preferences:<version>")
    }
  }
}
```

### Requirements

- **Desktop JVM:** JDK 25 or newer. Because Desktop JVM calls native OS
  libraries through `java.lang.foreign` (FFM), pass
  `--enable-native-access=ALL-UNNAMED` (or your module name) to the JVM to avoid
  restricted-native-access warnings or errors.
- **Android:** `minSdk` 24 or newer.

## Usage

### Reading system preferences

Read all preferences as a snapshot or query individual fields to avoid calling
OS APIs you don't need:

```kotlin
import dev.sargunv.regionalpreferences.MeasurementSystem
import dev.sargunv.regionalpreferences.RegionDefaults
import dev.sargunv.regionalpreferences.SystemRegionalPreferences

val prefs = SystemRegionalPreferences.read()

// Or read a single preference:
val measurement: MeasurementSystem =
  SystemRegionalPreferences.measurementSystem()
    ?: RegionDefaults.measurementSystem(regionCode = "US")
```

### Observing changes

Subscribe to platform locale/preference change notifications using
`SystemRegionalPreferences.observe`:

```kotlin
val handle = SystemRegionalPreferences.observe { updated ->
  // React to updated RegionalPreferences
}
// Later, when done:
handle.close()
```

- **Apple (iOS and macOS Native):** observes
  `NSCurrentLocaleDidChangeNotification`.
- **Web (browser):** observes the `window` `languagechange` event.
- **Android:** listening for `Intent.ACTION_LOCALE_CHANGED` requires a
  `Context`, so use the Android extension
  `context.observeRegionalPreferences { ... }` (or, in Compose, read
  `LocalConfiguration.current.locales[0]` with
  `SystemRegionalPreferences.read(locale)`).
- **Desktop JVM, Linux Native, Windows Native, Node.js:** `observe` returns a
  no-op handle.

### Types

- `RegionalPreferences` — Immutable snapshot containing nullable fields:
  - `measurementSystem: MeasurementSystem?` — `Metric`, `Us`, or `Uk`.
  - `firstDayOfWeek: DayOfWeek?` — `Monday` through `Sunday` (ISO-8601 order).
  - `calendarType: CalendarType?` — Value class wrapping a lowercase Unicode BCP
    47 calendar identifier (`-u-ca-`), normalized across platforms, with
    companion constants (`CalendarType.Gregorian` (`"gregory"`), `Buddhist`,
    `Chinese`, `Coptic`, `Dangi`, `Ethiopic`, `EthiopicAmeteAlem`, `Hebrew`,
    `Indian`, `Islamic`, `IslamicCivil`, `IslamicRgsa`, `IslamicTbla`,
    `IslamicUmalqura`, `Iso8601`, `Japanese`, `Persian`, `Roc`).
  - `numberSeparators: NumberSeparators?` — `decimal` (always non-empty) and
    `grouping` (may be empty if the locale disables digit grouping).
- `RegionDefaults` — Pure Kotlin fallbacks keyed by case-insensitive ISO 3166-1
  alpha-2 territory code (`"US"`, `"GB"`, `"DE"`, etc.):
  - `RegionDefaults.measurementSystem(regionCode)` (defaults to `Metric`)
  - `RegionDefaults.firstDayOfWeek(regionCode)` (defaults to `Monday`)
  - `RegionDefaults.calendarType(regionCode)` (defaults to `Gregorian`)

### Android helpers

- `SystemRegionalPreferences.read(locale: java.util.Locale)` — Reads preferences
  for a specific `Locale` (for example `LocalConfiguration.current.locales[0]`
  in Compose instead of `Locale.getDefault()`).
- `Context.observeRegionalPreferences(onChange)` — Registers a
  `BroadcastReceiver` for `Intent.ACTION_LOCALE_CHANGED` and returns an
  `AutoCloseable` handle to unregister it.

## Platform Support & System APIs

| Platform               | Measurement | First day | Calendar | Separators |  Observe  |
| ---------------------- | :---------: | :-------: | :------: | :--------: | :-------: |
| Android                |   API 28+   |    Yes    |   Yes    |    Yes     | `Context` |
| Apple (Native)         |     Yes     |    Yes    |   Yes    |    Yes     |    Yes    |
| macOS (JVM)            |     Yes     |    Yes    |   Yes    |    Yes     |     —     |
| Linux (JVM & Native)   | Metric / US |    Yes    |    —     |    Yes     |     —     |
| Windows (JVM & Native) | Metric / US |    Yes    |   Yes    |    Yes     |     —     |
| Web (`js` / `wasmJs`)  |      —      |  `Intl`   |  `Intl`  |   `Intl`   |  Browser  |

### Measurement system

- **Android:** `android.icu.util.LocaleData.getMeasurementSystem` (API 28+;
  returns `null` on API 24–27).
- **Apple (Native & macOS JVM):**
  `NSLocale.currentLocale.objectForKey(NSLocaleMeasurementSystem)`.
- **Linux (JVM & Native):** `nl_langinfo_l(_NL_MEASUREMENT_MEASUREMENT)` under
  `LC_MEASUREMENT`. Distinguishes `Metric` (`1`) and `Us` (`2`) only; glibc has
  no `Uk` value.
- **Windows (JVM & Native):**
  `GetLocaleInfoEx(LOCALE_NAME_USER_DEFAULT, LOCALE_IMEASURE | LOCALE_RETURN_NUMBER)`.
  Distinguishes `Metric` (`0`) and `Us` (`1`) only; Win32 has no `Uk` value.
- **Web (`js` / `wasmJs`):** `null` (browsers expose no measurement-system API;
  use `RegionDefaults.measurementSystem(...)`).

### First day of week

- **Android:** `androidx.core.text.util.LocalePreferences.getFirstDayOfWeek`.
- **Apple (Native & macOS JVM):** `NSCalendar.currentCalendar.firstWeekday`.
- **Linux (JVM & Native):** `nl_langinfo_l(_NL_TIME_WEEK_1STDAY)` +
  `nl_langinfo_l(_NL_TIME_FIRST_WEEKDAY)` under `LC_TIME`.
- **Windows (JVM & Native):**
  `GetLocaleInfoEx(LOCALE_NAME_USER_DEFAULT, LOCALE_IFIRSTDAYOFWEEK | LOCALE_RETURN_NUMBER)`.
- **Web (`js` / `wasmJs`):** `Intl.Locale.prototype.getWeekInfo().firstDay`
  (falls back to the legacy `weekInfo` getter; returns `null` on older runtimes
  that lack both).

### Calendar type

Identifiers from every platform are normalized to lowercase Unicode BCP 47
`-u-ca-` IDs (for example `"gregorian"` → `"gregory"`).

- **Android:** `androidx.core.text.util.LocalePreferences.getCalendarType`.
- **Apple (Native & macOS JVM):** `NSLocale.currentLocale.calendarIdentifier`
  (maps `NSCalendarIdentifier*` strings to BCP 47 IDs).
- **Linux (JVM & Native):** `null` (glibc has no calendar preference).
- **Windows (JVM & Native):**
  `GetLocaleInfoEx(LOCALE_NAME_USER_DEFAULT, LOCALE_ICALENDARTYPE | LOCALE_RETURN_NUMBER)`
  (maps Win32 `CALID` integers to BCP 47 IDs).
- **Web (`js` / `wasmJs`):** `Intl.DateTimeFormat().resolvedOptions().calendar`.

### Number separators

- **Android:** `android.icu.text.DecimalFormatSymbols` (`decimalSeparatorString`
  / `groupingSeparatorString` on API 28+, `Char` properties on API 24–27).
- **Apple (Native & macOS JVM):** `NSLocale.currentLocale.decimalSeparator` and
  `groupingSeparator`.
- **Linux (JVM & Native):** `nl_langinfo_l(RADIXCHAR)` and
  `nl_langinfo_l(THOUSEP)` under `LC_NUMERIC`.
- **Windows (JVM & Native):** `GetLocaleInfoEx` with `LOCALE_SDECIMAL` and
  `LOCALE_STHOUSAND`.
- **Web (`js` / `wasmJs`):** `Intl.NumberFormat().formatToParts(1000000.1)`.

### Change notifications

- **Android:** `Context.observeRegionalPreferences` registers a
  `BroadcastReceiver` for `Intent.ACTION_LOCALE_CHANGED`.
- **Apple (Native):** `NSNotificationCenter` observing
  `NSCurrentLocaleDidChangeNotification`.
- **Web (browser):** `window` `languagechange` event.
- **Desktop JVM, Linux Native, Windows Native, Node.js:** `observe` returns a
  no-op handle.

### Platform notes

- **macOS JVM:** Calls `libobjc.A.dylib` and `Foundation.framework` directly
  over JDK 25+ FFM with no external native dependencies.
- **Linux:** Uses glibc's thread-safe `newlocale` / `nl_langinfo_l` /
  `freelocale` without mutating global process locale state. On non-glibc
  environments (such as musl) where `_NL_*` extensions are absent, unsupported
  queries return `null`. On JVM, environment-derived `LC_*` reads are cached for
  the process lifetime because the process environment is immutable.
- **Web:** Browsers do not expose raw OS preference APIs; ECMA-402 `Intl`
  returns the runtime's resolved regional values (reflecting OS settings where
  the browser exposes them and locale defaults otherwise).

## Supported targets

- Android (`minSdk` 24)
- Desktop JVM (JDK 25+: macOS, Linux, Windows)
- `iosArm64`, `iosSimulatorArm64`
- `macosArm64`
- `linuxX64`, `linuxArm64`
- `mingwX64`
- `js` (Browser & Node.js)
- `wasmJs` (Browser & Node.js)

## Non-goals

- Shipping CLDR tables or locale-aware formatting (numbers, dates, currencies,
  plurals, collation).
- Managing in-app language pickers or persistent key-value preferences.
- Coupling to UI frameworks such as Compose (consumers can wrap `observe` or
  Android `LocalConfiguration.current` directly).
- Supporting pre-FFM JVMs (below JDK 25).

## Development

Toolchains are managed with [mise](https://mise.jdx.dev):

```sh
mise install
mise run check          # Format & lint checks (dprint, jactionlint)
mise run fix            # Auto-format
mise run test:jvm       # Desktop JVM tests on this host OS
mise run test:android   # Android Robolectric host tests
mise run test:macos     # macOS ARM64 native tests
mise run test:ios       # iOS simulator tests
mise run test:linux     # Linux x64 native tests
mise run test:windows   # Windows MinGW x64 native tests
mise run test:js        # Kotlin/JS tests
mise run test:wasm      # Kotlin/Wasm tests
mise run api:check      # Verify public Kotlin ABI dumps
```

## License

ISC — see [LICENSE](LICENSE).
