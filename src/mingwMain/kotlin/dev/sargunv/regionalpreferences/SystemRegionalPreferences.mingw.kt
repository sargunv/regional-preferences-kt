package dev.sargunv.regionalpreferences

import dev.sargunv.regionalpreferences.internal.calendarTypeForWindows
import dev.sargunv.regionalpreferences.internal.dayOfWeekForWindows
import dev.sargunv.regionalpreferences.internal.hourCycleForWindowsTimeFormat
import dev.sargunv.regionalpreferences.internal.measurementSystemForWindows
import dev.sargunv.regionalpreferences.internal.numberSeparatorsOrNull
import kotlinx.cinterop.UIntVar
import kotlinx.cinterop.UShortVar
import kotlinx.cinterop.alloc
import kotlinx.cinterop.allocArray
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.toKStringFromUtf16
import kotlinx.cinterop.value
import platform.windows.GetLocaleInfoEx
import platform.windows.LOCALE_ICALENDARTYPE
import platform.windows.LOCALE_IFIRSTDAYOFWEEK
import platform.windows.LOCALE_IMEASURE
import platform.windows.LOCALE_RETURN_NUMBER
import platform.windows.LOCALE_SDECIMAL
import platform.windows.LOCALE_SSHORTTIME
import platform.windows.LOCALE_STHOUSAND
import platform.windows.LOCALE_STIMEFORMAT

internal actual fun platformMeasurementSystem(): MeasurementSystem? = windowsMeasurementSystem()

internal actual fun platformFirstDayOfWeek(): DayOfWeek? = windowsFirstDayOfWeek()

internal actual fun platformCalendarType(): CalendarType? = windowsCalendarType()

internal actual fun platformNumberSeparators(): NumberSeparators? = windowsNumberSeparators()

internal actual fun platformHourCycle(): HourCycle? = windowsHourCycle()

internal actual fun platformObserve(onChange: (RegionalPreferences) -> Unit): AutoCloseable =
  AutoCloseable {}

internal fun windowsMeasurementSystem(localeName: String? = null): MeasurementSystem? =
  getLocaleInt(localeName, LOCALE_IMEASURE.toUInt())?.let(::measurementSystemForWindows)

internal fun windowsFirstDayOfWeek(localeName: String? = null): DayOfWeek? =
  getLocaleInt(localeName, LOCALE_IFIRSTDAYOFWEEK.toUInt())?.let(::dayOfWeekForWindows)

internal fun windowsCalendarType(localeName: String? = null): CalendarType? =
  getLocaleInt(localeName, LOCALE_ICALENDARTYPE.toUInt())?.let(::calendarTypeForWindows)

internal fun windowsNumberSeparators(localeName: String? = null): NumberSeparators? {
  val decimal = getLocaleString(localeName, LOCALE_SDECIMAL.toUInt())
  val grouping = getLocaleString(localeName, LOCALE_STHOUSAND.toUInt())
  return numberSeparatorsOrNull(decimal, grouping)
}

internal fun windowsHourCycle(localeName: String? = null): HourCycle? =
  hourCycleForWindowsTimeFormat(getLocaleString(localeName, LOCALE_SSHORTTIME.toUInt()))
    ?: hourCycleForWindowsTimeFormat(getLocaleString(localeName, LOCALE_STIMEFORMAT.toUInt()))

private fun getLocaleInt(localeName: String?, lcType: UInt): Int? = runCatching {
  memScoped {
    val result = alloc<UIntVar>()
    val written =
      GetLocaleInfoEx(
        localeName,
        lcType or LOCALE_RETURN_NUMBER.toUInt(),
        result.ptr.reinterpret(),
        (UInt.SIZE_BYTES / UShort.SIZE_BYTES),
      )
    if (written == 0) null else result.value.toInt()
  }
}
  .getOrNull()

private fun getLocaleString(localeName: String?, lcType: UInt): String? = runCatching {
  memScoped {
    val bufferSize = 128
    val buffer = allocArray<UShortVar>(bufferSize)
    val written = GetLocaleInfoEx(localeName, lcType, buffer, bufferSize)
    if (written <= 0) null else buffer.toKStringFromUtf16()
  }
}
  .getOrNull()
