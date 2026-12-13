package dev.sargunv.regionalpreferences

/**
 * The preferences [SystemRegionalPreferences.read] returns. Each field is `null` when its reader
 * returned `null`.
 */
public data class RegionalPreferences(
  public val measurementSystem: MeasurementSystem? = null,
  public val firstDayOfWeek: DayOfWeek? = null,
  public val calendarType: CalendarType? = null,
  public val numberSeparators: NumberSeparators? = null,
  public val hourCycle: HourCycle? = null,
)
