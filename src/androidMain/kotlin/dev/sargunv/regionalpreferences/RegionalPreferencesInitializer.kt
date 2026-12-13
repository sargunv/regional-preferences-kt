package dev.sargunv.regionalpreferences

import android.content.Context
import androidx.startup.Initializer

/**
 * AndroidX App Startup initializer that calls [SystemRegionalPreferences.initialize] with the
 * application [Context]. The library's manifest registers it, so apps don't need to.
 */
public class RegionalPreferencesInitializer : Initializer<Unit> {
  override fun create(context: Context) {
    SystemRegionalPreferences.initialize(context)
  }

  override fun dependencies(): List<Class<out Initializer<*>>> = emptyList()
}
