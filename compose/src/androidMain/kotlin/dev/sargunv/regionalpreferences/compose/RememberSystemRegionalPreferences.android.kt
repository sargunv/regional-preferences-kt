package dev.sargunv.regionalpreferences.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import dev.sargunv.regionalpreferences.RegionalPreferences
import dev.sargunv.regionalpreferences.SystemRegionalPreferences
import dev.sargunv.regionalpreferences.read

@Composable
public actual fun rememberSystemRegionalPreferences(): RegionalPreferences {
  val configuration = LocalConfiguration.current
  val locales = configuration.locales
  val primaryLocale = if (locales.isEmpty) null else locales[0]
  return remember(primaryLocale) {
    if (primaryLocale != null) {
      SystemRegionalPreferences.read(primaryLocale)
    } else {
      SystemRegionalPreferences.read()
    }
  }
}
