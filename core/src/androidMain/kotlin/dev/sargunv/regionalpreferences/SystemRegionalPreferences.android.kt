package dev.sargunv.regionalpreferences

import android.icu.text.DecimalFormatSymbols as IcuDecimalFormatSymbols
import android.icu.util.LocaleData
import android.icu.util.ULocale
import android.os.Build
import androidx.core.text.util.LocalePreferences
import dev.sargunv.regionalpreferences.internal.calendarTypeForBcp47
import dev.sargunv.regionalpreferences.internal.dayOfWeekForAndroidLocalePreferences
import dev.sargunv.regionalpreferences.internal.numberSeparatorsOrNull
import java.util.Locale

internal actual fun platformMeasurementSystem(): MeasurementSystem? =
  readMeasurementSystemForLocale(Locale.getDefault())

internal actual fun platformFirstDayOfWeek(): DayOfWeek? =
  readFirstDayOfWeekForLocale(Locale.getDefault())

internal actual fun platformCalendarType(): CalendarType? =
  readCalendarTypeForLocale(Locale.getDefault())

internal actual fun platformNumberSeparators(): NumberSeparators? =
  readNumberSeparatorsForLocale(Locale.getDefault())

/** Reads all supported regional preferences for a specific Android [locale]. */
public fun SystemRegionalPreferences.read(locale: Locale): RegionalPreferences =
  RegionalPreferences(
    measurementSystem = readMeasurementSystemForLocale(locale),
    firstDayOfWeek = readFirstDayOfWeekForLocale(locale),
    calendarType = readCalendarTypeForLocale(locale),
    numberSeparators = readNumberSeparatorsForLocale(locale),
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
