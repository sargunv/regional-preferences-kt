package dev.sargunv.regionalpreferences

/**
 * Default preferences by region, for when a [SystemRegionalPreferences] reader returns `null`.
 *
 * Each function takes an ISO 3166-1 alpha-2 region code in any case, such as `"US"` or `"gb"`, and
 * returns the most common worldwide value for an unknown or `null` code.
 */
public object RegionDefaults {
  /** Returns the [MeasurementSystem] used in [regionCode], or [MeasurementSystem.Metric]. */
  public fun measurementSystem(regionCode: String?): MeasurementSystem =
    when (regionCode?.uppercase()) {
      in regionsUsingUsMeasurement -> MeasurementSystem.Us
      in regionsUsingUkMeasurement -> MeasurementSystem.Uk
      else -> MeasurementSystem.Metric
    }

  /** Returns the first day of the week in [regionCode] according to CLDR, or [DayOfWeek.Monday]. */
  public fun firstDayOfWeek(regionCode: String?): DayOfWeek =
    when (regionCode?.uppercase()) {
      in regionsStartingWeekOnFriday -> DayOfWeek.Friday
      in regionsStartingWeekOnSaturday -> DayOfWeek.Saturday
      in regionsStartingWeekOnSunday -> DayOfWeek.Sunday
      else -> DayOfWeek.Monday
    }

  /** Returns the [CalendarType] used in [regionCode], or [CalendarType.Gregorian]. */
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
