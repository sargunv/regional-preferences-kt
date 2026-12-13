package dev.sargunv.regionalpreferences

import dev.sargunv.regionalpreferences.internal.LinuxRegionalPreferences
import dev.sargunv.regionalpreferences.internal.MacosRegionalPreferences
import dev.sargunv.regionalpreferences.internal.WindowsRegionalPreferences

private enum class HostOs {
  Macos,
  Linux,
  Windows,
  Other,
}

private val hostOs: HostOs by lazy {
  val osName = System.getProperty("os.name").orEmpty()
  when {
    osName.startsWith("Mac", ignoreCase = true) -> HostOs.Macos
    osName.startsWith("Linux", ignoreCase = true) -> HostOs.Linux
    osName.startsWith("Windows", ignoreCase = true) -> HostOs.Windows
    else -> HostOs.Other
  }
}

internal actual fun platformMeasurementSystem(): MeasurementSystem? =
  when (hostOs) {
    HostOs.Macos -> MacosRegionalPreferences.measurementSystem()
    HostOs.Linux -> LinuxRegionalPreferences.environmentMeasurementSystem
    HostOs.Windows -> WindowsRegionalPreferences.measurementSystem()
    HostOs.Other -> null
  }

internal actual fun platformFirstDayOfWeek(): DayOfWeek? =
  when (hostOs) {
    HostOs.Macos -> MacosRegionalPreferences.firstDayOfWeek()
    HostOs.Linux -> LinuxRegionalPreferences.environmentFirstDayOfWeek
    HostOs.Windows -> WindowsRegionalPreferences.firstDayOfWeek()
    HostOs.Other -> null
  }

internal actual fun platformCalendarType(): CalendarType? =
  when (hostOs) {
    HostOs.Macos -> MacosRegionalPreferences.calendarType()
    HostOs.Linux -> null
    HostOs.Windows -> WindowsRegionalPreferences.calendarType()
    HostOs.Other -> null
  }

internal actual fun platformNumberSeparators(): NumberSeparators? =
  when (hostOs) {
    HostOs.Macos -> MacosRegionalPreferences.numberSeparators()
    HostOs.Linux -> LinuxRegionalPreferences.environmentNumberSeparators
    HostOs.Windows -> WindowsRegionalPreferences.numberSeparators()
    HostOs.Other -> null
  }

internal actual fun platformHourCycle(): HourCycle? =
  when (hostOs) {
    HostOs.Macos -> MacosRegionalPreferences.hourCycle()
    HostOs.Linux -> LinuxRegionalPreferences.environmentHourCycle
    HostOs.Windows -> WindowsRegionalPreferences.hourCycle()
    HostOs.Other -> null
  }

internal actual fun platformObserve(onChange: (RegionalPreferences) -> Unit): AutoCloseable =
  AutoCloseable {}
