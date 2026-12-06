package dev.sargunv.regionalpreferences.compose

import androidx.compose.runtime.Composable
import dev.sargunv.regionalpreferences.RegionalPreferences

/**
 * Remembers the current [RegionalPreferences] from the operating system or runtime and recomposes
 * when the platform notifies of locale or regional-preference changes.
 */
@Composable public expect fun rememberSystemRegionalPreferences(): RegionalPreferences
