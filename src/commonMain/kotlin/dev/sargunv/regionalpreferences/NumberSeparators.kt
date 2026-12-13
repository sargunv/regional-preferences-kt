package dev.sargunv.regionalpreferences

/**
 * The separators used to format numbers.
 *
 * @property decimal The decimal separator, such as `"."` or `","`. Readers never return it empty.
 * @property grouping The digit group separator, such as `","`, `"."`, or a no-break space. Empty
 *   when the regional format doesn't group digits.
 */
public data class NumberSeparators(
  public val decimal: String,
  public val grouping: String,
)
