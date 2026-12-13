package dev.sargunv.regionalpreferences.internal

import dev.sargunv.regionalpreferences.DayOfWeek
import dev.sargunv.regionalpreferences.HourCycle
import dev.sargunv.regionalpreferences.MeasurementSystem
import dev.sargunv.regionalpreferences.NumberSeparators
import java.lang.foreign.Arena
import java.lang.foreign.FunctionDescriptor
import java.lang.foreign.Linker
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout

internal object LinuxRegionalPreferences {
  private val linker = Linker.nativeLinker()

  private val newlocale by lazy {
    downcall(
      "newlocale",
      FunctionDescriptor.of(
        ValueLayout.ADDRESS,
        ValueLayout.JAVA_INT,
        ValueLayout.ADDRESS,
        ValueLayout.ADDRESS,
      ),
    )
  }

  private val nlLanginfoL by lazy {
    downcall(
      "nl_langinfo_l",
      FunctionDescriptor.of(ValueLayout.ADDRESS, ValueLayout.JAVA_INT, ValueLayout.ADDRESS),
    )
  }

  private val freelocale by lazy {
    downcall("freelocale", FunctionDescriptor.ofVoid(ValueLayout.ADDRESS))
  }

  /** The environment glibc resolves is fixed for the lifetime of the JVM process. */
  val environmentMeasurementSystem: MeasurementSystem? by lazy { measurementSystem() }
  val environmentFirstDayOfWeek: DayOfWeek? by lazy { firstDayOfWeek() }
  val environmentNumberSeparators: NumberSeparators? by lazy { numberSeparators() }
  val environmentHourCycle: HourCycle? by lazy { hourCycle() }

  fun measurementSystem(localeName: String = ""): MeasurementSystem? =
    withPosixLocale(LcMeasurementMask, localeName) { locale ->
      val result =
        nlLanginfoL.invokeWithArguments(NlMeasurementMeasurement, locale) as MemorySegment
      if (result == MemorySegment.NULL) return@withPosixLocale null
      val value = result.reinterpret(1).get(ValueLayout.JAVA_BYTE, 0).toInt() and 0xFF
      measurementSystemForGlibc(value)
    }

  fun firstDayOfWeek(localeName: String = ""): DayOfWeek? =
    withPosixLocale(LcTimeMask, localeName) { locale ->
      val baseResult = nlLanginfoL.invokeWithArguments(NlTimeWeek1stDay, locale) as MemorySegment
      val firstResult = nlLanginfoL.invokeWithArguments(NlTimeFirstWeekday, locale) as MemorySegment
      if (baseResult == MemorySegment.NULL || firstResult == MemorySegment.NULL) {
        return@withPosixLocale null
      }
      // glibc encodes _NL_TIME_WEEK_1STDAY directly in the returned pointer value (e.g. 19971130).
      val week1stDay = baseResult.address().toInt()
      val firstWeekday = firstResult.reinterpret(1).get(ValueLayout.JAVA_BYTE, 0).toInt() and 0xFF
      dayOfWeekForGlibc(week1stDay, firstWeekday)
    }

  fun numberSeparators(localeName: String = ""): NumberSeparators? =
    withPosixLocale(LcNumericMask, localeName) { locale ->
      val decResult = nlLanginfoL.invokeWithArguments(RadixChar, locale) as MemorySegment
      val thoResult = nlLanginfoL.invokeWithArguments(ThouSep, locale) as MemorySegment
      val decimal =
        if (decResult == MemorySegment.NULL) null
        else decResult.reinterpret(Long.MAX_VALUE).getString(0)
      val grouping =
        if (thoResult == MemorySegment.NULL) null
        else thoResult.reinterpret(Long.MAX_VALUE).getString(0)
      numberSeparatorsOrNull(decimal, grouping)
    }

  fun hourCycle(localeName: String = ""): HourCycle? =
    withPosixLocale(LcTimeMask, localeName) { locale ->
      val result = nlLanginfoL.invokeWithArguments(TFmt, locale) as MemorySegment
      if (result == MemorySegment.NULL) return@withPosixLocale null
      hourCycleForStrftimeFormat(result.reinterpret(Long.MAX_VALUE).getString(0))
    }

  private inline fun <T> withPosixLocale(
    categoryMask: Int,
    localeName: String,
    block: (MemorySegment) -> T?,
  ): T? = runCatching {
    val locale =
      Arena.ofConfined().use { arena ->
        newlocale.invokeWithArguments(
          categoryMask,
          arena.allocateFrom(localeName),
          MemorySegment.NULL,
        ) as MemorySegment
      }
    if (locale == MemorySegment.NULL) return@runCatching null
    try {
      block(locale)
    } finally {
      freelocale.invokeWithArguments(locale)
    }
  }
    .getOrNull()

  private fun downcall(name: String, descriptor: FunctionDescriptor) =
    linker.downcallHandle(linker.defaultLookup().find(name).orElseThrow(), descriptor)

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
}
