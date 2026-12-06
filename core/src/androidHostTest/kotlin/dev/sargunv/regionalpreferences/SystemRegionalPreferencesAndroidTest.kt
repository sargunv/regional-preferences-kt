package dev.sargunv.regionalpreferences

import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SystemRegionalPreferencesAndroidTest {
  @Test
  fun readsExplicitLocales() {
    val us = SystemRegionalPreferences.read(Locale.forLanguageTag("en-US"))
    assertEquals(MeasurementSystem.Us, us.measurementSystem)
    assertEquals(DayOfWeek.Sunday, us.firstDayOfWeek)
    assertEquals(CalendarType.Gregorian, us.calendarType)
    assertEquals(NumberSeparators(".", ","), us.numberSeparators)

    val uk = SystemRegionalPreferences.read(Locale.forLanguageTag("en-GB"))
    assertEquals(MeasurementSystem.Uk, uk.measurementSystem)
    assertEquals(DayOfWeek.Monday, uk.firstDayOfWeek)
    assertEquals(CalendarType.Gregorian, uk.calendarType)
    assertEquals(NumberSeparators(".", ","), uk.numberSeparators)

    val de = SystemRegionalPreferences.read(Locale.forLanguageTag("de-DE"))
    assertEquals(MeasurementSystem.Metric, de.measurementSystem)
    assertEquals(DayOfWeek.Monday, de.firstDayOfWeek)
    assertEquals(NumberSeparators(",", "."), de.numberSeparators)

    val overridden =
      SystemRegionalPreferences.read(Locale.forLanguageTag("en-US-u-fw-mon-ca-hebrew"))
    assertEquals(DayOfWeek.Monday, overridden.firstDayOfWeek)
    assertEquals(CalendarType.Hebrew, overridden.calendarType)
  }

  @Test
  fun readsDefaultLocale() {
    val prefs = SystemRegionalPreferences.read()
    assertNotNull(prefs.measurementSystem)
    assertNotNull(prefs.firstDayOfWeek)
    assertNotNull(prefs.calendarType)
    assertNotNull(prefs.numberSeparators)
  }
}
