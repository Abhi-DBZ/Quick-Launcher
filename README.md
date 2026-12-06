# Vega Launcher

A fast, minimal, text-first Android home screen launcher built with Kotlin and Jetpack Compose.

## Features

- **Home Screen**
  - Clock & date (Digital, Minimal, or Hidden; 12h / 24h / System format)
  - Weather line powered by the free [Open-Meteo](https://open-meteo.com/) API with weather icons (city search or optional coarse GPS, 30m/60m `WorkManager` refresh)
  - Configurable favorites list (1–12 apps, left/center/right aligned) with tactile press feedback
  - Optional Android AppWidget area (above or below favorites, resizable & removable)
  - Optional next calendar event line & active media playback controls
  - Unread notification dots & inline home screen notification previews for selected apps

- **App Drawer**
  - Alphabetical list of installed apps (auto-updates on install/uninstall, supports Work Profile)
  - Right-edge **curved wave A–Z fast scroller** with thumb-tracking letter pill & per-letter haptic feedback
  - Bottom search bar in thumb reach — press Enter on a single match to launch, evaluate math/unit conversions inline, or fall back to web search

- **Gestures & Long-Press Menu**
  - Swipe up, swipe down, swipe left, swipe right, double tap to lock screen (or blackout sleep), and long press on empty space — all remappable in Settings
  - App long-press menu: App Shortcuts, Add/Remove Favorites, Rename, Hide, App Info, Uninstall

- **Categorized Settings, Customization & Backup**
  - Clean categorized Settings hub (`Features`, `Look`, `Home & Apps`, `Gestures`, `Permissions`, `Backup & About`)
  - Light / Dark / System theme, Pure Black AMOLED mode, Material You dynamic colors + custom accent presets
  - System wallpaper with adjustable tint opacity or solid background
  - Font family, text size, optional lazy icons & ADW/Nova/Lawnchair icon pack support
  - Full JSON backup & restore via Storage Access Framework
  - Built-in **In-App Updates** from GitHub Releases under Settings → Backup & About

## Optional Permissions

- **Notification Access**: Used locally on-device for unread dots, inline home previews, and now-playing music controls.
- **Accessibility Service**: Optional, used only for double-tap to lock the screen (`GLOBAL_ACTION_LOCK_SCREEN`).
- **Coarse Location**: Optional for automatic local weather (you can also pick any city manually).
- **Read Calendar**: Optional for displaying your next upcoming event under the clock.
- **Expand Status Bar / Delete Packages**: Used for swipe-down notification shade and uninstalling apps from the long-press menu.

## Build & Releases

Every push to `main` builds `:app:testDebugUnitTest` and `:app:assembleRelease` via [`.github/workflows/build.yml`](.github/workflows/build.yml) and publishes the APK to GitHub Releases.
