package dev.sargunv.regionalpreferences

import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SystemRegionalPreferencesWebTest {
  @Test
  fun readsIntlPreferences() {
    val prefs = SystemRegionalPreferences.read()
    assertNull(prefs.measurementSystem)
    assertNotNull(prefs.firstDayOfWeek)
    assertNotNull(prefs.calendarType)
    assertNotNull(prefs.numberSeparators)
    assertTrue(prefs.numberSeparators.decimal.isNotEmpty())
    assertNotNull(prefs.hourCycle)
  }
}
