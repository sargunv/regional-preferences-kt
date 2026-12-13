package dev.sargunv.regionalpreferences.internal

import dev.sargunv.regionalpreferences.CalendarType
import dev.sargunv.regionalpreferences.DayOfWeek
import dev.sargunv.regionalpreferences.HourCycle
import dev.sargunv.regionalpreferences.MeasurementSystem
import dev.sargunv.regionalpreferences.NumberSeparators
import java.lang.foreign.Arena
import java.lang.foreign.FunctionDescriptor
import java.lang.foreign.Linker
import java.lang.foreign.MemorySegment
import java.lang.foreign.SymbolLookup
import java.lang.foreign.ValueLayout
import java.nio.charset.StandardCharsets

internal object WindowsRegionalPreferences {
  private val getLocaleInfoEx by lazy {
    Linker.nativeLinker()
      .downcallHandle(
        SymbolLookup.libraryLookup("kernel32", Arena.global()).findOrThrow("GetLocaleInfoEx"),
        FunctionDescriptor.of(
          ValueLayout.JAVA_INT,
          ValueLayout.ADDRESS,
          ValueLayout.JAVA_INT,
          ValueLayout.ADDRESS,
          ValueLayout.JAVA_INT,
        ),
      )
  }

  fun measurementSystem(localeName: String? = null): MeasurementSystem? =
    getLocaleInt(localeName, LocaleIMeasure)?.let(::measurementSystemForWindows)

  fun firstDayOfWeek(localeName: String? = null): DayOfWeek? =
    getLocaleInt(localeName, LocaleIFirstDayOfWeek)?.let(::dayOfWeekForWindows)

  fun calendarType(localeName: String? = null): CalendarType? =
    getLocaleInt(localeName, LocaleICalendarType)?.let(::calendarTypeForWindows)

  fun numberSeparators(localeName: String? = null): NumberSeparators? {
    val decimal = getLocaleString(localeName, LocaleSDecimal)
    val grouping = getLocaleString(localeName, LocaleSThousand)
    return numberSeparatorsOrNull(decimal, grouping)
  }

  fun hourCycle(localeName: String? = null): HourCycle? =
    hourCycleForWindowsTimeFormat(getLocaleString(localeName, LocaleSShortTime))
      ?: hourCycleForWindowsTimeFormat(getLocaleString(localeName, LocaleSTimeFormat))

  private fun getLocaleInt(localeName: String?, lcType: Int): Int? = runCatching {
    Arena.ofConfined().use { arena ->
      val localeArg =
        if (localeName == null) MemorySegment.NULL
        else arena.allocateFrom(localeName, StandardCharsets.UTF_16LE)
      val output = arena.allocate(ValueLayout.JAVA_INT)
      val written =
        getLocaleInfoEx.invokeWithArguments(
          localeArg,
          lcType or LocaleReturnNumber,
          output,
          Int.SIZE_BYTES / Char.SIZE_BYTES,
        ) as Int
      if (written == 0) null else output.get(ValueLayout.JAVA_INT, 0)
    }
  }
    .getOrNull()

  private fun getLocaleString(localeName: String?, lcType: Int): String? = runCatching {
    Arena.ofConfined().use { arena ->
      val localeArg =
        if (localeName == null) MemorySegment.NULL
        else arena.allocateFrom(localeName, StandardCharsets.UTF_16LE)
      val bufferChars = 128
      val buffer = arena.allocate(ValueLayout.JAVA_CHAR, bufferChars.toLong())
      val written =
        getLocaleInfoEx.invokeWithArguments(localeArg, lcType, buffer, bufferChars) as Int
      if (written <= 0) null else buffer.getString(0, StandardCharsets.UTF_16LE)
    }
  }
    .getOrNull()

  private const val LocaleIMeasure = 0x0000000D
  private const val LocaleSDecimal = 0x0000000E
  private const val LocaleSThousand = 0x0000000F
  private const val LocaleSShortTime = 0x00000079
  private const val LocaleSTimeFormat = 0x00001003
  private const val LocaleICalendarType = 0x00001009
  private const val LocaleIFirstDayOfWeek = 0x0000100C
  private const val LocaleReturnNumber = 0x20000000
}
