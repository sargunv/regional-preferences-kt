package dev.sargunv.regionalpreferences

import dev.sargunv.regionalpreferences.internal.LinuxRegionalPreferences
import dev.sargunv.regionalpreferences.internal.WindowsRegionalPreferences
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SystemRegionalPreferencesJvmTest {
  private val osName = System.getProperty("os.name").orEmpty()

  @Test
  fun readsHostPreferences() {
    val prefs = SystemRegionalPreferences.read()
    when {
      osName.startsWith("Mac", ignoreCase = true) -> {
        assertNotNull(prefs.measurementSystem)
        assertNotNull(prefs.firstDayOfWeek)
        assertNotNull(prefs.calendarType)
        assertNotNull(prefs.numberSeparators)
        assertTrue(prefs.numberSeparators.decimal.isNotEmpty())
      }
      osName.startsWith("Linux", ignoreCase = true) -> {
        assertNotNull(prefs.measurementSystem)
        assertNotNull(prefs.firstDayOfWeek)
        assertNull(prefs.calendarType)
        assertNotNull(prefs.numberSeparators)
        assertTrue(prefs.numberSeparators.decimal.isNotEmpty())
      }
      osName.startsWith("Windows", ignoreCase = true) -> {
        assertNotNull(prefs.measurementSystem)
        assertNotNull(prefs.firstDayOfWeek)
        assertNotNull(prefs.calendarType)
        assertNotNull(prefs.numberSeparators)
        assertTrue(prefs.numberSeparators.decimal.isNotEmpty())
      }
    }
  }

  @Test
  fun linuxExplicitLocales() {
    if (!osName.startsWith("Linux", ignoreCase = true)) return
    assertEquals(MeasurementSystem.Metric, LinuxRegionalPreferences.measurementSystem("C"))
    assertEquals(DayOfWeek.Sunday, LinuxRegionalPreferences.firstDayOfWeek("C"))
    assertEquals(NumberSeparators(".", ""), LinuxRegionalPreferences.numberSeparators("C"))
    assertNull(LinuxRegionalPreferences.measurementSystem("definitely_not_a_locale"))

    // If en_US.UTF-8 is installed on the host, verify its values too.
    LinuxRegionalPreferences.measurementSystem("en_US.UTF-8")?.let { measurement ->
      assertEquals(MeasurementSystem.Us, measurement)
      assertEquals(DayOfWeek.Sunday, LinuxRegionalPreferences.firstDayOfWeek("en_US.UTF-8"))
      assertEquals(
        NumberSeparators(".", ","),
        LinuxRegionalPreferences.numberSeparators("en_US.UTF-8"),
      )
    }
  }

  @Test
  fun windowsExplicitLocales() {
    if (!osName.startsWith("Windows", ignoreCase = true)) return
    assertEquals(MeasurementSystem.Us, WindowsRegionalPreferences.measurementSystem("en-US"))
    assertEquals(DayOfWeek.Sunday, WindowsRegionalPreferences.firstDayOfWeek("en-US"))
    assertEquals(CalendarType.Gregorian, WindowsRegionalPreferences.calendarType("en-US"))
    assertEquals(NumberSeparators(".", ","), WindowsRegionalPreferences.numberSeparators("en-US"))

    assertEquals(MeasurementSystem.Metric, WindowsRegionalPreferences.measurementSystem("de-DE"))
    assertEquals(DayOfWeek.Monday, WindowsRegionalPreferences.firstDayOfWeek("de-DE"))
    assertEquals(CalendarType.Gregorian, WindowsRegionalPreferences.calendarType("de-DE"))
    assertEquals(NumberSeparators(",", "."), WindowsRegionalPreferences.numberSeparators("de-DE"))

    assertEquals(CalendarType.Buddhist, WindowsRegionalPreferences.calendarType("th-TH"))
  }
}
