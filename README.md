# Vega Launcher

A fast, minimal, text-first Android home screen launcher built with Kotlin and Jetpack Compose.

## Features

- **Home Screen**
  - One-handed **Clock & Status block** positioned just above favorites (or **Top of screen** via Settings → Features) with Digital, Stacked two-tone, Minimal, or Hidden styles (`12h` / `24h` / `System`)
  - Compact **Battery %** indicator and optional on-device **Daily Steps** counter below the clock
  - Weather line powered by the free [Open-Meteo](https://open-meteo.com/) API with **Color** or **Monochrome** weather icons (city search or optional coarse GPS, 30m/60m `WorkManager` refresh)
  - Configurable favorites & **Home Folders** (1–12 favorites, group multiple apps + dynamic **App Shortcuts**, 2×2 folder preview badges)
  - Optional Android **AppWidgets** in the open top space (`Top of screen`), `Above favorites`, or `Below favorites`, horizontally stackable, resizable & removable
  - Optional next calendar event line & active media playback controls
  - Unread notification dots & spring-animated **expandable Home notification previews** with instant **Dismiss (`×`)** support
  - Larger (`58.dp`) themeable & gesture-customizable **floating circular action button** at bottom-right (long-press button to customize Single tap, Double tap, Swipe up, Swipe down) and list-aligned right-edge **Alphabet Wave** scroller

- **App Drawer**
  - Distraction-free alphabetical list of installed apps starting cleanly from the top edge (auto-updates on install/uninstall, supports Work Profile)
  - Right-edge **curved wave A–Z fast scroller** with active section letters, thumb-tracking letter pill & per-letter haptic feedback
  - Bottom-right **floating circular search button** that expands into a **top-docked search bar** when typing — press Enter on a single match to launch, evaluate math/unit conversions inline, or fall back to web search

- **Gestures & Anchored Pop-Up Menus**
  - Default **Swipe Left** for App Drawer, **Swipe Up** for App Search, **Swipe Down** for Notifications, **Double Tap** for Lock screen, **Long Press** empty space for the animated **Home Customize Menu** (Settings, Look, Features, Add Widget, Create Folder) — all remappable
  - Anchored spring-animated **App Pop-Up Card** emerging right beside the pressed row with collapsible **App Shortcuts**, Add/Remove Favorites, Add to Folder, Rename, Hide, App Info, and Uninstall

- **Settings Search, Icon Customization & Backup**
  - Categorized Settings hub with live **Search settings…** bar (`Features`, `Look`, `Home & Apps`, `Gestures`, `Permissions`, `Backup & About`)
  - Light / Dark / System theme, Pure Black AMOLED mode, Material You dynamic colors, custom accent presets & wallpaper scrim
  - **Icons, Packs & Shapes** (`Settings → Look`): live icon preview strip, ADW/Nova/Lawnchair **Icon Pack** support, selectable **Icon Shapes** (`Original`, `Circle`, `Squircle`, `Rounded Square`, `Teardrop`), resizable **Icon Size (`20–44 dp`)**, and Android 13+ **theme-tinted monochrome badges**
  - Full JSON backup & restore via Storage Access Framework
  - Built-in **In-App Updates** from GitHub Releases under Settings → Backup & About (signed consistently with `ci/debug-signing.p12`)

## Optional Permissions

- **Notification Access**: Used locally on-device for unread dots, dismissible inline home previews, and now-playing music controls.
- **Accessibility Service**: Optional, used only for double-tap to lock the screen (`GLOBAL_ACTION_LOCK_SCREEN`).
- **Coarse Location**: Optional for automatic local weather (you can also pick any city manually).
- **Read Calendar**: Optional for displaying your next upcoming event under the clock.
- **Physical Activity (`ACTIVITY_RECOGNITION`)**: Optional for counting daily steps on-device under the clock.
- **Expand Status Bar / Delete Packages**: Used for swipe-down notification shade and uninstalling apps from the anchored pop-up menu.

## Build & Releases

Every push to `main` builds `:app:testDebugUnitTest` and `:app:assembleRelease` via [`.github/workflows/build.yml`](.github/workflows/build.yml) and publishes the APK to GitHub Releases.
