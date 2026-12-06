package dev.sargunv.regionalpreferences

/**
 * Reads regional preferences reported by the current operating system or runtime.
 *
 * Each reader returns `null` rather than throwing when the current platform does not expose that
 * preference or the platform query fails.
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

  /** Reads the user's preferred [MeasurementSystem], or `null` if unavailable on this platform. */
  public fun measurementSystem(): MeasurementSystem? = platformMeasurementSystem()

  /**
   * Reads the user's preferred first day of the week, or `null` if unavailable on this platform.
   */
  public fun firstDayOfWeek(): DayOfWeek? = platformFirstDayOfWeek()

  /** Reads the user's preferred [CalendarType], or `null` if unavailable on this platform. */
  public fun calendarType(): CalendarType? = platformCalendarType()

  /** Reads the user's preferred [NumberSeparators], or `null` if unavailable on this platform. */
  public fun numberSeparators(): NumberSeparators? = platformNumberSeparators()

  /**
   * Registers [onChange] to be invoked with freshly read [RegionalPreferences] when the platform
   * notifies that regional preferences may have changed.
   *
   * Close the returned [AutoCloseable] to unregister the listener. Closing more than once is a
   * no-op.
   *
   * Supported platforms:
   * - **Apple (iOS and macOS Native):** observes `NSCurrentLocaleDidChangeNotification`.
   * - **Web (browser):** observes the `window` `languagechange` event.
   * - **Android:** returns a no-op handle here because listening for `Intent.ACTION_LOCALE_CHANGED`
   *   requires a `Context`; use `Context.observeRegionalPreferences` (or in Compose, read
   *   `LocalConfiguration.current.locales[0]` with `SystemRegionalPreferences.read(locale)`).
   * - **Desktop JVM, Linux Native, Windows Native, Node.js:** returns a no-op handle.
   */
  public fun observe(onChange: (RegionalPreferences) -> Unit): AutoCloseable =
    platformObserve(onChange)
}

internal expect fun platformMeasurementSystem(): MeasurementSystem?

internal expect fun platformFirstDayOfWeek(): DayOfWeek?

internal expect fun platformCalendarType(): CalendarType?

internal expect fun platformNumberSeparators(): NumberSeparators?

internal expect fun platformObserve(onChange: (RegionalPreferences) -> Unit): AutoCloseable
