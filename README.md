# Vega Launcher

A fast, minimal, text-first Android home screen launcher built with Kotlin and Jetpack Compose.

## Features

- **Home Screen**
  - **30 Clock Styles** (Classic Clean, Lockscreen Bold, Aqua Split, Editorial Serif, Dot Matrix, Word Clock, Analog Dial, Dual Tiles, Swiss Rail, and more) with lower **Above apps** or **Top of screen** placement
  - **Unified Single-Row Status Strip**: customizable left-to-right ordering of **Weather**, **Battery** (`Icon + %` or `% Only`), and **Daily Steps**, with compact spacing and **coordinated Status Icon Themes** matching Weather, Battery, and Steps together
  - Configurable favorites & **Home Folders** (move Up/Down directly from Home long-press, balanced vertical spacing across top and bottom for 8–12 favorites, selectable glyphs or custom **Icon Pack drawables** for folders & individual apps, **List or Grid** layout, hide-names option, anchored folder popup, dynamic **App Shortcuts**)
  - Native **AppWidgets** via a modern grouped & searchable **in-app Widget Picker** — freely place **Above clock**, **Below clock**, or **Below apps**, horizontally stackable, with long-press **Move & Resize**, **Replace Clock With Widget**, and **Fill Screen** edge-to-edge toggles
  - Optional next calendar event line & active media playback controls
  - Unread notification dots & integrated **favorites-only Home notification previews** (`AppName · time`, expand `>` chevron + instant `×` dismiss icon, full message, and auto-dismissing inline **Reply**)
  - Raised (`52.dp`), themeable **floating circular Vega Star action button** (exact launcher icon on Home; **Search** icon during A–Z browse & App Drawer; long-press to customize gestures) and list-aligned right-edge **Alphabet Wave** scroller

- **App Drawer**
  - Distraction-free alphabetical list of installed apps starting cleanly from the top edge (auto-updates on install/uninstall, supports Work Profile, searchable Hide Apps manager)
  - Right-edge **curved wave A–Z fast scroller** that cleanly **isolates the active letter's apps** while scrubbing, with thumb-tracking letter pill & per-letter haptic feedback
  - Raised bottom-right **floating circular Search button** expanding into a **top-docked search bar** — press Enter on a single match to launch, evaluate math/unit conversions inline, or fall back to web search
  - **Swipe Right** anywhere in the drawer to slide horizontally back to Home

- **Gestures & Bottom / Anchored Menus**
  - Full-screen swipe gestures working anywhere across Home: **Swipe Left** slides open App Drawer horizontally (and **Swipe Right** in Drawer slides back), **Swipe Up** opens App Search, **Swipe Down** expands Notifications, **Double Tap** locks screen, **Long Press** any empty wallpaper area (top, center, or bottom) opens the **bottom half-screen Customize Home sheet** — with haptic feedback on all long presses
  - Anchored spring-animated **App Pop-Up Card** emerging right beside the pressed row with collapsible **App Shortcuts**, Move Up / Down, **Custom Icon Pack Picker per app**, Add/Remove Favorites, Add to Folder, Rename, Hide app, App Info, and Uninstall

- **Settings Search, Live Look Preview, Icon Customization & Backup**
  - Deduplicated, minimalist open-layout Settings hub with soft rounded-pill **Search settings…** bar (`Features`, `Look`, `Home & Apps`, `Gestures`, `Permissions`, `Backup & About`)
  - **Settings → Look** with a real-time **Live Home Theme Preview Card**, quick section filters (*All*, *Colors*, *Text & Clock*, *Icons*, *Button*), Light / Dark / System / Pure Black AMOLED themes, **Wallpaper Monet checkbox**, rich curated accents (**Monochrome**, **OxygenOS Red**, Crimson, Sunset, Cobalt Blue, Emerald, etc.), wallpaper scrim, and continuous **Clock & status size** + **Font size** sliders
  - **Icons, Packs & Shapes**: search & apply ADW/Nova/Lawnchair **Icon Packs** globally or per-app/per-folder, **Icon Theme Styles**, **Icon Shapes**, and `20–44 dp` sizing
  - Full JSON backup & restore via Storage Access Framework
  - Built-in **In-App Updates** sliding up in a modern bottom sheet from GitHub Releases with structured bulleted changelogs (signed consistently with `ci/debug-signing.p12`)

## Optional Permissions

- **Notification Access**: Used locally on-device for unread dots, dismissible inline home previews, and now-playing music controls.
- **Accessibility Service**: Optional, used only for double-tap to lock the screen (`GLOBAL_ACTION_LOCK_SCREEN`).
- **Coarse Location**: Optional for automatic local weather (you can also pick any city manually).
- **Read Calendar**: Optional for displaying your next upcoming event under the clock.
- **Physical Activity (`ACTIVITY_RECOGNITION`)**: Optional for counting daily steps on-device under the clock.
- **Expand Status Bar / Delete Packages**: Used for swipe-down notification shade and uninstalling apps from the anchored pop-up menu.

## Build & Releases

Every push to `main` builds `:app:testDebugUnitTest` and `:app:assembleRelease` via [`.github/workflows/build.yml`](.github/workflows/build.yml) and publishes the APK to GitHub Releases.
