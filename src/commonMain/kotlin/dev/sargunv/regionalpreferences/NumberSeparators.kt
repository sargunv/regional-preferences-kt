package dev.sargunv.regionalpreferences

/**
 * Separators used when formatting decimal numbers.
 *
 * @property decimal Decimal radix separator (for example `"."` or `","`). Always non-empty.
 * @property grouping Digit grouping (thousands) separator (for example `","`, `"."`, or
 *   `"\u00A0"`). May be empty if the active regional format does not group digits.
 */
public data class NumberSeparators(
  public val decimal: String,
  public val grouping: String,
)
