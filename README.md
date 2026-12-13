# Regional Preferences

A Kotlin Multiplatform library for reading the user's regional settings from the
operating system: measurement system, first day of the week, calendar type,
number separators, and hour cycle.

Unlike locale libraries that look up CLDR defaults from a language tag, this
library queries the platform's own regional preference APIs directly. That is
especially useful on Desktop JVM, where the JDK ignores user customizations on
macOS and Windows and ignores `LC_MEASUREMENT`, `LC_NUMERIC`, and `LC_TIME` on
Linux.

## Installation

Add the dependency to your common source set:

```kotlin
kotlin {
  sourceSets {
    commonMain.dependencies {
      implementation("dev.sargunv.regional-preferences:regional-preferences:<version>")
    }
  }
}
```

Android requires `minSdk` 24 or higher. Desktop JVM requires JDK 25 or higher
and `--enable-native-access=ALL-UNNAMED` (or your module name) so the JVM
permits `java.lang.foreign` calls into system libraries.

## Usage

Read all preferences at once with `SystemRegionalPreferences.read()`, or query a
single preference to avoid unnecessary OS calls:

```kotlin
import dev.sargunv.regionalpreferences.RegionDefaults
import dev.sargunv.regionalpreferences.SystemRegionalPreferences

val prefs = SystemRegionalPreferences.read()

val measurement =
  SystemRegionalPreferences.measurementSystem()
    ?: RegionDefaults.measurementSystem("US")
```

Any reader returns `null` when the current platform does not expose that
preference. `RegionDefaults` provides lightweight fallbacks by ISO 3166-1
alpha-2 region code for measurement system, first day of the week, and calendar
type.

On Android, `SystemRegionalPreferences.read(locale)` lets you read preferences
for a specific `java.util.Locale` instead of `Locale.getDefault()` (for example,
`LocalConfiguration.current.locales[0]` in Compose).

### Observing changes

Call `SystemRegionalPreferences.observe` to re-read preferences when the system
notifies of a locale change, and close the returned `AutoCloseable` when you no
longer need updates:

```kotlin
val handle = SystemRegionalPreferences.observe { updated ->
  // Handle updated RegionalPreferences
}
handle.close()
```

This receives live updates on Android, Apple native targets, and web browsers.
On Android, the application `Context` is captured automatically via AndroidX App
Startup; if your app disables App Startup, call
`SystemRegionalPreferences.initialize(context)` in `Application.onCreate` (or
use `context.observeRegionalPreferences { ... }`). On Desktop JVM, Linux Native,
Windows Native, Node.js, and web workers, `observe` returns a no-op handle.

The callback runs on the main thread on Android and the web. On Apple targets it
runs on whichever thread Foundation posts the change notification from, so
dispatch to the main queue before updating UI.

## Platform support

The library targets Android, Desktop JVM (macOS, Linux, Windows), iOS
(`iosArm64`, `iosSimulatorArm64`), macOS Native (`macosArm64`), Linux Native
(`linuxX64`, `linuxArm64`), Windows Native (`mingwX64`), JS, and WasmJS.

| Platform               | Measurement | First day | Calendar | Separators | Hour cycle | Observe |
| ---------------------- | :---------: | :-------: | :------: | :--------: | :--------: | :-----: |
| Android                |   API 28+   |    Yes    |   Yes    |    Yes     |    Yes     |   Yes   |
| Apple (Native)         |     Yes     |    Yes    |   Yes    |    Yes     |    Yes     |   Yes   |
| macOS (JVM)            |     Yes     |    Yes    |   Yes    |    Yes     |    Yes     |    —    |
| Linux (JVM & Native)   | Metric / US |    Yes    |    —     |    Yes     | H12 / H23  |    —    |
| Windows (JVM & Native) | Metric / US |    Yes    |   Yes    |    Yes     | H12 / H23  |    —    |
| Web (`js` / `wasmJs`)  |      —      |  `Intl`   |  `Intl`  |   `Intl`   |   `Intl`   | Browser |

Exact OS calls and version details are documented in each function's KDoc. A few
cross-platform differences are worth knowing up front:

### Measurement system

Apple and Android (API 28+) distinguish metric, US, and UK systems. Linux and
Windows only report metric or US, Android below API 28 returns `null`, and
browsers have no measurement-system API so web always returns `null`.

### First day of week

Supported across mobile, desktop, and modern web runtimes. Older JavaScript
runtimes without `Intl.Locale.prototype.getWeekInfo` (or the legacy `weekInfo`
property) return `null`.

### Calendar type

Identifiers from every platform are normalized to lowercase Unicode BCP 47
calendar IDs (such as `"gregory"`, `"buddhist"`, or `"hebrew"`). Linux glibc
does not expose a calendar preference, so Linux returns `null`.

### Number separators

Supported everywhere. The grouping separator may be an empty string if the
active locale disables digit grouping (for example, the POSIX `C` locale on
Linux).

### Hour cycle

Reports the four Unicode hour cycles (`H11`, `H12`, `H23`, `H24`) on Android,
Apple, and Web. Linux (`LC_TIME` `T_FMT`) and Windows (`LOCALE_SSHORTTIME` /
`LOCALE_STIMEFORMAT`) only report `H12` or `H23`. On Linux, desktop-specific
clock toggles such as GNOME's `clock-format` are not read. On Android, the
system 12/24-hour setting (`Settings.System.TIME_12_24`) overrides the locale
default when the application `Context` is initialized.

### Platform notes

Linux relies on glibc's `nl_langinfo_l` extensions; on non-glibc environments
such as musl, unsupported queries return `null`, and on JVM the process
environment is fixed after startup so Linux values are cached for the process
lifetime. On the web, browsers do not expose raw OS settings, so `Intl` returns
whatever regional values the browser resolves for the user's locale.

## Development

Toolchains are managed with [mise](https://mise.jdx.dev). Run `mise install` to
set up the environment, `mise run check` for formatting and lint checks, and
`mise tasks ls` to see the platform test tasks.

## License

ISC. See [LICENSE](LICENSE).
