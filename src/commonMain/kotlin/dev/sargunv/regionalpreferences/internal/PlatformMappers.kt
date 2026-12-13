package dev.sargunv.regionalpreferences.internal

import dev.sargunv.regionalpreferences.CalendarType
import dev.sargunv.regionalpreferences.DayOfWeek
import dev.sargunv.regionalpreferences.HourCycle
import dev.sargunv.regionalpreferences.MeasurementSystem
import dev.sargunv.regionalpreferences.NumberSeparators

internal fun measurementSystemForApple(value: String?): MeasurementSystem? =
  when (value) {
    "Metric" -> MeasurementSystem.Metric
    "U.S." -> MeasurementSystem.Us
    "U.K." -> MeasurementSystem.Uk
    else -> null
  }

internal fun measurementSystemForGlibc(value: Int): MeasurementSystem? =
  when (value) {
    1 -> MeasurementSystem.Metric
    2 -> MeasurementSystem.Us
    else -> null
  }

internal fun measurementSystemForWindows(value: Int): MeasurementSystem? =
  when (value) {
    0 -> MeasurementSystem.Metric
    1 -> MeasurementSystem.Us
    else -> null
  }

/** Maps Apple `NSCalendar.firstWeekday` (`1` = Sunday .. `7` = Saturday). */
internal fun dayOfWeekForApple(firstWeekday: Int): DayOfWeek? =
  when (firstWeekday) {
    1 -> DayOfWeek.Sunday
    2 -> DayOfWeek.Monday
    3 -> DayOfWeek.Tuesday
    4 -> DayOfWeek.Wednesday
    5 -> DayOfWeek.Thursday
    6 -> DayOfWeek.Friday
    7 -> DayOfWeek.Saturday
    else -> null
  }

/**
 * Maps ISO-8601 day numbers (`1` = Monday .. `7` = Sunday), used by Web `Intl.Locale.getWeekInfo`.
 */
internal fun dayOfWeekForIso(dayNumber: Int): DayOfWeek? =
  when (dayNumber) {
    1 -> DayOfWeek.Monday
    2 -> DayOfWeek.Tuesday
    3 -> DayOfWeek.Wednesday
    4 -> DayOfWeek.Thursday
    5 -> DayOfWeek.Friday
    6 -> DayOfWeek.Saturday
    7 -> DayOfWeek.Sunday
    else -> null
  }

/** Maps Windows `LOCALE_IFIRSTDAYOFWEEK` (`0` = Monday .. `6` = Sunday). */
internal fun dayOfWeekForWindows(firstDay: Int): DayOfWeek? =
  when (firstDay) {
    0 -> DayOfWeek.Monday
    1 -> DayOfWeek.Tuesday
    2 -> DayOfWeek.Wednesday
    3 -> DayOfWeek.Thursday
    4 -> DayOfWeek.Friday
    5 -> DayOfWeek.Saturday
    6 -> DayOfWeek.Sunday
    else -> null
  }

/**
 * Maps glibc `_NL_TIME_WEEK_1STDAY` (a `YYYYMMDD` reference date, normally `19971130` for Sunday or
 * `19971201` for Monday) and `_NL_TIME_FIRST_WEEKDAY` (1-based offset from that base day).
 */
internal fun dayOfWeekForGlibc(week1stDay: Int, firstWeekday: Int): DayOfWeek? {
  if (firstWeekday !in 1..7) return null
  val baseIsoIndex =
    when (week1stDay) {
      19971130 -> 6 // Sunday (0-based Monday index)
      19971201 -> 0 // Monday (0-based Monday index)
      else -> gregorianDateIsoDayIndex(week1stDay) ?: return null
    }
  val isoIndex = (baseIsoIndex + firstWeekday - 1) % 7
  return DayOfWeek.entries[isoIndex]
}

