# regional-preferences

Kotlin Multiplatform library for reading OS-level regional preferences
(measurement system, first day of week, calendar type, and number separators).

See [VISION.md](VISION.md) for the design, platform API matrix, and roadmap.

## Modules

- `dev.sargunv.regional-preferences:core` — Zero-CLDR, non-Compose readers for
  Android, JVM (macOS, Linux, Windows via JDK 25+ FFM), Apple Native (`ios*`,
  `macos*`), Linux Native (`linuxX64`, `linuxArm64`), Windows Native
  (`mingwX64`), JS, and WasmJS.
- `dev.sargunv.regional-preferences:compose` — Optional Compose Multiplatform
  wrapper (`rememberSystemRegionalPreferences()`) that re-reads when system
  locale settings change.

## Usage

```kotlin
import dev.sargunv.regionalpreferences.RegionDefaults
import dev.sargunv.regionalpreferences.SystemRegionalPreferences

val prefs = SystemRegionalPreferences.read()
val measurement =
  prefs.measurementSystem ?: RegionDefaults.measurementSystem(regionCode = "US")
```

With Compose Multiplatform:

```kotlin
import dev.sargunv.regionalpreferences.compose.rememberSystemRegionalPreferences

@Composable
fun MyScreen() {
  val prefs = rememberSystemRegionalPreferences()
}
```

## License

ISC — see [LICENSE](LICENSE).
