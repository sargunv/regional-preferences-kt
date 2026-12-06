# Vision

`regional-preferences` is a small Kotlin Multiplatform library for reading the
user's **OS-level regional preferences** across mobile, desktop, native, and
browser targets.

## Problem

On Android and Apple platforms, the OS exposes user-configurable regional
settings (measurement system, first day of week, calendar, number separators,
etc.). On Desktop JVM, however, the JDK misses most of these preferences:

- **Linux:** The JVM builds its format locale from `LC_CTYPE`, ignoring
  `LC_MEASUREMENT`, `LC_NUMERIC`, and `LC_TIME`.
- **Windows and macOS:** The default JDK locale provider uses bundled CLDR data
  and ignores user overrides in System Settings / Control Panel unless the user
  passes `-Djava.locale.providers=HOST` process-wide (which still does not cover
  Linux or measurement systems).

Existing KMP locale libraries bundle CLDR data and derive defaults from a locale
tag rather than reading the OS user's own settings.

## Scope

### In scope

- Reading what the active platform reports for regional preferences, returning
  `null` when the platform exposes no API for a given preference.
- Small, zero-dependency region-code fallbacks (`RegionDefaults`) for callers
  that need a concrete value when the platform returns `null`.
- A lightweight, zero-dependency change notification hook
  (`SystemRegionalPreferences.observe` and Android
  `Context.observeRegionalPreferences`) so UI frameworks (including Compose) can
  re-read on system changes without coupling this library to any UI framework.
- Broad KMP target coverage in a single module
  (`dev.sargunv:regional-preferences`): Android, JVM (macOS, Linux, Windows via
  JDK 25+ FFM), Apple Native (`ios*`, `macos*`), Linux Native (`linuxX64`,
  `linuxArm64`), Windows Native (`mingwX64`), and Web (`js`, `wasmJs`).

### Non-goals

- Shipping a CLDR database or locale-formatting engine (dates, numbers,
  currencies, plural rules, collation).
- Managing in-app language pickers or persistent key-value preferences.
- Supporting pre-FFM JVMs (Desktop JVM targets JDK 25+ using
  `java.lang.foreign`, with no JNI or JNA native binaries).

## Platform contract

Every reader follows one uniform rule: **return what the platform reports for
the user's active regional format, or `null` if the platform has no API for that
preference.**

- **Android, Apple, Windows, Linux:** OS APIs (`LocaleData`,
  `LocalePreferences`, `NSLocale`, `NSCalendar`, `GetLocaleInfoEx`,
  `nl_langinfo_l`) return the platform's resolved regional preference,
  incorporating user overrides.
- **Web (`js` / `wasmJs`):** Browsers do not expose raw OS preference APIs, but
  ECMA-402 `Intl` (`Intl.Locale.getWeekInfo()`, `Intl.DateTimeFormat`,
  `Intl.NumberFormat`) returns the browser's resolved regional settings (which
  reflect OS overrides where the browser propagates them, and locale defaults
  otherwise). Preferences with no `Intl` API (such as `measurementSystem`)
  return `null`, letting callers fall back to `RegionDefaults` using
  `navigator.language`.

## Public API

### v0.1 — Clean, zero-ambiguity preferences

- `MeasurementSystem` (`Metric`, `Us`, `Uk`)
- `DayOfWeek` (`Monday` .. `Sunday`) — first day of week
- `CalendarType` (Unicode BCP 47 `-u-ca-` identifiers)
- `NumberSeparators` (`decimal`, `grouping`)
- `RegionalPreferences` snapshot + individual readers on
  `SystemRegionalPreferences`
- `RegionDefaults` for pure region-code fallbacks
- Change notification hook: `SystemRegionalPreferences.observe` (Apple
  `NSCurrentLocaleDidChangeNotification`, browser `window` `languagechange`) and
  Android `Context.observeRegionalPreferences` (`ACTION_LOCALE_CHANGED`)

