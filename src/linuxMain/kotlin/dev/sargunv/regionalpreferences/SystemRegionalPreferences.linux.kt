package dev.sargunv.regionalpreferences

import dev.sargunv.regionalpreferences.internal.dayOfWeekForGlibc
import dev.sargunv.regionalpreferences.internal.hourCycleForStrftimeFormat
import dev.sargunv.regionalpreferences.internal.measurementSystemForGlibc
import dev.sargunv.regionalpreferences.internal.numberSeparatorsOrNull
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.CFunction
import kotlinx.cinterop.CPointer
import kotlinx.cinterop.get
import kotlinx.cinterop.invoke
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.toKString
import platform.posix.RTLD_LAZY
import platform.posix.dlopen
import platform.posix.dlsym
import platform.posix.freelocale
import platform.posix.locale_t
import platform.posix.newlocale

internal actual fun platformMeasurementSystem(): MeasurementSystem? = linuxMeasurementSystem()

internal actual fun platformFirstDayOfWeek(): DayOfWeek? = linuxFirstDayOfWeek()

internal actual fun platformCalendarType(): CalendarType? = null

internal actual fun platformNumberSeparators(): NumberSeparators? = linuxNumberSeparators()

internal actual fun platformHourCycle(): HourCycle? = linuxHourCycle()

internal actual fun platformObserve(onChange: (RegionalPreferences) -> Unit): AutoCloseable =
  AutoCloseable {}

internal fun linuxMeasurementSystem(localeName: String = ""): MeasurementSystem? =
  withPosixLocale(LcMeasurementMask, localeName) { locale ->
    val ptr = callNlLanginfoL(NlMeasurementMeasurement, locale) ?: return@withPosixLocale null
    val value = ptr[0].toInt() and 0xFF
    measurementSystemForGlibc(value)
  }

internal fun linuxFirstDayOfWeek(localeName: String = ""): DayOfWeek? =
  withPosixLocale(LcTimeMask, localeName) { locale ->
    val basePtr = callNlLanginfoL(NlTimeWeek1stDay, locale) ?: return@withPosixLocale null
    val firstPtr = callNlLanginfoL(NlTimeFirstWeekday, locale) ?: return@withPosixLocale null
    // glibc encodes _NL_TIME_WEEK_1STDAY directly in the returned pointer value (e.g. 19971130).
    val week1stDay = basePtr.rawValue.toLong().toInt()
    val firstWeekday = firstPtr[0].toInt() and 0xFF
    dayOfWeekForGlibc(week1stDay, firstWeekday)
  }

internal fun linuxNumberSeparators(localeName: String = ""): NumberSeparators? =
  withPosixLocale(LcNumericMask, localeName) { locale ->
    val decimal = callNlLanginfoL(RadixChar, locale)?.toKString()
    val grouping = callNlLanginfoL(ThouSep, locale)?.toKString()
    numberSeparatorsOrNull(decimal, grouping)
  }

internal fun linuxHourCycle(localeName: String = ""): HourCycle? =
  withPosixLocale(LcTimeMask, localeName) { locale ->
    val format = callNlLanginfoL(TFmt, locale)?.toKString()
    hourCycleForStrftimeFormat(format)
  }

private val nlLanginfoLFn: CPointer<CFunction<(Int, locale_t?) -> CPointer<ByteVar>?>>? by lazy {
  val handle = dlopen(null, RTLD_LAZY) ?: return@lazy null
  dlsym(handle, "nl_langinfo_l")?.reinterpret()
}

private fun callNlLanginfoL(item: Int, locale: locale_t): CPointer<ByteVar>? {
  val fn = nlLanginfoLFn ?: return null
  return fn(item, locale)
}

private inline fun <T> withPosixLocale(
  categoryMask: Int,
  localeName: String,
  block: (locale_t) -> T?,
): T? = runCatching {
  val locale = newlocale(categoryMask, localeName, null) ?: return@runCatching null
  try {
    block(locale)
  } finally {
    freelocale(locale)
  }
}
  .getOrNull()

// glibc <locale.h> / <langinfo.h> constants (identical across Linux x86_64 and aarch64)
private const val LcNumeric = 1
private const val LcTime = 2
private const val LcMeasurement = 11
private const val LcNumericMask = 1 shl LcNumeric
private const val LcTimeMask = 1 shl LcTime
private const val LcMeasurementMask = 1 shl LcMeasurement
private const val RadixChar = LcNumeric shl 16
private const val ThouSep = (LcNumeric shl 16) + 1
private const val TFmt = (LcTime shl 16) + 0x2A
private const val NlTimeWeek1stDay = (LcTime shl 16) + 0x66
private const val NlTimeFirstWeekday = (LcTime shl 16) + 0x68
private const val NlMeasurementMeasurement = LcMeasurement shl 16
