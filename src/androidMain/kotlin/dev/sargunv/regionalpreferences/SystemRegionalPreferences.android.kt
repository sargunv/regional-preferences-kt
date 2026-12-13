package dev.sargunv.regionalpreferences

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.icu.text.DecimalFormatSymbols as IcuDecimalFormatSymbols
import android.icu.util.LocaleData
import android.icu.util.ULocale
import android.os.Build
import android.provider.Settings
import android.text.format.DateFormat as AndroidDateFormat
import androidx.core.content.ContextCompat
import androidx.core.text.util.LocalePreferences
import dev.sargunv.regionalpreferences.internal.calendarTypeForBcp47
import dev.sargunv.regionalpreferences.internal.dayOfWeekForAndroidLocalePreferences
import dev.sargunv.regionalpreferences.internal.hourCycleForBcp47
import dev.sargunv.regionalpreferences.internal.hourCycleForUnicodePattern
import dev.sargunv.regionalpreferences.internal.numberSeparatorsOrNull
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

@Volatile private var applicationContext: Context? = null

internal actual fun platformMeasurementSystem(): MeasurementSystem? =
  readMeasurementSystemForLocale(Locale.getDefault())

internal actual fun platformFirstDayOfWeek(): DayOfWeek? =
  readFirstDayOfWeekForLocale(Locale.getDefault())

internal actual fun platformCalendarType(): CalendarType? =
  readCalendarTypeForLocale(Locale.getDefault())

internal actual fun platformNumberSeparators(): NumberSeparators? =
  readNumberSeparatorsForLocale(Locale.getDefault())

internal actual fun platformHourCycle(): HourCycle? = readHourCycleForLocale(Locale.getDefault())

internal actual fun platformObserve(onChange: (RegionalPreferences) -> Unit): AutoCloseable =
  applicationContext?.observeRegionalPreferences(onChange) ?: AutoCloseable {}

/**
 * Stores the application context used by [SystemRegionalPreferences.observe] and to read Android's
 * 12/24-hour clock setting (`Settings.System.TIME_12_24`).
 *
 * [RegionalPreferencesInitializer] calls this at startup. Call it from `Application.onCreate` only
 * if your app disables AndroidX App Startup.
 */
public fun SystemRegionalPreferences.initialize(context: Context) {
  applicationContext = context.applicationContext ?: context
}

/** Like [SystemRegionalPreferences.read], but for [locale] instead of `Locale.getDefault()`. */
public fun SystemRegionalPreferences.read(locale: Locale): RegionalPreferences =
  readForLocale(locale, readSystemTime1224(applicationContext))

/**
 * Like [SystemRegionalPreferences.observe], but registers its receiver for
 * [Intent.ACTION_LOCALE_CHANGED] and [Intent.ACTION_TIME_CHANGED] on this context, so it needs no
 * [SystemRegionalPreferences.initialize] call.
 *
 * [onChange] runs on the main thread, with preferences read for the first locale in the context's
 * configuration.
 */
public fun Context.observeRegionalPreferences(
  onChange: (RegionalPreferences) -> Unit,
): AutoCloseable {
  val lastTime1224 = AtomicReference(readSystemTime1224(this))
  val receiver =
    object : BroadcastReceiver() {
      override fun onReceive(context: Context, intent: Intent) {
        val currentTime1224 =
          when (intent.action) {
            Intent.ACTION_LOCALE_CHANGED -> {
              readSystemTime1224(context).also { lastTime1224.set(it) }
            }
            Intent.ACTION_TIME_CHANGED -> {
              val current = readSystemTime1224(context)
              if (lastTime1224.getAndSet(current) == current) return
              current
            }
            else -> return
          }
        val locales = context.resources.configuration.locales
        val locale = if (!locales.isEmpty) locales[0] else Locale.getDefault()
        onChange(readForLocale(locale, currentTime1224))
      }
    }
  val filter =
    IntentFilter().apply {
      addAction(Intent.ACTION_LOCALE_CHANGED)
      addAction(Intent.ACTION_TIME_CHANGED)
    }
  ContextCompat.registerReceiver(this, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
  val closed = AtomicBoolean(false)
  return AutoCloseable {
    if (closed.compareAndSet(false, true)) {
      runCatching { unregisterReceiver(receiver) }
    }
  }
}

private fun readForLocale(locale: Locale, systemTime1224: String?): RegionalPreferences =
  RegionalPreferences(
    measurementSystem = readMeasurementSystemForLocale(locale),
    firstDayOfWeek = readFirstDayOfWeekForLocale(locale),
    calendarType = readCalendarTypeForLocale(locale),
    numberSeparators = readNumberSeparatorsForLocale(locale),
    hourCycle = readHourCycleForLocale(locale, systemTime1224),
  )

internal fun readMeasurementSystemForLocale(locale: Locale): MeasurementSystem? = runCatching {
  if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return@runCatching null
  when (LocaleData.getMeasurementSystem(ULocale.forLocale(locale))) {
    LocaleData.MeasurementSystem.SI -> MeasurementSystem.Metric
    LocaleData.MeasurementSystem.US -> MeasurementSystem.Us
    LocaleData.MeasurementSystem.UK -> MeasurementSystem.Uk
    else -> null
  }
}
  .getOrNull()

internal fun readFirstDayOfWeekForLocale(locale: Locale): DayOfWeek? = runCatching {
  dayOfWeekForAndroidLocalePreferences(LocalePreferences.getFirstDayOfWeek(locale, true))
}
  .getOrNull()

internal fun readCalendarTypeForLocale(locale: Locale): CalendarType? = runCatching {
  calendarTypeForBcp47(LocalePreferences.getCalendarType(locale, true))
}
  .getOrNull()

internal fun readNumberSeparatorsForLocale(locale: Locale): NumberSeparators? = runCatching {
  val symbols = IcuDecimalFormatSymbols.getInstance(locale)
  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
    numberSeparatorsOrNull(symbols.decimalSeparatorString, symbols.groupingSeparatorString)
  } else {
    numberSeparatorsOrNull(
      symbols.decimalSeparator.toString(),
      symbols.groupingSeparator.toString(),
    )
  }
}
  .getOrNull()

internal fun readHourCycleForLocale(
  locale: Locale,
  systemTime1224: String? = readSystemTime1224(applicationContext),
): HourCycle? = runCatching {
  when (systemTime1224) {
    "24" -> hourCycleForUnicodePattern(AndroidDateFormat.getBestDateTimePattern(locale, "Hm"))
    "12" -> hourCycleForUnicodePattern(AndroidDateFormat.getBestDateTimePattern(locale, "hm"))
    else -> hourCycleForBcp47(LocalePreferences.getHourCycle(locale, true))
  }
}
  .getOrNull()

private fun readSystemTime1224(context: Context?): String? {
  if (context == null) return null
  return runCatching {
    Settings.System.getString(context.contentResolver, Settings.System.TIME_12_24)
  }
    .getOrNull()
}
