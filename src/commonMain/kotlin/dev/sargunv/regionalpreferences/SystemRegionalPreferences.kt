package dev.sargunv.regionalpreferences

/**
 * Reads and observes regional preferences reported by the current operating system or runtime.
 *
 * Each reader returns what the platform reports for the active regional format, or `null` when the
 * platform exposes no API for that preference or the query fails. Readers never throw. Use
 * [RegionDefaults] when you need a fallback from a region code.
 *
 * On Desktop JVM, readers call native OS APIs directly via `java.lang.foreign` (JDK 25+):
 * `Foundation.framework` via `libobjc.A.dylib` on macOS, glibc's thread-safe `newlocale` /
 * `nl_langinfo_l` / `freelocale` on Linux (cached for the process lifetime since the environment is
 * fixed), and `kernel32` `GetLocaleInfoEx` on Windows.
 */
public object SystemRegionalPreferences {
  /** Reads all supported regional preferences into a [RegionalPreferences] snapshot. */
  public fun read(): RegionalPreferences =
    RegionalPreferences(
      measurementSystem = measurementSystem(),
      firstDayOfWeek = firstDayOfWeek(),
      calendarType = calendarType(),
      numberSeparators = numberSeparators(),
    )

  /**
   * Reads the user's preferred [MeasurementSystem], or `null` if unavailable on this platform.
   *
   * Platform sources and limits:
   * - Android: `android.icu.util.LocaleData.getMeasurementSystem` (API 28+; returns `null` on API
   *   24–27).
   * - Apple (Native and macOS JVM): `NSLocale.currentLocale` with `NSLocaleMeasurementSystem`.
   * - Linux (JVM and Native): glibc `nl_langinfo_l(_NL_MEASUREMENT_MEASUREMENT)` under
   *   `LC_MEASUREMENT`. Reports [MeasurementSystem.Metric] or [MeasurementSystem.Us] only (no `Uk`
   *   value); returns `null` on non-glibc runtimes such as musl.
   * - Windows (JVM and Native): `GetLocaleInfoEx(LOCALE_NAME_USER_DEFAULT, LOCALE_IMEASURE |
   *   LOCALE_RETURN_NUMBER)`. Reports [MeasurementSystem.Metric] or [MeasurementSystem.Us] only (no
   *   `Uk` value).
   * - Web (JS and WasmJS): always `null`.
   */
  public fun measurementSystem(): MeasurementSystem? = platformMeasurementSystem()

  /**
   * Reads the user's preferred first day of the week, or `null` if unavailable on this platform.
   *
   * Platform sources and limits:
   * - Android: `androidx.core.text.util.LocalePreferences.getFirstDayOfWeek`.
   * - Apple (Native and macOS JVM): `NSCalendar.currentCalendar.firstWeekday`.
   * - Linux (JVM and Native): glibc `nl_langinfo_l(_NL_TIME_WEEK_1STDAY)` and
   *   `_NL_TIME_FIRST_WEEKDAY` under `LC_TIME`; returns `null` on non-glibc runtimes such as musl.
   * - Windows (JVM and Native): `GetLocaleInfoEx(LOCALE_NAME_USER_DEFAULT, LOCALE_IFIRSTDAYOFWEEK |
   *   LOCALE_RETURN_NUMBER)`.
   * - Web (JS and WasmJS): `Intl.Locale.prototype.getWeekInfo().firstDay` (with fallback to the
   *   legacy `weekInfo` getter; returns `null` if neither exists).
   */
  public fun firstDayOfWeek(): DayOfWeek? = platformFirstDayOfWeek()

  /**
   * Reads the user's preferred [CalendarType], normalized to a lowercase Unicode BCP 47 `-u-ca-`
   * identifier, or `null` if unavailable on this platform.
   *
   * Platform sources and limits:
   * - Android: `androidx.core.text.util.LocalePreferences.getCalendarType` (`"gregorian"` is
   *   normalized to [CalendarType.Gregorian]).
   * - Apple (Native and macOS JVM): `NSLocale.currentLocale.calendarIdentifier`
   *   (`NSCalendarIdentifier*` strings are mapped to BCP 47 IDs).
   * - Linux (JVM and Native): always `null` (glibc exposes no calendar preference).
   * - Windows (JVM and Native): `GetLocaleInfoEx(LOCALE_NAME_USER_DEFAULT, LOCALE_ICALENDARTYPE |
   *   LOCALE_RETURN_NUMBER)` (Win32 `CALID` integers are mapped to BCP 47 IDs).
   * - Web (JS and WasmJS): `Intl.DateTimeFormat().resolvedOptions().calendar`.
   */
  public fun calendarType(): CalendarType? = platformCalendarType()

  /**
   * Reads the user's preferred [NumberSeparators], or `null` if unavailable on this platform.
   *
   * Platform sources and limits:
   * - Android: `android.icu.text.DecimalFormatSymbols` (`decimalSeparatorString` and
   *   `groupingSeparatorString` on API 28+; `Char` properties on API 24–27).
   * - Apple (Native and macOS JVM): `NSLocale.currentLocale.decimalSeparator` and
   *   `groupingSeparator`.
   * - Linux (JVM and Native): glibc `nl_langinfo_l(RADIXCHAR)` and `THOUSEP` under `LC_NUMERIC`.
   * - Windows (JVM and Native): `GetLocaleInfoEx` with `LOCALE_SDECIMAL` and `LOCALE_STHOUSAND`.
   * - Web (JS and WasmJS): `Intl.NumberFormat().formatToParts(1000000.1)`.
   */
  public fun numberSeparators(): NumberSeparators? = platformNumberSeparators()

  /**
   * Registers [onChange] to be invoked with freshly read [RegionalPreferences] when the platform
   * notifies that regional preferences may have changed.
   *
   * Close the returned [AutoCloseable] to unregister the listener. Closing more than once is a
   * no-op. [onChange] is not called with the current preferences on registration; call [read] for
   * the initial value.
   *
   * Platforms with live updates, and the thread [onChange] runs on:
   * - Android: observes `Intent.ACTION_LOCALE_CHANGED`, which the system sends when the device
   *   locale list changes, but not when an app sets its own locale through per-app language
   *   preferences. Registers on the application context that `RegionalPreferencesInitializer`
   *   captures at startup through AndroidX App Startup. If App Startup is disabled, call
   *   `SystemRegionalPreferences.initialize` first, or use `Context.observeRegionalPreferences`;
   *   until then, this returns a no-op handle. [onChange] runs on the main thread.
   * - Apple (iOS and macOS Native): observes `NSCurrentLocaleDidChangeNotification`. [onChange]
   *   runs synchronously on whichever thread Foundation posts the notification from, which Apple
   *   does not document and may not be the main thread. Dispatch to the main queue before touching
   *   UI.
   * - Web (JS and WasmJS in a browser window): observes the `window` `languagechange` event, which
   *   fires when `navigator.languages` changes. [onChange] runs on the page's main thread.
   *
   * Platforms that return a no-op handle and never call [onChange]: Desktop JVM (including macOS),
   * Linux Native, Windows Native, Node.js, and web workers.
   */
  public fun observe(onChange: (RegionalPreferences) -> Unit): AutoCloseable =
    platformObserve(onChange)
}

internal expect fun platformMeasurementSystem(): MeasurementSystem?

internal expect fun platformFirstDayOfWeek(): DayOfWeek?

internal expect fun platformCalendarType(): CalendarType?

internal expect fun platformNumberSeparators(): NumberSeparators?

internal expect fun platformObserve(onChange: (RegionalPreferences) -> Unit): AutoCloseable
