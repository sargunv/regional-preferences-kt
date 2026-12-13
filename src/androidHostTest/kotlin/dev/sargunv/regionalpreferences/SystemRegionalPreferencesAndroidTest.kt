package dev.sargunv.regionalpreferences

import android.content.Intent
import android.os.Looper
import android.provider.Settings
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SystemRegionalPreferencesAndroidTest {
  @Test
  fun readsExplicitLocales() {
    val app = RuntimeEnvironment.getApplication()
    SystemRegionalPreferences.initialize(app)
    Settings.System.putString(app.contentResolver, Settings.System.TIME_12_24, null)

    val us = SystemRegionalPreferences.read(Locale.forLanguageTag("en-US"))
    assertEquals(MeasurementSystem.Us, us.measurementSystem)
    assertEquals(DayOfWeek.Sunday, us.firstDayOfWeek)
    assertEquals(CalendarType.Gregorian, us.calendarType)
    assertEquals(NumberSeparators(".", ","), us.numberSeparators)
    assertEquals(HourCycle.H12, us.hourCycle)

    val uk = SystemRegionalPreferences.read(Locale.forLanguageTag("en-GB"))
    assertEquals(MeasurementSystem.Uk, uk.measurementSystem)
    assertEquals(DayOfWeek.Monday, uk.firstDayOfWeek)
    assertEquals(CalendarType.Gregorian, uk.calendarType)
    assertEquals(NumberSeparators(".", ","), uk.numberSeparators)
    assertEquals(HourCycle.H23, uk.hourCycle)

    val de = SystemRegionalPreferences.read(Locale.forLanguageTag("de-DE"))
    assertEquals(MeasurementSystem.Metric, de.measurementSystem)
    assertEquals(DayOfWeek.Monday, de.firstDayOfWeek)
    assertEquals(NumberSeparators(",", "."), de.numberSeparators)
    assertEquals(HourCycle.H23, de.hourCycle)

    val overridden =
      SystemRegionalPreferences.read(Locale.forLanguageTag("en-US-u-fw-mon-ca-hebrew-hc-h23"))
    assertEquals(DayOfWeek.Monday, overridden.firstDayOfWeek)
    assertEquals(CalendarType.Hebrew, overridden.calendarType)
    assertEquals(HourCycle.H23, overridden.hourCycle)

    val h11 = SystemRegionalPreferences.read(Locale.forLanguageTag("ja-JP-u-hc-h11"))
    assertEquals(HourCycle.H11, h11.hourCycle)
  }

  @Test
  fun readsSystemTime1224Override() {
    val app = RuntimeEnvironment.getApplication()
    SystemRegionalPreferences.initialize(app)
    try {
      Settings.System.putString(app.contentResolver, Settings.System.TIME_12_24, "24")
      assertEquals(HourCycle.H23, SystemRegionalPreferences.hourCycle())
      assertEquals(
        HourCycle.H23,
        SystemRegionalPreferences.read(Locale.forLanguageTag("en-US")).hourCycle,
      )

      Settings.System.putString(app.contentResolver, Settings.System.TIME_12_24, "12")
      assertEquals(HourCycle.H12, SystemRegionalPreferences.hourCycle())
      assertEquals(
        HourCycle.H12,
        SystemRegionalPreferences.read(Locale.forLanguageTag("de-DE")).hourCycle,
      )
      assertEquals(
        HourCycle.H11,
        SystemRegionalPreferences.read(Locale.forLanguageTag("ja-JP")).hourCycle,
      )
    } finally {
      Settings.System.putString(app.contentResolver, Settings.System.TIME_12_24, null)
    }
  }

  @Test
  fun readsDefaultLocale() {
    val prefs = SystemRegionalPreferences.read()
    assertNotNull(prefs.measurementSystem)
    assertNotNull(prefs.firstDayOfWeek)
    assertNotNull(prefs.calendarType)
    assertNotNull(prefs.numberSeparators)
    assertNotNull(prefs.hourCycle)
  }

  @Test
  fun observesLocaleChangedViaCommonApiAutoInit() {
    val app = RuntimeEnvironment.getApplication()
    // Robolectric does not auto-launch manifest ContentProviders in library unit tests; trigger
    // AndroidX InitializationProvider the way Android does at process startup to verify our
    // manifest <meta-data> wiring and RegionalPreferencesInitializer end-to-end.
    org.robolectric.Robolectric.buildContentProvider(
        androidx.startup.InitializationProvider::class.java,
      )
      .create()
    assertTrue(
      androidx.startup.AppInitializer.getInstance(app)
        .isEagerlyInitialized(RegionalPreferencesInitializer::class.java),
    )
    var notifications = 0
    val handle = SystemRegionalPreferences.observe { notifications += 1 }

    app.sendBroadcast(Intent(Intent.ACTION_LOCALE_CHANGED))
    Shadows.shadowOf(Looper.getMainLooper()).idle()
    assertEquals(1, notifications)

    handle.close()
    handle.close()
    app.sendBroadcast(Intent(Intent.ACTION_LOCALE_CHANGED))
    Shadows.shadowOf(Looper.getMainLooper()).idle()
    assertEquals(1, notifications)
  }

  @Test
  fun observesLocaleChangedBroadcast() {
    val app = RuntimeEnvironment.getApplication()
    var notifications = 0
    val handle = app.observeRegionalPreferences { notifications += 1 }

    app.sendBroadcast(Intent(Intent.ACTION_LOCALE_CHANGED))
    Shadows.shadowOf(Looper.getMainLooper()).idle()
    assertEquals(1, notifications)

    handle.close()
    handle.close()
    app.sendBroadcast(Intent(Intent.ACTION_LOCALE_CHANGED))
    Shadows.shadowOf(Looper.getMainLooper()).idle()
    assertEquals(1, notifications)
  }

  @Test
  fun observesTimeChangedBroadcast() {
    val app = RuntimeEnvironment.getApplication()
    val observed = mutableListOf<HourCycle?>()
    val handle = app.observeRegionalPreferences { observed += it.hourCycle }
    try {
      // Unchanged TIME_12_24 (e.g. manual clock adjustment or NTP sync) should not notify.
      app.sendBroadcast(Intent(Intent.ACTION_TIME_CHANGED))
      Shadows.shadowOf(Looper.getMainLooper()).idle()

      Settings.System.putString(app.contentResolver, Settings.System.TIME_12_24, "24")
      app.sendBroadcast(Intent(Intent.ACTION_TIME_CHANGED))
      Shadows.shadowOf(Looper.getMainLooper()).idle()

      // Duplicate broadcast with unchanged TIME_12_24 should also not notify.
      app.sendBroadcast(Intent(Intent.ACTION_TIME_CHANGED))
      Shadows.shadowOf(Looper.getMainLooper()).idle()

      Settings.System.putString(app.contentResolver, Settings.System.TIME_12_24, "12")
      app.sendBroadcast(Intent(Intent.ACTION_TIME_CHANGED))
      Shadows.shadowOf(Looper.getMainLooper()).idle()

      assertEquals(listOf<HourCycle?>(HourCycle.H23, HourCycle.H12), observed)
    } finally {
      handle.close()
      Settings.System.putString(app.contentResolver, Settings.System.TIME_12_24, null)
    }
  }
}
