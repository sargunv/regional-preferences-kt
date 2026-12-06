# regional-preferences-kt

Kotlin Multiplatform library for reading OS-level regional preferences across
Android, Desktop JVM (JDK 25+ FFM), Apple Native, Linux Native, Windows Native,
JS, and WasmJS.

## Project map

```text
core/                 Core KMP library (no Compose dependency)
compose/              Optional Compose Multiplatform wrapper
gradle/               Version catalog and Gradle wrapper
VISION.md             Design, platform API matrix, and roadmap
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

Run `mise tasks ls --all` for the full list.

## Project invariants

- `core` must remain usable without Compose and without bundling CLDR tables.
- Desktop JVM uses JDK 25+ `java.lang.foreign` (FFM) directly — no JNI, JNA, or
  LWJGL dependencies.
- Every reader returns `null` rather than throwing when an OS API is unavailable
  or fails.
