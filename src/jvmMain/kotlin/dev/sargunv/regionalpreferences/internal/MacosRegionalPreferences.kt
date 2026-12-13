package dev.sargunv.regionalpreferences.internal

import dev.sargunv.regionalpreferences.CalendarType
import dev.sargunv.regionalpreferences.DayOfWeek
import dev.sargunv.regionalpreferences.HourCycle
import dev.sargunv.regionalpreferences.MeasurementSystem
import dev.sargunv.regionalpreferences.NumberSeparators

internal object MacosRegionalPreferences {
  fun measurementSystem(): MeasurementSystem? = runCatching {
    ObjectiveC.runInAutoreleasePool {
      val locale = ObjectiveC.sendClassPointer("NSLocale", "currentLocale")
      val key = ObjectiveC.nsString("kCFLocaleMeasurementSystemKey")
      val value = ObjectiveC.sendPointer(locale, "objectForKey:", key)
      measurementSystemForApple(ObjectiveC.utf8String(value))
    }
  }
    .getOrNull()

  fun firstDayOfWeek(): DayOfWeek? = runCatching {
    ObjectiveC.runInAutoreleasePool {
      val calendar = ObjectiveC.sendClassPointer("NSCalendar", "currentCalendar")
      val firstWeekday = ObjectiveC.sendLong(calendar, "firstWeekday").toInt()
      dayOfWeekForApple(firstWeekday)
    }
  }
    .getOrNull()

  fun calendarType(): CalendarType? = runCatching {
    ObjectiveC.runInAutoreleasePool {
      val locale = ObjectiveC.sendClassPointer("NSLocale", "currentLocale")
      val identifier = ObjectiveC.sendPointer(locale, "calendarIdentifier")
      calendarTypeForApple(ObjectiveC.utf8String(identifier))
    }
  }
    .getOrNull()

  fun numberSeparators(): NumberSeparators? = runCatching {
    ObjectiveC.runInAutoreleasePool {
      val locale = ObjectiveC.sendClassPointer("NSLocale", "currentLocale")
      val decimal = ObjectiveC.utf8String(ObjectiveC.sendPointer(locale, "decimalSeparator"))
      val grouping = ObjectiveC.utf8String(ObjectiveC.sendPointer(locale, "groupingSeparator"))
      numberSeparatorsOrNull(decimal, grouping)
    }
  }
    .getOrNull()

  fun hourCycle(): HourCycle? = runCatching {
    ObjectiveC.runInAutoreleasePool {
      val locale = ObjectiveC.sendClassPointer("NSLocale", "currentLocale")
      val template = ObjectiveC.nsString("j")
      val pattern =
        ObjectiveC.sendClassPointer(
          "NSDateFormatter",
          "dateFormatFromTemplate:options:locale:",
          template,
          0L,
          locale,
        )
      hourCycleForUnicodePattern(ObjectiveC.utf8String(pattern))
    }
  }
    .getOrNull()
}
