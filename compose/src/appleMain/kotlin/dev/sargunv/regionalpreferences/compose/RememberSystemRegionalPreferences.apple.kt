package dev.sargunv.regionalpreferences.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dev.sargunv.regionalpreferences.RegionalPreferences
import dev.sargunv.regionalpreferences.SystemRegionalPreferences
import platform.Foundation.NSCurrentLocaleDidChangeNotification
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue

@Composable
public actual fun rememberSystemRegionalPreferences(): RegionalPreferences {
  var preferences by remember { mutableStateOf(SystemRegionalPreferences.read()) }
  DisposableEffect(Unit) {
    val observer =
      NSNotificationCenter.defaultCenter.addObserverForName(
        name = NSCurrentLocaleDidChangeNotification,
        `object` = null,
        queue = NSOperationQueue.mainQueue,
      ) { _ ->
        preferences = SystemRegionalPreferences.read()
      }
    onDispose { NSNotificationCenter.defaultCenter.removeObserver(observer) }
  }
  return preferences
}
