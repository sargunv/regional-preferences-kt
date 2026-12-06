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
      implementation("dev.sargunv.regional-preferences:core:<version>")

      // Optional: Compose Multiplatform helper that re-reads on system changes
      implementation("dev.sargunv.regional-preferences:compose:<version>")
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

### Android explicit locale

On Android, `SystemRegionalPreferences.read(locale: java.util.Locale)` reads
preferences for a specific `Locale` (for example, `configuration.locales[0]`
instead of `Locale.getDefault()`).

### Compose Multiplatform (`:compose`)

```kotlin
import dev.sargunv.regionalpreferences.compose.rememberSystemRegionalPreferences

@Composable
fun ScaleBar() {
  val prefs = rememberSystemRegionalPreferences()
  // ...
}
```

On Android, `rememberSystemRegionalPreferences()` reads from
`LocalConfiguration.current` and recomposes on configuration changes. On Apple
targets, it observes `NSCurrentLocaleDidChangeNotification`. On JVM and Web, it
reads once per composition.

## Platform APIs & Behavior

| Preference             | Android                                                       | Apple (iOS/macOS Native & macOS JVM via FFM)                     | Linux (JVM FFM & Native glibc)                                               | Windows (JVM FFM & Native Win32)                                  | Web (`js` / `wasmJs`)                              |
| ---------------------- | ------------------------------------------------------------- | ---------------------------------------------------------------- | ---------------------------------------------------------------------------- | ----------------------------------------------------------------- | -------------------------------------------------- |
| **Measurement system** | `android.icu.util.LocaleData.getMeasurementSystem` (API 28+)  | `NSLocale.currentLocale.objectForKey(NSLocaleMeasurementSystem)` | `nl_langinfo_l(_NL_MEASUREMENT_MEASUREMENT)` (`LC_MEASUREMENT`)              | `GetLocaleInfoEx(LOCALE_IMEASURE \| LOCALE_RETURN_NUMBER)`        | `null`                                             |
| **First day of week**  | `androidx.core.text.util.LocalePreferences.getFirstDayOfWeek` | `NSCalendar.currentCalendar.firstWeekday`                        | `nl_langinfo_l(_NL_TIME_WEEK_1STDAY)` + `_NL_TIME_FIRST_WEEKDAY` (`LC_TIME`) | `GetLocaleInfoEx(LOCALE_IFIRSTDAYOFWEEK \| LOCALE_RETURN_NUMBER)` | `Intl.Locale.getWeekInfo().firstDay`               |
| **Calendar type**      | `androidx.core.text.util.LocalePreferences.getCalendarType`   | `NSLocale.currentLocale.calendarIdentifier`                      | `null`                                                                       | `GetLocaleInfoEx(LOCALE_ICALENDARTYPE \| LOCALE_RETURN_NUMBER)`   | `Intl.DateTimeFormat().resolvedOptions().calendar` |
| **Number separators**  | `android.icu.text.DecimalFormatSymbols`                       | `NSLocale.currentLocale.decimalSeparator` & `groupingSeparator`  | `nl_langinfo_l(RADIXCHAR)` & `THOUSEP` (`LC_NUMERIC`)                        | `GetLocaleInfoEx(LOCALE_SDECIMAL)` & `LOCALE_STHOUSAND`           | `Intl.NumberFormat().formatToParts(1000000.1)`     |

### Platform notes

- **Android:**
  - `LocaleData.getMeasurementSystem` requires API 28; on API 24–27
    `measurementSystem()` returns `null`.
  - `DecimalFormatSymbols.decimalSeparatorString` / `groupingSeparatorString`
    are used on API 28+, falling back to `Char` separators on API 24–27.
  - `LocalePreferences` returns `"gregorian"`, which is normalized to
    `CalendarType.Gregorian` (`"gregory"`).
- **Apple (Native & macOS JVM):**
  - macOS JVM invokes `libobjc.A.dylib` and `Foundation.framework` directly over
    FFM with no external native dependencies.
  - `NSCalendarIdentifier*` strings (such as `"gregorian"`, `"islamicTabular"`,
    `"republicOfChina"`) are normalized to Unicode BCP 47 `-u-ca-` identifiers.
- **Linux (JVM & Native):**
  - Uses glibc's thread-safe `newlocale` / `nl_langinfo_l` / `freelocale`
    without mutating global process locale state.
  - glibc's `LC_MEASUREMENT` distinguishes `Metric` (`1`) and `Us` (`2`) only;
    it has no `Uk` value, and glibc has no calendar-type preference (`null`).
  - On non-glibc environments (such as musl) where `_NL_*` extensions are
    absent, unsupported queries return `null`.
  - On JVM, environment-derived `LC_*` reads are cached for the process lifetime
    because the process environment is immutable.
- **Windows (JVM & Native):**
  - Calls `kernel32` `GetLocaleInfoEx` with `LOCALE_NAME_USER_DEFAULT`.
  - `LOCALE_IMEASURE` distinguishes `Metric` (`0`) and `Us` (`1`) only; it has
    no `Uk` value.
  - Win32 `CALID` integers are normalized to Unicode BCP 47 `-u-ca-`
    identifiers.
- **Web (`js` and `wasmJs`):**
  - Browsers do not expose raw OS preference APIs. ECMA-402 `Intl` returns the
    runtime's resolved regional values (reflecting OS settings where the browser
    exposes them and locale defaults otherwise).
  - `measurementSystem()` always returns `null`; resolve a fallback via
    `RegionDefaults.measurementSystem(...)` if needed.
  - `firstDayOfWeek()` uses `Intl.Locale.prototype.getWeekInfo()` (with fallback
    to the legacy `weekInfo` getter) and returns `null` on older runtimes that
    lack both.

## Supported targets

| Target                                       | `:core` | `:compose` |
| -------------------------------------------- | :-----: | :--------: |
| Android (`minSdk` 24)                        |   Yes   |    Yes     |
| Desktop JVM (JDK 25+: macOS, Linux, Windows) |   Yes   |    Yes     |
| `iosArm64`, `iosSimulatorArm64`              |   Yes   |    Yes     |
| `macosArm64`                                 |   Yes   |    Yes     |
| `linuxX64`, `linuxArm64`                     |   Yes   |     —      |
| `mingwX64`                                   |   Yes   |     —      |
| `js` (Browser & Node.js)                     |   Yes   |    Yes     |
| `wasmJs` (Browser & Node.js)                 |   Yes   |    Yes     |

## Non-goals

- Shipping CLDR tables or locale-aware formatting (numbers, dates, currencies,
  plurals, collation).
- Managing in-app language pickers or persistent key-value preferences.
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
