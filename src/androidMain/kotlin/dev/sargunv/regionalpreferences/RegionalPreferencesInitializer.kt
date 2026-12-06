package dev.sargunv.regionalpreferences

import android.content.Context
import androidx.startup.Initializer

/**
 * AndroidX App Startup initializer that captures the application [Context] so
 * [SystemRegionalPreferences.observe] can listen for system locale changes without manual setup.
 *
 * If your app disables App Startup, call [SystemRegionalPreferences.initialize] from
 * `Application.onCreate` instead.
 */
public class RegionalPreferencesInitializer : Initializer<Unit> {
  override fun create(context: Context) {
    SystemRegionalPreferences.initialize(context)
  }

  override fun dependencies(): List<Class<out Initializer<*>>> = emptyList()
}
