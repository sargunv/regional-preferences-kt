package dev.sargunv.regionalpreferences

/**
 * Pure region-code fallbacks for regional preferences when the platform reports `null`.
 *
 * Region codes are ISO 3166-1 alpha-2 territory codes (case-insensitive, for example `"US"` or
 * `"GB"`). Unrecognized or `null` region codes fall back to the global default.
 */
public object RegionDefaults {
  /**
   * Returns the default [MeasurementSystem] for [regionCode], defaulting to
   * [MeasurementSystem.Metric].
   */
  public fun measurementSystem(regionCode: String?): MeasurementSystem =
    when (regionCode?.uppercase()) {
      in regionsUsingUsMeasurement -> MeasurementSystem.Us
      in regionsUsingUkMeasurement -> MeasurementSystem.Uk
      else -> MeasurementSystem.Metric
    }

  /** Returns the default first [DayOfWeek] for [regionCode], defaulting to [DayOfWeek.Monday]. */
  public fun firstDayOfWeek(regionCode: String?): DayOfWeek =
    when (regionCode?.uppercase()) {
      in regionsStartingWeekOnFriday -> DayOfWeek.Friday
      in regionsStartingWeekOnSaturday -> DayOfWeek.Saturday
      in regionsStartingWeekOnSunday -> DayOfWeek.Sunday
      else -> DayOfWeek.Monday
    }

  /**
   * Returns the default [CalendarType] for [regionCode], defaulting to [CalendarType.Gregorian].
   */
  public fun calendarType(regionCode: String?): CalendarType =
    when (regionCode?.uppercase()) {
      "TH" -> CalendarType.Buddhist
      "AF",
      "IR" -> CalendarType.Persian
      "SA" -> CalendarType.IslamicUmalqura
      "ET" -> CalendarType.Ethiopic
      else -> CalendarType.Gregorian
    }

  private val regionsUsingUsMeasurement =
    setOf(
      // United States and its unincorporated territories
      "US",
      "AS",
      "GU",
      "MP",
      "PR",
      "VI",
      // Compact of Free Association
      "FM",
      "MH",
      "PW",
      // Liberia
      "LR",
    )

  private val regionsUsingUkMeasurement =
    setOf(
      // United Kingdom, crown dependencies, and overseas territories
      "GB",
      "AI",
      "BM",
      "FK",
      "GG",
      "GI",
      "GS",
      "IM",
      "IO",
      "JE",
      "KY",
      "MS",
      "PN",
      "SH",
      "TC",
      "VG",
      // Former British territories using imperial road distances
      "BS",
      "BZ",
      "GD",
      "KN",
      "VC",
      // Myanmar
      "MM",
    )

  // CLDR supplementalData weekData firstDay territories
  private val regionsStartingWeekOnFriday = setOf("MV")

  private val regionsStartingWeekOnSaturday =
    setOf(
      "AE",
      "AF",
      "BH",
      "DJ",
      "DZ",
      "EG",
      "IQ",
      "IR",
      "JO",
      "KW",
      "LY",
      "OM",
      "QA",
      "SD",
      "SY",
    )

  private val regionsStartingWeekOnSunday =
    setOf(
      "AG",
      "AS",
      "AU",
      "BD",
      "BR",
      "BS",
      "BT",
      "BW",
      "BZ",
      "CA",
      "CN",
      "CO",
      "DM",
      "DO",
      "ET",
      "GT",
      "GU",
      "HK",
      "HN",
      "ID",
      "IL",
      "IN",
      "JM",
      "JP",
      "KE",
      "KH",
      "KR",
      "LA",
      "MH",
      "MM",
      "MO",
      "MT",
      "MX",
      "MZ",
      "NI",
      "NP",
      "PA",
      "PE",
      "PH",
      "PK",
      "PR",
      "PT",
      "PY",
      "SA",
      "SG",
      "SV",
      "TH",
      "TT",
      "TW",
      "UM",
      "US",
      "VE",
      "VI",
      "WS",
      "YE",
      "ZA",
      "ZW",
    )
}
