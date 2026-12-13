package dev.sargunv.regionalpreferences

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import platform.Foundation.NSCurrentLocaleDidChangeNotification
import platform.Foundation.NSNotificationCenter

class SystemRegionalPreferencesAppleTest {
  @Test
  fun readsAppleSystemPreferences() {
    val prefs = SystemRegionalPreferences.read()
    assertNotNull(prefs.measurementSystem)
    assertNotNull(prefs.firstDayOfWeek)
    assertNotNull(prefs.calendarType)
    assertNotNull(prefs.numberSeparators)
    assertTrue(prefs.numberSeparators.decimal.isNotEmpty())
    assertNotNull(prefs.hourCycle)
  }

  @Test
  fun observesLocaleChangeNotifications() {
    var notifications = 0
    val handle = SystemRegionalPreferences.observe { notifications += 1 }
    NSNotificationCenter.defaultCenter.postNotificationName(
      NSCurrentLocaleDidChangeNotification,
      null,
    )
    assertEquals(1, notifications)

    handle.close()
    handle.close()
    NSNotificationCenter.defaultCenter.postNotificationName(
      NSCurrentLocaleDidChangeNotification,
      null,
    )
    assertEquals(1, notifications)
  }
}
