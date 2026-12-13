package dev.sargunv.regionalpreferences

/**
 * Reads the user's regional preferences from the operating system or runtime.
 *
 * Each reader returns `null` when the platform has no API for that preference or the call fails,
 * and never throws. [RegionDefaults] gives a fallback by region code.
 *
 * Android reads `Locale.getDefault()`; `SystemRegionalPreferences.read(locale)` reads another
 * locale. Desktop JVM calls the host OS through `java.lang.foreign` and returns `null` on hosts
 * other than macOS, Linux, and Windows. On Linux, it reads each value once per process, because
 * glibc resolves the locale from an environment the JVM can't change.
 */
public object SystemRegionalPreferences {
  /** Calls every reader and returns the results together. */
  public fun read(): RegionalPreferences =
    RegionalPreferences(
      measurementSystem = measurementSystem(),
      firstDayOfWeek = firstDayOfWeek(),
      calendarType = calendarType(),
      numberSeparators = numberSeparators(),
      hourCycle = hourCycle(),
    )

  /**
   * Reads the user's [MeasurementSystem].
   *
   * - Android: `android.icu.util.LocaleData.getMeasurementSystem`. `null` below API 28.
   * - Apple (Native and macOS JVM): `NSLocaleMeasurementSystem` of `NSLocale.currentLocale`.
   * - Linux (JVM and Native): glibc `_NL_MEASUREMENT_MEASUREMENT` for `LC_MEASUREMENT`. Never
   *   [MeasurementSystem.Uk]. `null` on musl and other non-glibc systems.
   * - Windows (JVM and Native): `GetLocaleInfoEx` with `LOCALE_NAME_USER_DEFAULT` and
   *   `LOCALE_IMEASURE`. Never [MeasurementSystem.Uk].
   * - Web: always `null`, because browsers expose no measurement system.
   */
  public fun measurementSystem(): MeasurementSystem? = platformMeasurementSystem()

  /**
   * Reads the first day of the user's week.
   *
   * - Android: `androidx.core.text.util.LocalePreferences.getFirstDayOfWeek`.
   * - Apple (Native and macOS JVM): `NSCalendar.currentCalendar.firstWeekday`.
   * - Linux (JVM and Native): glibc `_NL_TIME_WEEK_1STDAY` and `_NL_TIME_FIRST_WEEKDAY` for
   *   `LC_TIME`. `null` on musl and other non-glibc systems.
   * - Windows (JVM and Native): `GetLocaleInfoEx` with `LOCALE_NAME_USER_DEFAULT` and
   *   `LOCALE_IFIRSTDAYOFWEEK`.
   * - Web: `Intl.Locale.prototype.getWeekInfo().firstDay`, or the older `weekInfo` getter. `null`
   *   when the runtime has neither.
   */
  public fun firstDayOfWeek(): DayOfWeek? = platformFirstDayOfWeek()

  /**
   * Reads the user's [CalendarType], mapping each platform's calendar identifier to its BCP 47 ID.
   *
   * - Android: `androidx.core.text.util.LocalePreferences.getCalendarType`.
   * - Apple (Native and macOS JVM): `NSLocale.currentLocale.calendarIdentifier`.
   * - Linux (JVM and Native): always `null`, because glibc has no calendar setting.
   * - Windows (JVM and Native): `GetLocaleInfoEx` with `LOCALE_NAME_USER_DEFAULT` and
   *   `LOCALE_ICALENDARTYPE`.
   * - Web: `Intl.DateTimeFormat().resolvedOptions().calendar`.
   */
  public fun calendarType(): CalendarType? = platformCalendarType()

  /**
   * Reads the user's [NumberSeparators].
   *
   * - Android: `android.icu.text.DecimalFormatSymbols`. Below API 28, each separator is a single
   *   character.
   * - Apple (Native and macOS JVM): `decimalSeparator` and `groupingSeparator` of
   *   `NSLocale.currentLocale`.
   * - Linux (JVM and Native): glibc `RADIXCHAR` and `THOUSEP` for `LC_NUMERIC`.
   * - Windows (JVM and Native): `GetLocaleInfoEx` with `LOCALE_NAME_USER_DEFAULT` and
   *   `LOCALE_SDECIMAL` or `LOCALE_STHOUSAND`.
   * - Web: the separators in `Intl.NumberFormat().formatToParts(1000000.1)`.
   */
  public fun numberSeparators(): NumberSeparators? = platformNumberSeparators()

  /**
   * Reads the user's [HourCycle].
   *
   * - Android: `Settings.System.TIME_12_24` when the application context is initialized, falling
   *   back to `androidx.core.text.util.LocalePreferences.getHourCycle`.
   * - Apple (Native and macOS JVM): `NSDateFormatter.dateFormatFromTemplate("j", 0, locale)` for
   *   `NSLocale.currentLocale`.
   * - Linux (JVM and Native): glibc `T_FMT` for `LC_TIME`. Never [HourCycle.H11] or
   *   [HourCycle.H24]. Does not reflect desktop-specific overrides such as GNOME's `clock-format`.
   * - Windows (JVM and Native): `GetLocaleInfoEx` with `LOCALE_NAME_USER_DEFAULT` and
   *   `LOCALE_SSHORTTIME`, falling back to `LOCALE_STIMEFORMAT`. Never [HourCycle.H11] or
   *   [HourCycle.H24].
   * - Web: `Intl.DateTimeFormat(undefined, { hour: "numeric" }).resolvedOptions().hourCycle`.
   */
  public fun hourCycle(): HourCycle? = platformHourCycle()

  /**
   * Calls [onChange] with freshly read preferences whenever the platform reports a locale change,
   * until the returned handle is closed. Closing it again does nothing.
   *
   * [onChange] isn't called on registration; use [read] for the current value.
   *
   * - Android: listens for `Intent.ACTION_LOCALE_CHANGED` and `Intent.ACTION_TIME_CHANGED`, which
   *   the system sends when the device locale list or 12/24-hour clock setting changes, but not
   *   when the app sets its own locale. Calls [onChange] on the main thread. The receiver needs the
   *   application context, which `RegionalPreferencesInitializer` captures through AndroidX App
   *   Startup. If the app disables App Startup, call `SystemRegionalPreferences.initialize` first,
   *   or the handle does nothing.
   * - Apple (Native): listens for `NSCurrentLocaleDidChangeNotification`, and calls [onChange] on
   *   the thread that posted it, which may not be the main thread.
   * - Web: listens for the `window` `languagechange` event, which fires when `navigator.languages`
   *   changes, and calls [onChange] on the main thread.
   * - Desktop JVM, Linux Native, Windows Native, Node.js, and web workers: returns a handle that
   *   does nothing, and never calls [onChange].
   */
  public fun observe(onChange: (RegionalPreferences) -> Unit): AutoCloseable =
    platformObserve(onChange)
}

internal expect fun platformMeasurementSystem(): MeasurementSystem?

internal expect fun platformFirstDayOfWeek(): DayOfWeek?

internal expect fun platformCalendarType(): CalendarType?

internal expect fun platformNumberSeparators(): NumberSeparators?

internal expect fun platformHourCycle(): HourCycle?

internal expect fun platformObserve(onChange: (RegionalPreferences) -> Unit): AutoCloseable