/** Returns 0 = Monday .. 6 = Sunday for a `YYYYMMDD` date, or `null` if invalid. */
private fun gregorianDateIsoDayIndex(yyyymmdd: Int): Int? {
  val year = yyyymmdd / 10000
  val month = (yyyymmdd / 100) % 100
  val day = yyyymmdd % 100
  if (year < 1 || month !in 1..12 || day !in 1..31) return null
  // Sakamoto's algorithm: 0 = Sunday .. 6 = Saturday
  val t = intArrayOf(0, 3, 2, 5, 0, 3, 5, 1, 4, 6, 2, 4)
  val adjustedYear = if (month < 3) year - 1 else year
  val sundayBased =
    (adjustedYear + adjustedYear / 4 - adjustedYear / 100 +
      adjustedYear / 400 +
      t[month - 1] +
      day) % 7
  return (sundayBased + 6) % 7
}

/** Maps `androidx.core.text.util.LocalePreferences.FirstDayOfWeek` strings (`"mon"`..`"sun"`). */
internal fun dayOfWeekForAndroidLocalePreferences(value: String?): DayOfWeek? =
  when (value?.lowercase()) {
    "mon" -> DayOfWeek.Monday
    "tue" -> DayOfWeek.Tuesday
    "wed" -> DayOfWeek.Wednesday
    "thu" -> DayOfWeek.Thursday
    "fri" -> DayOfWeek.Friday
    "sat" -> DayOfWeek.Saturday
    "sun" -> DayOfWeek.Sunday
    else -> null
  }

/** Normalizes a Unicode BCP 47 / Android `LocalePreferences` / Web `Intl` calendar identifier. */
internal fun calendarTypeForBcp47(value: String?): CalendarType? {
  val normalized = value?.trim()?.lowercase()?.ifEmpty { null } ?: return null
  return when (normalized) {
    "gregory",
    "gregorian" -> CalendarType.Gregorian
    "buddhist" -> CalendarType.Buddhist
    "chinese" -> CalendarType.Chinese
    "coptic" -> CalendarType.Coptic
    "dangi" -> CalendarType.Dangi
    "ethiopic" -> CalendarType.Ethiopic
    "ethioaa",
    "ethiopic-amete-alem" -> CalendarType.EthiopicAmeteAlem
    "hebrew" -> CalendarType.Hebrew
    "indian" -> CalendarType.Indian
    "islamic" -> CalendarType.Islamic
    "islamic-civil",
    "islamicc" -> CalendarType.IslamicCivil
    "islamic-rgsa" -> CalendarType.IslamicRgsa
    "islamic-tbla" -> CalendarType.IslamicTbla
    "islamic-umalqura" -> CalendarType.IslamicUmalqura
    "iso8601" -> CalendarType.Iso8601
    "japanese" -> CalendarType.Japanese
    "persian" -> CalendarType.Persian
    "roc" -> CalendarType.Roc
    else -> CalendarType(normalized)
  }
}

/** Maps Apple `NSCalendarIdentifier` values to BCP 47 [CalendarType]s. */
internal fun calendarTypeForApple(identifier: String?): CalendarType? {
  val raw = identifier?.trim()?.ifEmpty { null } ?: return null
  return when (raw) {
    "gregorian" -> CalendarType.Gregorian
    "buddhist" -> CalendarType.Buddhist
    "chinese" -> CalendarType.Chinese
    "coptic" -> CalendarType.Coptic
    "ethiopicAmeteMihret" -> CalendarType.Ethiopic
    "ethiopicAmeteAlem" -> CalendarType.EthiopicAmeteAlem
    "hebrew" -> CalendarType.Hebrew
    "indian" -> CalendarType.Indian
    "islamic" -> CalendarType.Islamic
    "islamicCivil" -> CalendarType.IslamicCivil
    "islamicTabular" -> CalendarType.IslamicTbla
    "islamicUmmAlQura" -> CalendarType.IslamicUmalqura
    "iso8601" -> CalendarType.Iso8601
    "japanese" -> CalendarType.Japanese
    "persian" -> CalendarType.Persian
    "republicOfChina" -> CalendarType.Roc
    else -> calendarTypeForBcp47(raw)
  }
}

