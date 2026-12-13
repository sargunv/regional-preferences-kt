# regional-preferences-kt

Single-module Kotlin Multiplatform library
(`dev.sargunv.regional-preferences:regional-preferences`) for reading and
observing OS-level regional preferences across Android, Desktop JVM (JDK 25+
FFM), Apple Native, Linux Native, Windows Native, JS, and WasmJS.

## Project map

```text
src/                  Multiplatform library sources and tests
api/                  Committed Kotlin ABI dumps
gradle/               Version catalog and Gradle wrapper
TODO.md               Planned gaps and follow-ups
```

## Dev tool commands

- `mise run check` — Run all formatters and linters (`hk check --all`)
- `mise run fix` — Auto-fix formatting and lint issues (`hk fix --all`)
- `mise run test:jvm` — Run JVM tests on this host OS
- `mise run test:android` — Run Android host unit tests (Robolectric)
- `mise run test:macos` — Run macOS ARM64 native tests
- `mise run test:ios` — Run iOS simulator tests
- `mise run test:linux` — Run Linux x64 native tests
- `mise run test:windows` — Run Windows MinGW x64 native tests
- `mise run test:js` — Run Kotlin/JS tests
- `mise run test:wasm` — Run Kotlin/Wasm tests
- `mise run api:check` / `mise run api:update` — Verify or update Kotlin ABI
  dumps
- `mise run test:publishing` — Publish to an isolated local Maven repository
- `mise run version` — Print the version Gradle gets from Git tags

Run `mise tasks ls --all` for the full list.

## Project invariants

- Zero `commonMain` dependencies — no Compose, no Coroutines, and no bundled
  CLDR tables.
- Desktop JVM uses JDK 25+ `java.lang.foreign` (FFM) directly — no JNI, JNA, or
  LWJGL dependencies.
- Every reader returns `null` rather than throwing when an OS API is unavailable
  or fails.

## Documentation

- `README.md` covers integration, the common path, and high-level platform
  differences in plain prose.
- KDoc carries the exact API contract: parameter meaning, lifecycle, platform
  limits, and the underlying OS APIs each reader calls.

## Releasing

Pushing a `vMAJOR.MINOR.PATCH` tag runs `.github/workflows/release.yml`, which
publishes that version to Maven Central with `mise run publish:release`. The
version comes from the tag through `.mise/bin/version-args`; `gradle.properties`
holds only placeholders.
