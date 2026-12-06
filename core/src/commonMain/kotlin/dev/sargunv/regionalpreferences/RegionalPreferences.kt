package dev.sargunv.regionalpreferences

/**
 * Snapshot of regional preferences reported by the operating system or runtime.
 *
 * Any field is `null` when the current platform does not expose an API for that preference or the
 * underlying platform call could not determine a value. Use [RegionDefaults] to resolve a fallback
 * from a region code when needed.
 */
public data class RegionalPreferences(
  public val measurementSystem: MeasurementSystem? = null,
  public val firstDayOfWeek: DayOfWeek? = null,
  public val calendarType: CalendarType? = null,
  public val numberSeparators: NumberSeparators? = null,
)