/** Maps Win32 `CALID` integers from `LOCALE_ICALENDARTYPE`. */
internal fun calendarTypeForWindows(calId: Int): CalendarType? =
  when (calId) {
    1, // CAL_GREGORIAN
    2, // CAL_GREGORIAN_US
    9, // CAL_GREGORIAN_ME_FRENCH
    10, // CAL_GREGORIAN_ARABIC
    11, // CAL_GREGORIAN_XLIT_ENGLISH
    12 -> CalendarType.Gregorian // CAL_GREGORIAN_XLIT_FRENCH
    3 -> CalendarType.Japanese // CAL_JAPAN
    4 -> CalendarType.Roc // CAL_TAIWAN
    5 -> CalendarType.Dangi // CAL_KOREA
    6 -> CalendarType.Islamic // CAL_HIJRI
    7 -> CalendarType.Buddhist // CAL_THAI
    8 -> CalendarType.Hebrew // CAL_HEBREW
    22 -> CalendarType.Persian // CAL_PERSIAN
    23 -> CalendarType.IslamicUmalqura // CAL_UMALQURA
    else -> null
  }

internal fun numberSeparatorsOrNull(decimal: String?, grouping: String?): NumberSeparators? {
  if (decimal.isNullOrEmpty()) return null
  return NumberSeparators(decimal = decimal, grouping = grouping.orEmpty())
}

/** Maps Unicode BCP 47 / Android `LocalePreferences` / Web `Intl` hour-cycle identifiers. */
internal fun hourCycleForBcp47(value: String?): HourCycle? =
  when (value?.trim()?.lowercase()) {
    "h11" -> HourCycle.H11
    "h12" -> HourCycle.H12
    "h23" -> HourCycle.H23
    "h24" -> HourCycle.H24
    else -> null
  }

/**
 * Parses the hour cycle from a Unicode/ICU date-time pattern (such as
 * `NSDateFormatter.dateFormatFromTemplate("j", 0, locale)`), ignoring single-quoted literals.
 */
internal fun hourCycleForUnicodePattern(pattern: String?): HourCycle? {
  if (pattern == null) return null
  var inQuote = false
  for (ch in pattern) {
    if (ch == '\'') {
      inQuote = !inQuote
    } else if (!inQuote) {
      when (ch) {
        'K' -> return HourCycle.H11
        'h' -> return HourCycle.H12
        'H' -> return HourCycle.H23
        'k' -> return HourCycle.H24
      }
    }
  }
  return null
}

/**
 * Parses the hour cycle from a Win32 time picture (`LOCALE_SSHORTTIME` / `LOCALE_STIMEFORMAT`),
 * ignoring single-quoted literals.
 */
internal fun hourCycleForWindowsTimeFormat(pattern: String?): HourCycle? {
  if (pattern == null) return null
  var inQuote = false
  for (ch in pattern) {
    if (ch == '\'') {
      inQuote = !inQuote
    } else if (!inQuote) {
      when (ch) {
        'h' -> return HourCycle.H12
        'H' -> return HourCycle.H23
      }
    }
  }
  return null
}

/**
 * Parses the hour cycle from a POSIX/glibc `strftime` format string (`T_FMT`).
 *
 * Handles `%%` escapes, glibc flags (`-`, `_`, `0`, `^`, `#`, `+`), numeric field widths, and POSIX
 * `E`/`O` modifiers.
 */
internal fun hourCycleForStrftimeFormat(format: String?): HourCycle? {
  if (format == null) return null
  var i = 0
  while (i < format.length) {
    if (format[i] != '%') {
      i++
      continue
    }
    i++
    if (i >= format.length) break
    if (format[i] == '%') {
      i++
      continue
    }
    while (i < format.length && isStrftimeFlagOrWidth(format[i])) {
      i++
    }
    if (i < format.length && (format[i] == 'E' || format[i] == 'O')) {
      i++
    }
    if (i >= format.length) break
    when (format[i]) {
      'I',
      'l',
      'r' -> return HourCycle.H12
      'H',
      'k',
      'R',
      'T' -> return HourCycle.H23
    }
    i++
  }
  return null
}

private fun isStrftimeFlagOrWidth(ch: Char): Boolean =
  ch in '0'..'9' || ch == '-' || ch == '_' || ch == '^' || ch == '#' || ch == '+'
