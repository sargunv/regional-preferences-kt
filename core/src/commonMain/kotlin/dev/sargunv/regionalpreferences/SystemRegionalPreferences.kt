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
}

internal expect fun platformMeasurementSystem(): MeasurementSystem?

internal expect fun platformFirstDayOfWeek(): DayOfWeek?

internal expect fun platformCalendarType(): CalendarType?

internal expect fun platformNumberSeparators(): NumberSeparators?
