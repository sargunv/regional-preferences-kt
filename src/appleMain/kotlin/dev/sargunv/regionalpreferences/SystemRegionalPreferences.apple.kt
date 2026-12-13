package dev.sargunv.regionalpreferences

import dev.sargunv.regionalpreferences.internal.calendarTypeForApple
import dev.sargunv.regionalpreferences.internal.dayOfWeekForApple
import dev.sargunv.regionalpreferences.internal.hourCycleForUnicodePattern
import dev.sargunv.regionalpreferences.internal.measurementSystemForApple
import dev.sargunv.regionalpreferences.internal.numberSeparatorsOrNull
import platform.Foundation.NSCalendar
import platform.Foundation.NSCurrentLocaleDidChangeNotification
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale
import platform.Foundation.NSLocaleMeasurementSystem
import platform.Foundation.NSNotificationCenter
import platform.Foundation.calendarIdentifier
import platform.Foundation.currentLocale
import platform.Foundation.decimalSeparator
import platform.Foundation.groupingSeparator

internal actual fun platformMeasurementSystem(): MeasurementSystem? = runCatching {
  measurementSystemForApple(
    NSLocale.currentLocale.objectForKey(NSLocaleMeasurementSystem) as? String,
  )
}
  .getOrNull()

internal actual fun platformFirstDayOfWeek(): DayOfWeek? = runCatching {
  dayOfWeekForApple(NSCalendar.currentCalendar.firstWeekday.toInt())
}
  .getOrNull()

internal actual fun platformCalendarType(): CalendarType? = runCatching {
  calendarTypeForApple(NSLocale.currentLocale.calendarIdentifier)
}
  .getOrNull()

internal actual fun platformNumberSeparators(): NumberSeparators? = runCatching {
  val locale = NSLocale.currentLocale
  numberSeparatorsOrNull(locale.decimalSeparator, locale.groupingSeparator)
}
  .getOrNull()

internal actual fun platformHourCycle(): HourCycle? = runCatching {
  val pattern = NSDateFormatter.dateFormatFromTemplate("j", 0u, NSLocale.currentLocale)
  hourCycleForUnicodePattern(pattern)
}
  .getOrNull()

internal actual fun platformObserve(onChange: (RegionalPreferences) -> Unit): AutoCloseable {
  val center = NSNotificationCenter.defaultCenter
  val observer =
    center.addObserverForName(
      name = NSCurrentLocaleDidChangeNotification,
      `object` = null,
      queue = null,
    ) { _ ->
      onChange(SystemRegionalPreferences.read())
    }
  var closed = false
  return AutoCloseable {
    if (!closed) {
      closed = true
      center.removeObserver(observer)
    }
  }
}
