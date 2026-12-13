package dev.sargunv.regionalpreferences

import dev.sargunv.regionalpreferences.internal.calendarTypeForBcp47
import dev.sargunv.regionalpreferences.internal.dayOfWeekForIso
import dev.sargunv.regionalpreferences.internal.hourCycleForBcp47
import dev.sargunv.regionalpreferences.internal.numberSeparatorsOrNull
import kotlin.js.JsAny
import kotlin.js.js

internal actual fun platformMeasurementSystem(): MeasurementSystem? = null

internal actual fun platformFirstDayOfWeek(): DayOfWeek? = dayOfWeekForIso(jsFirstDayOfWeek())

internal actual fun platformCalendarType(): CalendarType? = calendarTypeForBcp47(jsCalendarType())

internal actual fun platformNumberSeparators(): NumberSeparators? =
  numberSeparatorsOrNull(jsDecimalSeparator(), jsGroupingSeparator())

internal actual fun platformHourCycle(): HourCycle? = hourCycleForBcp47(jsHourCycle())

internal actual fun platformObserve(onChange: (RegionalPreferences) -> Unit): AutoCloseable {
  val listener =
    jsAddLanguageChangeListener { onChange(SystemRegionalPreferences.read()) }
      ?: return AutoCloseable {}
  var closed = false
  return AutoCloseable {
    if (!closed) {
      closed = true
      jsRemoveLanguageChangeListener(listener)
    }
  }
}

private fun jsAddLanguageChangeListener(callback: () -> Unit): JsAny? =
  js(
    """(() => {
      try {
        if (typeof window === "undefined" || typeof window.addEventListener !== "function") {
          return null;
        }
        const listener = () => { callback(); };
        window.addEventListener("languagechange", listener);
        return listener;
      } catch (e) {
        return null;
      }
    })()""",
  )

private fun jsRemoveLanguageChangeListener(listener: JsAny): Unit =
  js(
    """(() => {
      try {
        if (typeof window !== "undefined" && typeof window.removeEventListener === "function") {
          window.removeEventListener("languagechange", listener);
        }
      } catch (e) {}
    })()""",
  )

private fun jsFirstDayOfWeek(): Int =
  js(
    """(() => {
      try {
        const fmt = new Intl.DateTimeFormat();
        const tag = fmt.resolvedOptions().locale;
        if (!tag || typeof Intl.Locale !== "function") return -1;
        const loc = new Intl.Locale(tag);
        const info = typeof loc.getWeekInfo === "function" ? loc.getWeekInfo() : loc.weekInfo;
        return info && typeof info.firstDay === "number" ? info.firstDay : -1;
      } catch (e) {
        return -1;
      }
    })()""",
  )

private fun jsCalendarType(): String? =
  js(
    """(() => {
      try {
        const fmt = new Intl.DateTimeFormat();
        const cal = fmt.resolvedOptions().calendar;
        return cal != null ? cal : null;
      } catch (e) {
        return null;
      }
    })()""",
  )

private fun jsDecimalSeparator(): String? =
  js(
    """(() => {
      try {
        const fmt = new Intl.NumberFormat();
        const part = fmt.formatToParts(1000000.1).find(p => p.type === "decimal");
        return part ? part.value : null;
      } catch (e) {
        return null;
      }
    })()""",
  )

private fun jsGroupingSeparator(): String? =
  js(
    """(() => {
      try {
        const fmt = new Intl.NumberFormat();
        const part = fmt.formatToParts(1000000.1).find(p => p.type === "group");
        return part ? part.value : "";
      } catch (e) {
        return null;
      }
    })()""",
  )

private fun jsHourCycle(): String? =
  js(
    """(() => {
      try {
        const fmt = new Intl.DateTimeFormat(undefined, { hour: "numeric" });
        const hc = fmt.resolvedOptions().hourCycle;
        return typeof hc === "string" ? hc : null;
      } catch (e) {
        return null;
      }
    })()""",
  )
