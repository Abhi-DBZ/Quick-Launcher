# Changelog

## v0.8.0
- Fixed **In-App Updates** signature mismatch permanently by signing CI releases with a persistent fallback keystore (`ci/debug-signing.p12`, overridden if private `ANDROID_KEYSTORE_BASE64` secrets are set)
- Cleaner **App Drawer**: removed the bulky `"← All apps"` top bar so section letters (`A`, `B`, `C`…) and `28.dp` icons start cleanly from the top, with a discreet top-right `Icons/Text` toggle and the **bottom-right floating circular search button**
- Improved **Home & Browse A–Z rail** (`AlphabetWave`): displays only active letter sections so the rail starts cleanly aligned right beside your favorites list without stretching up next to the clock, and keeps the bottom-right floating action button visible in browse mode too
- Added **Stacked** clock style (`ClockStyle.STACKED`) with two-tone digits under **Settings → Features → Clock style**
- Upgraded **Theme-tinted app icons** to use Android 13+ native monochrome adaptive icon layers inside theme-colored rounded badges (with harmonious grayscale badge fallback on older icons)

## v0.7.0
- Aligned the Home screen **A–Z Alphabet Wave** rail to start cleanly right where your favorites list begins (instead of extending up beside the clock) and stop above the bottom-right action button
- Replaced the boxy bottom drawer search bar with a sleek **floating circular search button** at the bottom-right that expands into a pill search bar when tapped (with an inline close button to collapse back)
- Upgraded the Home screen bottom-right **floating circular button** with customizable gestures (**Single tap**, **Double tap**, **Swipe up**, and **Swipe down** — including launching any app or system action)
- Made the Home **floating button & app icons themeable**: choose button style (`Theme Accent`, `Soft Tonal`, `Adaptive Surface`, `Minimal Outline`, `Floating Icon`), button icon glyph (`Vega Star`, `Search`, `Apps Grid`, `Sparkle`, `Wind Bolt`, `Compass`, `Plus`, or `Match Action`), plus optional theme-tinted monochrome app icons under **Settings → Look**

## v0.6.0
- Added **In-App Updates** under **Settings → Backup & About → Check for updates** with release notes preview, download progress bar, and one-tap APK install
- Cleaned up older release notes and commit history

## v0.5.0
- Added a 4-page interactive **Onboarding Guide** on first install (Welcome, Favorite Apps Picker, Gesture Guide, and Quick Permissions Setup — also replayable from Settings)
- Fixed **Back gesture** navigation from App Drawer, Home Alphabet Browse, Pop-up Cards, and Settings sub-screens using Compose `BackHandler`
- Enhanced **Alphabet Wave** scroller with wider touch target, stronger bell-curve magnification, tap smooth-scroll vs drag instant-scroll, and active section row highlights
- Added **Hide status bar** toggle under Settings → Look

## v0.4.1
- Cached CI debug keystore fallback so consecutive unsigned builds keep a consistent certificate when repository signing secrets are not set
- Cleaned up internal naming and release documentation

## v0.4.0
- Updated app icon to **Vega Star** (4-point velocity star + horizontal slipstream streaks on deep midnight indigo)
- Unified **right-edge Alphabet Wave** directly on the Home screen with spring-physics Gaussian bell-curve distortion and live in-place A–Z browsing
- Redesigned app action menu into a spring-animated **floating pop-up card** (shows active notifications, dynamic app shortcuts, and quick actions) — triggered by swiping right on a favorite app or long-pressing any app
- Added **Widget Stack** pager with page dots to swipe horizontally across multiple home widgets
- Added floating Search button on Home screen and section letter headers in the alphabetical list

## v0.3.0
- Restored full `NotificationListenerService` and `AccessibilityService` support for unread notification badges, inline home notification previews, now-playing music controls, and double-tap screen lock
- Added curved **wave A–Z scroller** with thumb-tracking floating letter pill and haptic ticks in the App Drawer
- Added tactile press-scale animations, interactive home drag physics, smooth category transitions, and weather condition icons
- Redesigned **Settings** into a compact categorized menu (`Features`, `Look`, `Home & Apps`, `Gestures`, `Permissions`, `Backup & About`)
- Added independent **Icons vs Text-only** toggles for Home screen and App Drawer (in Look settings and directly in the App Drawer header)
- Added inline **calculator & unit converter** right in the drawer search bar

## v0.2.0
- Fix Google Play Protect sideload block by removing restricted `BIND_ACCESSIBILITY_SERVICE` and `BIND_NOTIFICATION_LISTENER_SERVICE` declarations from the direct-install APK
- Replace double-tap Accessibility lock prompt with a permission-free pure black Sleep screen overlay (double-tap to wake)
- Redesigned Vega Launcher adaptive & monochrome app icon with aerodynamic wind/velocity streaks (representing *Vega* = speed/wind in Sanskrit)

## v0.1.0
- Initial release of **Vega Launcher**
- Text-based Home screen with Clock/Date, Open-Meteo weather line, configurable favorites, optional Calendar/Music lines, Android widgets, and notification dots/previews
- App Drawer with alphabetical list, A–Z haptic scroller, bottom search bar, Enter-to-launch, and web search fallback
- Remappable home gestures (swipe up/down/left/right, double tap, long press)
- Long-press app menu (shortcuts, favorites, hide, rename, app info, uninstall)
- Appearance customization (Material You, custom accent presets, pure black mode, wallpaper scrim, fonts, text size, alignment, icon packs) and JSON backup/restore
