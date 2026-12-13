package dev.sargunv.regionalpreferences

import kotlin.jvm.JvmInline

/**
 * A calendar system, identified by its Unicode BCP 47 calendar ID (the `-u-ca-` value), such as
 * `"gregory"` or `"hebrew"`.
 *
 * Readers return lowercase IDs, including IDs that have no constant here.
 */
@JvmInline
public value class CalendarType(public val id: String) {
  public companion object {
    public val Gregorian: CalendarType = CalendarType("gregory")
    public val Buddhist: CalendarType = CalendarType("buddhist")
    public val Chinese: CalendarType = CalendarType("chinese")
    public val Coptic: CalendarType = CalendarType("coptic")
    public val Dangi: CalendarType = CalendarType("dangi")
    public val Ethiopic: CalendarType = CalendarType("ethiopic")
    public val EthiopicAmeteAlem: CalendarType = CalendarType("ethioaa")
    public val Hebrew: CalendarType = CalendarType("hebrew")
    public val Indian: CalendarType = CalendarType("indian")
    public val Islamic: CalendarType = CalendarType("islamic")
    public val IslamicCivil: CalendarType = CalendarType("islamic-civil")
    public val IslamicRgsa: CalendarType = CalendarType("islamic-rgsa")
    public val IslamicTbla: CalendarType = CalendarType("islamic-tbla")
    public val IslamicUmalqura: CalendarType = CalendarType("islamic-umalqura")
    public val Iso8601: CalendarType = CalendarType("iso8601")
    public val Japanese: CalendarType = CalendarType("japanese")
    public val Persian: CalendarType = CalendarType("persian")
    public val Roc: CalendarType = CalendarType("roc")
  }
}
