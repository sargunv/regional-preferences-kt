package dev.sargunv.regionalpreferences

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SystemRegionalPreferencesLinuxTest {
  @Test
  fun readsSystemAndExplicitLocales() {
    val prefs = SystemRegionalPreferences.read()
    assertNotNull(prefs.measurementSystem)
    assertNotNull(prefs.firstDayOfWeek)
    assertNull(prefs.calendarType)
    assertNotNull(prefs.numberSeparators)
    assertTrue(prefs.numberSeparators.decimal.isNotEmpty())
    assertNotNull(prefs.hourCycle)

    assertEquals(MeasurementSystem.Metric, linuxMeasurementSystem("C"))
    assertEquals(DayOfWeek.Sunday, linuxFirstDayOfWeek("C"))
    assertEquals(NumberSeparators(".", ""), linuxNumberSeparators("C"))
    assertEquals(HourCycle.H23, linuxHourCycle("C"))
    assertNull(linuxMeasurementSystem("definitely_not_a_locale"))
    assertNull(linuxHourCycle("definitely_not_a_locale"))

    linuxMeasurementSystem("en_US.UTF-8")?.let { measurement ->
      assertEquals(MeasurementSystem.Us, measurement)
      assertEquals(DayOfWeek.Sunday, linuxFirstDayOfWeek("en_US.UTF-8"))
      assertEquals(NumberSeparators(".", ","), linuxNumberSeparators("en_US.UTF-8"))
      assertEquals(HourCycle.H12, linuxHourCycle("en_US.UTF-8"))
    }
  }
}
