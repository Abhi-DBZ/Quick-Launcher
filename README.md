# Vega Launcher

A fast, minimal, text-first Android home screen launcher built with Kotlin and Jetpack Compose.

## Features

- **Home Screen**
  - Clock & date (Digital, Minimal, or Hidden; 12h / 24h / System format)
  - Weather line powered by the free [Open-Meteo](https://open-meteo.com/) API (city search or optional coarse GPS, 30m/60m `WorkManager` refresh)
  - Configurable favorites list (1–12 apps, left/center/right aligned)
  - Optional Android AppWidget area (above or below favorites, resizable & removable)
  - Optional next calendar event line & active media playback controls
  - Unread notification dots & home screen preview for selected apps

- **App Drawer**
  - Alphabetical list of installed apps (auto-updates on install/uninstall, supports Work Profile)
  - Right-edge A–Z fast scroller with per-letter haptic feedback
  - Bottom search bar in thumb reach — press Enter on a single match to launch, or fall back to web search

- **Gestures & Long-Press Menu**
  - Swipe up, swipe down, swipe left, swipe right, double tap (Sleep blackout screen or custom action), and long press on empty space — all remappable in Settings
  - App long-press menu: App Shortcuts, Add/Remove Favorites, Rename, Hide, App Info, Uninstall

- **Customization & Backup**
  - Light / Dark / System theme, Pure Black AMOLED mode, Material You dynamic colors + custom accent presets
  - System wallpaper with adjustable tint opacity or solid background
  - Font family, text size, optional lazy icons & ADW/Nova/Lawnchair icon pack support
  - Full JSON backup & restore via Storage Access Framework

## Optional Permissions

- **Coarse Location**: Optional for automatic local weather (you can also pick any city manually).
- **Read Calendar**: Optional for displaying your next upcoming event under the clock.
- **Expand Status Bar / Delete Packages**: Used for swipe-down notification shade and uninstalling apps from the long-press menu.

> Note: Direct-install (sideloaded) builds omit `BIND_ACCESSIBILITY_SERVICE` and `BIND_NOTIFICATION_LISTENER_SERVICE` so Google Play Protect does not block installation outside the Play Store.

## Build & Releases

Every push to `main` builds `:app:testDebugUnitTest` and `:app:assembleRelease` via [`.github/workflows/build.yml`](.github/workflows/build.yml) and publishes the APK to GitHub Releases.