None of the v0.1 readers require an Android `Context`.

### Planned follow-ups

- **`HourCycle` (`H11`, `H12`, `H23`, `H24`):**
  - Requires careful handling of GNOME's `org.gnome.desktop.interface`
    `clock-format` setting (via XDG settings portal / D-Bus), since GNOME does
    not express 12/24-hour overrides through `LC_TIME` `T_FMT` the way KDE does.
  - On Android prior to API 34, reading the 24-hour toggle requires a `Context`
    for `DateFormat.is24HourFormat(context)`. Because `expect`/`actual` cannot
    add an optional Android-only `Context` parameter, this will be wired via
    `androidx.startup` auto-initialization (plus an explicit Android `Context`
    extension for callers that disable App Startup).
- **`TemperatureUnit` (`Celsius`, `Fahrenheit`):**
  - Supported on Android (`LocalePreferences.getTemperatureUnit()`) and Apple
    (public `NSMeasurementFormatter` on `0 °C`, since Apple has no public ObjC
    `NSLocaleKey` and `UnitTemperature(forLocale:)` is Swift-only).
  - Neither glibc nor Win32 exposes a temperature unit preference, so Linux and
    Windows will return `null` and rely on `RegionDefaults`.
- **Change observation beyond Compose:** `Flow`-based observation if callers
  outside Compose need live updates (`NSCurrentLocaleDidChangeNotification`,
  `WM_SETTINGCHANGE`, Android `ACTION_LOCALE_CHANGED`).

## System APIs by platform (v0.1)

| Preference         | Android                                                       | Apple (Native & macOS JVM via FFM ObjC)                          | Linux (JVM FFM & Native glibc)                                               | Windows (JVM FFM & Native Win32)                                         | Web (`js` / `wasmJs`)                              |
| ------------------ | ------------------------------------------------------------- | ---------------------------------------------------------------- | ---------------------------------------------------------------------------- | ------------------------------------------------------------------------ | -------------------------------------------------- |
| Measurement system | `android.icu.util.LocaleData.getMeasurementSystem` (API 28+)  | `NSLocale.currentLocale.objectForKey(NSLocaleMeasurementSystem)` | `nl_langinfo_l(_NL_MEASUREMENT_MEASUREMENT)` (`LC_MEASUREMENT`)              | `GetLocaleInfoEx(LOCALE_IMEASURE \| LOCALE_RETURN_NUMBER)`               | `null`                                             |
| First day of week  | `androidx.core.text.util.LocalePreferences.getFirstDayOfWeek` | `NSCalendar.currentCalendar.firstWeekday`                        | `nl_langinfo_l(_NL_TIME_FIRST_WEEKDAY)` + `_NL_TIME_WEEK_1STDAY` (`LC_TIME`) | `GetLocaleInfoEx(LOCALE_IFIRSTDAYOFWEEK \| LOCALE_RETURN_NUMBER)`        | `Intl.Locale.getWeekInfo().firstDay`               |
| Calendar type      | `androidx.core.text.util.LocalePreferences.getCalendarType`   | `NSLocale.currentLocale.calendarIdentifier`                      | `null`                                                                       | `GetLocaleInfoEx(LOCALE_ICALENDARTYPE \| LOCALE_RETURN_NUMBER)`          | `Intl.DateTimeFormat().resolvedOptions().calendar` |
| Number separators  | `java.text.DecimalFormatSymbols`                              | `NSLocale.currentLocale.decimalSeparator` & `groupingSeparator`  | `nl_langinfo_l(RADIXCHAR)` & `nl_langinfo_l(THOUSEP)` (`LC_NUMERIC`)         | `GetLocaleInfoEx(LOCALE_SDECIMAL)` & `GetLocaleInfoEx(LOCALE_STHOUSAND)` | `Intl.NumberFormat().formatToParts(1000.1)`        |
