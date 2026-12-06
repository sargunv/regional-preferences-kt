package dev.sargunv.regionalpreferences

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RegionDefaultsTest {
  @Test
  fun measurementSystemDefaults() {
    assertEquals(MeasurementSystem.Us, RegionDefaults.measurementSystem("US"))
    assertEquals(MeasurementSystem.Us, RegionDefaults.measurementSystem("us"))
    assertEquals(MeasurementSystem.Us, RegionDefaults.measurementSystem("LR"))
    assertEquals(MeasurementSystem.Uk, RegionDefaults.measurementSystem("GB"))
    assertEquals(MeasurementSystem.Uk, RegionDefaults.measurementSystem("MM"))
    assertEquals(MeasurementSystem.Metric, RegionDefaults.measurementSystem("CA"))
    assertEquals(MeasurementSystem.Metric, RegionDefaults.measurementSystem("DE"))
    assertEquals(MeasurementSystem.Metric, RegionDefaults.measurementSystem("JP"))
    assertEquals(MeasurementSystem.Metric, RegionDefaults.measurementSystem(null))
    assertEquals(MeasurementSystem.Metric, RegionDefaults.measurementSystem(""))
  }

  @Test
  fun firstDayOfWeekDefaults() {
    assertEquals(DayOfWeek.Sunday, RegionDefaults.firstDayOfWeek("US"))
    assertEquals(DayOfWeek.Sunday, RegionDefaults.firstDayOfWeek("CA"))
    assertEquals(DayOfWeek.Sunday, RegionDefaults.firstDayOfWeek("JP"))
    assertEquals(DayOfWeek.Monday, RegionDefaults.firstDayOfWeek("GB"))
    assertEquals(DayOfWeek.Monday, RegionDefaults.firstDayOfWeek("DE"))
    assertEquals(DayOfWeek.Saturday, RegionDefaults.firstDayOfWeek("EG"))
    assertEquals(DayOfWeek.Saturday, RegionDefaults.firstDayOfWeek("AF"))
    assertEquals(DayOfWeek.Friday, RegionDefaults.firstDayOfWeek("MV"))
    assertEquals(DayOfWeek.Monday, RegionDefaults.firstDayOfWeek(null))
  }

  @Test
  fun calendarTypeDefaults() {
    assertEquals(CalendarType.Gregorian, RegionDefaults.calendarType("US"))
    assertEquals(CalendarType.Buddhist, RegionDefaults.calendarType("TH"))
    assertEquals(CalendarType.Persian, RegionDefaults.calendarType("IR"))
    assertEquals(CalendarType.IslamicUmalqura, RegionDefaults.calendarType("SA"))
    assertEquals(CalendarType.Ethiopic, RegionDefaults.calendarType("ET"))
    assertEquals(CalendarType.Gregorian, RegionDefaults.calendarType(null))
  }

  @Test
  fun systemReadDoesNotThrow() {
    val prefs = SystemRegionalPreferences.read()
    prefs.numberSeparators?.let { separators -> assertTrue(separators.decimal.isNotEmpty()) }
  }

  @Test
  fun observeAndCloseIsIdempotent() {
    val handle = SystemRegionalPreferences.observe {}
    handle.close()
    handle.close()
  }
}
