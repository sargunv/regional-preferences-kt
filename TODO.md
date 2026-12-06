# TODO

## Additional preferences

- **Hour cycle (`H11`, `H12`, `H23`, `H24`):**
  - Android: `LocalePreferences.getHourCycle` plus `DateFormat.is24HourFormat`
    on pre-API 34 (using the auto-initialized application `Context`).
  - Apple (Native & macOS JVM):
    `NSDateFormatter.dateFormatFromTemplate("j", 0, NSLocale.currentLocale)`.
  - Linux: query GNOME's `org.gnome.desktop.interface` `clock-format` (via
    `org.freedesktop.portal.Settings` / D-Bus), falling back to `LC_TIME`
    `T_FMT` for KDE and wlroots desktops.
  - Windows: inspect `LOCALE_SSHORTTIME` (falling back to `LOCALE_STIMEFORMAT`).
  - Web: `Intl.DateTimeFormat().resolvedOptions().hourCycle`.
- **Temperature unit (`Celsius`, `Fahrenheit`):**
  - Android: `LocalePreferences.getTemperatureUnit`.
  - Apple (Native & macOS JVM): format `0 °C` through `NSMeasurementFormatter`
    (no public ObjC `NSLocaleKey` exists, and `UnitTemperature(forLocale:)` is
    Swift-only).
  - Linux, Windows, and Web: return `null` and add
    `RegionDefaults.temperatureUnit(regionCode)`.

## Desktop change notifications

- **macOS JVM:** observe `NSCurrentLocaleDidChangeNotification` over FFM.
- **Windows (JVM & Native):** listen for `WM_SETTINGCHANGE` (`"intl"`).

## Testing & publishing

- Add browser test runs (in addition to Node.js) to exercise `window`
  `languagechange` observation.
- Add a release workflow to publish tagged releases to Maven Central.
