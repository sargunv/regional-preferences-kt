package dev.sargunv.regionalpreferences

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.icu.text.DecimalFormatSymbols as IcuDecimalFormatSymbols
import android.icu.util.LocaleData
import android.icu.util.ULocale
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.core.text.util.LocalePreferences
import dev.sargunv.regionalpreferences.internal.calendarTypeForBcp47
import dev.sargunv.regionalpreferences.internal.dayOfWeekForAndroidLocalePreferences
import dev.sargunv.regionalpreferences.internal.numberSeparatorsOrNull
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

@Volatile private var applicationContext: Context? = null

internal actual fun platformMeasurementSystem(): MeasurementSystem? =
  readMeasurementSystemForLocale(Locale.getDefault())

internal actual fun platformFirstDayOfWeek(): DayOfWeek? =
  readFirstDayOfWeekForLocale(Locale.getDefault())

internal actual fun platformCalendarType(): CalendarType? =
  readCalendarTypeForLocale(Locale.getDefault())

internal actual fun platformNumberSeparators(): NumberSeparators? =
  readNumberSeparatorsForLocale(Locale.getDefault())

internal actual fun platformObserve(onChange: (RegionalPreferences) -> Unit): AutoCloseable =
  applicationContext?.observeRegionalPreferences(onChange) ?: AutoCloseable {}

/**
 * Provides an Android [Context] for [SystemRegionalPreferences.observe].
 *
 * Called automatically at app startup by [RegionalPreferencesInitializer]. Only needed if your app
 * disables AndroidX App Startup.
 */
public fun SystemRegionalPreferences.initialize(context: Context) {
  applicationContext = context.applicationContext ?: context
}

/** Reads all supported regional preferences for a specific Android [locale]. */
public fun SystemRegionalPreferences.read(locale: Locale): RegionalPreferences =
  RegionalPreferences(
    measurementSystem = readMeasurementSystemForLocale(locale),
    firstDayOfWeek = readFirstDayOfWeekForLocale(locale),
    calendarType = readCalendarTypeForLocale(locale),
    numberSeparators = readNumberSeparatorsForLocale(locale),
  )

/**
 * Registers a [BroadcastReceiver] on this [Context] for [Intent.ACTION_LOCALE_CHANGED] and invokes
 * [onChange] with freshly read [RegionalPreferences] when the system locale changes.
 *
 * [onChange] runs on the main thread and receives preferences read for the first locale in this
 * context's configuration.
 *
 * Close the returned [AutoCloseable] to unregister the receiver. Closing more than once is a no-op.
 */
public fun Context.observeRegionalPreferences(
  onChange: (RegionalPreferences) -> Unit,
): AutoCloseable {
  val receiver =
    object : BroadcastReceiver() {
      override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_LOCALE_CHANGED) {
          val locales = context.resources.configuration.locales
          val prefs =
            if (!locales.isEmpty) {
              SystemRegionalPreferences.read(locales[0])
            } else {
              SystemRegionalPreferences.read()
            }
          onChange(prefs)
        }
      }
    }
  ContextCompat.registerReceiver(
    this,
    receiver,
    IntentFilter(Intent.ACTION_LOCALE_CHANGED),
    ContextCompat.RECEIVER_NOT_EXPORTED,
  )
  val closed = AtomicBoolean(false)
  return AutoCloseable {
    if (closed.compareAndSet(false, true)) {
      runCatching { unregisterReceiver(receiver) }
    }
  }
}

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
