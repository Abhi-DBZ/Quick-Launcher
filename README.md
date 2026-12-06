# Vega Launcher

A fast, minimal, text-first Android home screen launcher built with Kotlin and Jetpack Compose.

## Features

- **Home Screen**
  - **30 Clock Styles** (Classic Clean, Lockscreen Bold, Aqua Split, Editorial Serif, Dot Matrix, Word Clock, Analog Dial, Dual Tiles, Swiss Rail, and more) with lower **Above apps** or **Top of screen** placement
  - **Unified Single-Row Status Strip**: compact temperature readout with layered color or monochrome weather icons, sleek capsule **Battery %** indicator, and on-device **Daily Steps** counter
  - Configurable favorites & **Home Folders** (1–12 favorites, selectable fixed folder icon glyphs, **List or Grid 2×–5×** layout, hide-names option, anchored folder popup, dynamic **App Shortcuts**)
  - Optional Android **AppWidgets** in the open top space (`Top of screen`), `Above favorites`, or `Below favorites`, horizontally stackable, resizable & removable
  - Optional next calendar event line & active media playback controls
  - Unread notification dots & spring-animated **expandable Home notification previews** with instant **Dismiss (`×`)** support
  - Raised (`48.dp`), themeable **floating circular Vega Star action button** at bottom-right (long-press button to customize Single tap, Double tap, Swipe up, Swipe down) and list-aligned right-edge **Alphabet Wave** scroller

- **App Drawer**
  - Distraction-free alphabetical list of installed apps starting cleanly from the top edge (auto-updates on install/uninstall, supports Work Profile, searchable Hide Apps manager)
  - Right-edge **curved wave A–Z fast scroller** with active section letters, thumb-tracking letter pill & per-letter haptic feedback
  - Raised bottom-right **floating circular search button** expanding into a **top-docked search bar** — press Enter on a single match to launch, evaluate math/unit conversions inline, or fall back to web search

- **Gestures & Anchored Pop-Up Menus**
  - Full-screen swipe gestures working anywhere across Home: **Swipe Left** slides open App Drawer horizontally, **Swipe Up** opens App Search, **Swipe Down** expands Notifications, **Double Tap** locks screen, **Long Press** empty space opens **Home Customize Menu** — with haptic feedback on all long presses
  - Anchored spring-animated **App Pop-Up Card** emerging right beside the pressed row with collapsible **App Shortcuts**, Add/Remove Favorites, Add to Folder, Rename, Hide app, App Info, and Uninstall

- **Settings Search, Icon Customization & Backup**
  - Categorized Settings hub with live **Search settings…** bar (`Features`, `Look`, `Home & Apps`, `Gestures`, `Permissions`, `Backup & About`)
  - Light / Dark / System theme, Pure Black AMOLED mode, Material You dynamic colors, custom accent presets & wallpaper scrim
  - **Icons, Packs & Shapes** (`Settings → Look`): live app + folder preview strip, ADW/Nova/Lawnchair **Icon Pack** support, **6 Icon Theme Styles** (`Original`, `Pastel Pill`, `Vivid Accent`, `Dark Slate`, `Frosted Glass`, `Glyph Only`), **8 Icon Shapes** (`Original`, `Circle`, `Squircle`, `Rounded`, `Teardrop`, `Pebble`, `Hexagon`, `Diamond`), and `20–44 dp` sizing
  - Full JSON backup & restore via Storage Access Framework
  - Built-in **In-App Updates** from GitHub Releases with structured bulleted changelogs (signed consistently with `ci/debug-signing.p12`)

## Optional Permissions

- **Notification Access**: Used locally on-device for unread dots, dismissible inline home previews, and now-playing music controls.
- **Accessibility Service**: Optional, used only for double-tap to lock the screen (`GLOBAL_ACTION_LOCK_SCREEN`).
- **Coarse Location**: Optional for automatic local weather (you can also pick any city manually).
- **Read Calendar**: Optional for displaying your next upcoming event under the clock.
- **Physical Activity (`ACTIVITY_RECOGNITION`)**: Optional for counting daily steps on-device under the clock.
- **Expand Status Bar / Delete Packages**: Used for swipe-down notification shade and uninstalling apps from the anchored pop-up menu.

## Build & Releases

Every push to `main` builds `:app:testDebugUnitTest` and `:app:assembleRelease` via [`.github/workflows/build.yml`](.github/workflows/build.yml) and publishes the APK to GitHub Releases.
