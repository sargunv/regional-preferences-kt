package dev.sargunv.regionalpreferences

/** A clock hour numbering cycle (Unicode BCP 47 `hc` values). */
public enum class HourCycle {
  /** 12-hour clock numbered 0–11 (`h11`). */
  H11,

  /** 12-hour clock numbered 1–12 (`h12`). */
  H12,

  /** 24-hour clock numbered 0–23 (`h23`). */
  H23,

  /** 24-hour clock numbered 1–24 (`h24`). */
  H24,
}
