package dev.sargunv.regionalpreferences.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import dev.sargunv.regionalpreferences.RegionalPreferences
import dev.sargunv.regionalpreferences.SystemRegionalPreferences

@Composable
public actual fun rememberSystemRegionalPreferences(): RegionalPreferences = remember {
  SystemRegionalPreferences.read()
}
