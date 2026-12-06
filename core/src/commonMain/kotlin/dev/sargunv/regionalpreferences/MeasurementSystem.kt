package dev.sargunv.regionalpreferences

/** The measurement system preferred by the user's regional settings. */
public enum class MeasurementSystem {
  /** Metric / SI units (meters, kilometers, kilograms). */
  Metric,

  /** United States customary units (feet, miles, pounds). */
  Us,

  /** United Kingdom imperial/mixed units (yards, miles, stones/pounds). */
  Uk,
}
