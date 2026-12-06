package dev.sargunv.regionalpreferences

import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class SystemRegionalPreferencesAppleTest {
  @Test
  fun readsAppleSystemPreferences() {
    val prefs = SystemRegionalPreferences.read()
    assertNotNull(prefs.measurementSystem)
    assertNotNull(prefs.firstDayOfWeek)
    assertNotNull(prefs.calendarType)
    assertNotNull(prefs.numberSeparators)
    assertTrue(prefs.numberSeparators.decimal.isNotEmpty())
  }
}
