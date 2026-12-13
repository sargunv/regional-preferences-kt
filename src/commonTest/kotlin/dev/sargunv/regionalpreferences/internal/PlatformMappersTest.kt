package dev.sargunv.regionalpreferences.internal

import dev.sargunv.regionalpreferences.CalendarType
import dev.sargunv.regionalpreferences.DayOfWeek
import dev.sargunv.regionalpreferences.HourCycle
import dev.sargunv.regionalpreferences.MeasurementSystem
import dev.sargunv.regionalpreferences.NumberSeparators
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PlatformMappersTest {
  @Test
  fun appleMeasurementMapping() {
    assertEquals(MeasurementSystem.Metric, measurementSystemForApple("Metric"))
    assertEquals(MeasurementSystem.Us, measurementSystemForApple("U.S."))
    assertEquals(MeasurementSystem.Uk, measurementSystemForApple("U.K."))
    assertNull(measurementSystemForApple(null))
    assertNull(measurementSystemForApple("Unknown"))
  }

  @Test
  fun glibcMeasurementMapping() {
    assertEquals(MeasurementSystem.Metric, measurementSystemForGlibc(1))
    assertEquals(MeasurementSystem.Us, measurementSystemForGlibc(2))
    assertNull(measurementSystemForGlibc(0))
    assertNull(measurementSystemForGlibc(3))
  }

  @Test
  fun windowsMeasurementMapping() {
    assertEquals(MeasurementSystem.Metric, measurementSystemForWindows(0))
    assertEquals(MeasurementSystem.Us, measurementSystemForWindows(1))
    assertNull(measurementSystemForWindows(2))
  }

  @Test
  fun dayOfWeekMappings() {
    assertEquals(DayOfWeek.Sunday, dayOfWeekForApple(1))
    assertEquals(DayOfWeek.Monday, dayOfWeekForApple(2))
    assertEquals(DayOfWeek.Saturday, dayOfWeekForApple(7))
    assertNull(dayOfWeekForApple(0))
    assertNull(dayOfWeekForApple(8))

    assertEquals(DayOfWeek.Monday, dayOfWeekForIso(1))
    assertEquals(DayOfWeek.Sunday, dayOfWeekForIso(7))
    assertNull(dayOfWeekForIso(0))

    assertEquals(DayOfWeek.Monday, dayOfWeekForWindows(0))
    assertEquals(DayOfWeek.Sunday, dayOfWeekForWindows(6))
    assertNull(dayOfWeekForWindows(7))

    // glibc: 19971130 is Sunday, 19971201 is Monday
    assertEquals(DayOfWeek.Sunday, dayOfWeekForGlibc(19971130, 1))
    assertEquals(DayOfWeek.Monday, dayOfWeekForGlibc(19971130, 2))
    assertEquals(DayOfWeek.Saturday, dayOfWeekForGlibc(19971130, 7))
    assertEquals(DayOfWeek.Monday, dayOfWeekForGlibc(19971201, 1))
    assertEquals(DayOfWeek.Sunday, dayOfWeekForGlibc(19971201, 7))
    assertNull(dayOfWeekForGlibc(19971130, 0))
    assertNull(dayOfWeekForGlibc(19971130, 8))

    assertEquals(DayOfWeek.Monday, dayOfWeekForAndroidLocalePreferences("mon"))
    assertEquals(DayOfWeek.Sunday, dayOfWeekForAndroidLocalePreferences("SUN"))
    assertNull(dayOfWeekForAndroidLocalePreferences(""))
  }

  @Test
  fun calendarMappings() {
    assertEquals(CalendarType.Gregorian, calendarTypeForBcp47("gregory"))
    assertEquals(CalendarType.Gregorian, calendarTypeForBcp47("gregorian"))
    assertEquals(CalendarType.IslamicUmalqura, calendarTypeForBcp47("islamic-umalqura"))
    assertEquals(CalendarType("custom"), calendarTypeForBcp47("CUSTOM"))
    assertNull(calendarTypeForBcp47(""))

    assertEquals(CalendarType.Gregorian, calendarTypeForApple("gregorian"))
    assertEquals(CalendarType.IslamicTbla, calendarTypeForApple("islamicTabular"))
    assertEquals(CalendarType.IslamicUmalqura, calendarTypeForApple("islamicUmmAlQura"))
    assertEquals(CalendarType.Roc, calendarTypeForApple("republicOfChina"))
    assertEquals(CalendarType.EthiopicAmeteAlem, calendarTypeForApple("ethiopicAmeteAlem"))

    assertEquals(CalendarType.Gregorian, calendarTypeForWindows(1))
    assertEquals(CalendarType.Gregorian, calendarTypeForWindows(2))
    assertEquals(CalendarType.Japanese, calendarTypeForWindows(3))
    assertEquals(CalendarType.Roc, calendarTypeForWindows(4))
    assertEquals(CalendarType.Dangi, calendarTypeForWindows(5))
    assertEquals(CalendarType.Islamic, calendarTypeForWindows(6))
    assertEquals(CalendarType.Buddhist, calendarTypeForWindows(7))
    assertEquals(CalendarType.Hebrew, calendarTypeForWindows(8))
    assertEquals(CalendarType.Persian, calendarTypeForWindows(22))
    assertEquals(CalendarType.IslamicUmalqura, calendarTypeForWindows(23))
    assertNull(calendarTypeForWindows(99))
  }

  @Test
  fun numberSeparatorsMapping() {
    assertEquals(NumberSeparators(".", ","), numberSeparatorsOrNull(".", ","))
    assertEquals(NumberSeparators(".", ""), numberSeparatorsOrNull(".", null))
    assertEquals(NumberSeparators(".", ""), numberSeparatorsOrNull(".", ""))
    assertNull(numberSeparatorsOrNull("", ","))
    assertNull(numberSeparatorsOrNull(null, ","))
  }

  @Test
  fun hourCycleBcp47Mapping() {
    assertEquals(HourCycle.H11, hourCycleForBcp47("h11"))
    assertEquals(HourCycle.H12, hourCycleForBcp47("H12"))
    assertEquals(HourCycle.H23, hourCycleForBcp47(" h23 "))
    assertEquals(HourCycle.H24, hourCycleForBcp47("h24"))
    assertNull(hourCycleForBcp47(""))
    assertNull(hourCycleForBcp47(null))
    assertNull(hourCycleForBcp47("h99"))
  }

  @Test
  fun hourCycleUnicodePatternMapping() {
    assertEquals(HourCycle.H11, hourCycleForUnicodePattern("a K"))
    assertEquals(HourCycle.H12, hourCycleForUnicodePattern("h a"))
    assertEquals(HourCycle.H23, hourCycleForUnicodePattern("HH"))
    assertEquals(HourCycle.H24, hourCycleForUnicodePattern("k"))
    assertEquals(HourCycle.H23, hourCycleForUnicodePattern("'h' HH:mm"))
    assertEquals(HourCycle.H12, hourCycleForUnicodePattern("''h:mm a"))
    assertEquals(HourCycle.H23, hourCycleForUnicodePattern("'it''s h' H:mm"))
    assertNull(hourCycleForUnicodePattern("'hH'"))
    assertNull(hourCycleForUnicodePattern("mm:ss"))
    assertNull(hourCycleForUnicodePattern(null))
  }

  @Test
  fun hourCycleWindowsTimeFormatMapping() {
    assertEquals(HourCycle.H12, hourCycleForWindowsTimeFormat("h:mm tt"))
    assertEquals(HourCycle.H23, hourCycleForWindowsTimeFormat("HH:mm"))
    assertEquals(HourCycle.H23, hourCycleForWindowsTimeFormat("'h' HH:mm"))
    assertEquals(HourCycle.H23, hourCycleForWindowsTimeFormat("kl. HH:mm"))
    assertNull(hourCycleForWindowsTimeFormat("K:mm"))
    assertNull(hourCycleForWindowsTimeFormat("'h' mm:ss"))
    assertNull(hourCycleForWindowsTimeFormat(null))
  }

  @Test
  fun hourCycleStrftimeFormatMapping() {
    assertEquals(HourCycle.H23, hourCycleForStrftimeFormat("%H:%M:%S"))
    assertEquals(HourCycle.H23, hourCycleForStrftimeFormat("%T"))
    assertEquals(HourCycle.H23, hourCycleForStrftimeFormat("%R"))
    assertEquals(HourCycle.H23, hourCycleForStrftimeFormat("%_k:%M"))
    assertEquals(HourCycle.H23, hourCycleForStrftimeFormat("%OH:%OM:%OS"))
    assertEquals(HourCycle.H12, hourCycleForStrftimeFormat("%r"))
    assertEquals(HourCycle.H12, hourCycleForStrftimeFormat("%I:%M:%S %p"))
    assertEquals(HourCycle.H12, hourCycleForStrftimeFormat("%-l:%M %p"))
    assertEquals(HourCycle.H12, hourCycleForStrftimeFormat("%OI:%OM %p"))
    assertEquals(HourCycle.H12, hourCycleForStrftimeFormat("%p %02I:%M"))
    assertEquals(HourCycle.H12, hourCycleForStrftimeFormat("%%H %I"))
    assertNull(hourCycleForStrftimeFormat("%%H"))
    assertNull(hourCycleForStrftimeFormat("%M:%S"))
    assertNull(hourCycleForStrftimeFormat("%"))
    assertNull(hourCycleForStrftimeFormat("%O"))
    assertNull(hourCycleForStrftimeFormat(null))
  }
}
