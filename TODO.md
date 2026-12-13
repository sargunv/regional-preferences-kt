# TODO

## Additional preferences

- **Temperature unit (`Celsius`, `Fahrenheit`):**
  - Android: `LocalePreferences.getTemperatureUnit`.
  - Apple (Native & macOS JVM): format `0 °C` through `NSMeasurementFormatter`
    (no public ObjC `NSLocaleKey` exists, and `UnitTemperature(forLocale:)` is
    Swift-only).
  - Linux, Windows, and Web: return `null` and add
    `RegionDefaults.temperatureUnit(regionCode)`.
- **GNOME 12/24-hour clock override on Linux:** query
  `org.gnome.desktop.interface` `clock-format` (via
  `org.freedesktop.portal.Settings` / D-Bus) before falling back to `LC_TIME`
  `T_FMT`.

## Desktop change notifications

- **macOS JVM:** observe `NSCurrentLocaleDidChangeNotification` over FFM.
- **Windows (JVM & Native):** listen for `WM_SETTINGCHANGE` (`"intl"`).

## Testing & publishing

- Add browser test runs (in addition to Node.js) to exercise `window`
  `languagechange` observation.
