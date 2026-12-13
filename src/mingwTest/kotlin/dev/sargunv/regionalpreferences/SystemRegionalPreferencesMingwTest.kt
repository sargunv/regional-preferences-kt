package dev.sargunv.regionalpreferences

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class SystemRegionalPreferencesMingwTest {
  @Test
  fun readsSystemAndExplicitLocales() {
    val prefs = SystemRegionalPreferences.read()
    assertNotNull(prefs.measurementSystem)
    assertNotNull(prefs.firstDayOfWeek)
    assertNotNull(prefs.calendarType)
    assertNotNull(prefs.numberSeparators)
    assertTrue(prefs.numberSeparators.decimal.isNotEmpty())
    assertNotNull(prefs.hourCycle)

    assertEquals(MeasurementSystem.Us, windowsMeasurementSystem("en-US"))
    assertEquals(DayOfWeek.Sunday, windowsFirstDayOfWeek("en-US"))
    assertEquals(CalendarType.Gregorian, windowsCalendarType("en-US"))
    assertEquals(NumberSeparators(".", ","), windowsNumberSeparators("en-US"))
    assertEquals(HourCycle.H12, windowsHourCycle("en-US"))

    assertEquals(MeasurementSystem.Metric, windowsMeasurementSystem("de-DE"))
    assertEquals(DayOfWeek.Monday, windowsFirstDayOfWeek("de-DE"))
    assertEquals(NumberSeparators(",", "."), windowsNumberSeparators("de-DE"))
    assertEquals(HourCycle.H23, windowsHourCycle("de-DE"))

    assertEquals(CalendarType.Buddhist, windowsCalendarType("th-TH"))
  }
}
