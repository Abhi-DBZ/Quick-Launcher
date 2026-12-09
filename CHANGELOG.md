# Changelog

## v0.29.2
### 🐛 Bug Fixes
- **Glass Drop-down Menus**: Option menus (such as the app animation choices in Settings, or the pickers in the clock sheet) were see-through in the Glass style, so their text ran over the page behind. They now open on a solid dark panel with the thin glass edge

### 🎨 Improvements
- **Glass Music Player**: The music player pill on Home now takes the Glass look too: dark frosted panel, soft light along the top, thin white edge and white controls
- **Compact Notification App Picker**: "Preview notifications" now has a slim search pill, each app's icon, the checkbox on the right and much shorter rows, so far more apps fit at once. It also shows how many apps are selected

## v0.29.1
### 🐛 Bug Fixes
- **Glass Settings Search Bar**: The search bar at the top of Settings was a bright grey pill in the Glass style. It is now a frosted pill like the app drawer's
- **Glass Pop-up Notification**: The notification inside the app long-press pop-up no longer turns bright grey in the Glass style
- **App Icons in Glass**: Themed app icons in the Glass pop-up and Glass Settings keep the same colours as on Home

### 🎨 Improvements
- **Settings Line Icons**: In the Glass style, the Settings menu uses thin line icons in see-through circles
- **Open Button on Home Notifications**: The expand arrow on a Home notification is now an Open button that goes straight to the message. Tapping the message itself still expands and collapses it

## v0.29.0
### ✨ New Features
- **Glass Settings**: With Sheet background set to Glass, Settings shows your wallpaper behind it, blurred and darkened (Android 12 and later; a darker plain tint where the phone has window blur turned off). Its cards become frosted panels with a thin light edge, section names turn soft white instead of the accent colour, and switches, option pills and sliders use the same soft white. Pop-ups opened from Settings stay solid
- **Glass App Pop-up**: The pop-up you get by long-pressing an app now follows the Glass style too: a frosted card with thin line icons, Home softly blurred behind it, and the notification inside as a see-through box

## v0.28.2
### 🐛 Bug Fixes
- **Open Did Nothing on Notifications**: Tapping Open (or the card) on a Home notification, such as a WhatsApp message, now opens the chat. Android 14 and later silently blocked it, because Vega didn't say it was allowed to open the other app's screen. The alarm card in the alarm sheet had the same problem and is fixed too

### 🎨 Improvements
- **Glass Reply Buttons**: With Sheet background set to Glass, the buttons on a Home notification take the Glass look: the "Reply directly" pill and the reply box are see-through with a thin white edge, Send is a white circle once you type, Open is solid white and Cancel and Dismiss are see-through. The card itself keeps its usual background

## v0.28.1
### 🐛 Bug Fixes
- **Sheets Close the Way They Open**: The steps, battery, weather, calendar and alarm sheets and the clock sheet now slide back down when you press Back, instead of vanishing oddly. The long-press Home menu and the floating button sheet play their closing animation on Back too, instead of disappearing at once. "All settings" in the clock sheet also slides the sheet down before opening Settings

## v0.28.0
### ✨ New Features
- **Glass Sheets**: New "Sheet background" option, Solid or Glass, in Settings › Look and in the clock long-press sheet. With Glass, the steps, battery, weather, calendar and alarm sheets, the clock sheet, the long-press Home menu, the floating button sheet and the app drawer search bar become a dark frosted panel with a thin light edge, all in one soft white instead of the accent colour, while Home blurs softly behind them (Android 12 and later). Solid stays the default. Confirm and picker pop-ups stay solid

### 🎨 Improvements
- **New Glass Floating Button**: The floating button's Glass style (and the drawer search button in that style) is now frosted with a light edge and a white icon
- **Line Icons**: The clock sheet's tiles, the long-press Home menu and the sheet headers use thin outlined icons
- **Steps Ring**: The ring in the steps sheet shows only the percentage; the step count sits beside it in large text, so even a six-digit number never runs into the ring

## v0.27.4
### 🐛 Bug Fixes
- **Step Count Jumped Again**: Some phones briefly report a wrong step counter value (for example a small number after a restart, before their saved total comes back). Vega then counted the phone's whole lifetime total as today's steps. Now any change bigger than anyone could walk since the last reading is ignored, whichever way it goes. Today's inflated count is repaired automatically: the impossible hour (and the hours beside it, which held slices of the same jump) are dropped
- **Smoother Settings**: Settings no longer asks the system for permission and access status on every redraw (only when it opens and when you come back to it), the grey "Monochrome menus" colours are built once instead of on every redraw, and widget names are looked up once

### 🔧 Improvements
- **Performance Check per Page**: The slow-frame log now lists each Settings page on its own (such as "Settings › Look"), so a slow page shows up by name

## v0.27.3
### 🎨 Improvements
- **Clock & Status Has Everything**: Long-pressing the clock now also offers Next event, Rain alert and Holidays (the lines under the clock), plus the step goal ring and colour weather icons, so all clock and status options are in one place
- **Compact Steps Sheet**: A smaller ring, with distance, calories and steps to goal side by side in one row next to it
- **Tidier Battery Sheet**: The time left reads "23 h 23 min left · at your current use", one short line each, clear of the big percentage

### 🐛 Bug Fixes
- **Weather Sheet Top**: The weather colour now starts at the very top of the sheet, behind the handle, instead of leaving a dark band above it
- **Smooth Pull at the Top of Settings**: Pulling down at the top of Settings now bounces as smoothly as the bottom does, without the judder

## v0.27.2
### ⚡ Performance
- **Lighter Home Screen**: The minute tick, step count, battery level and next alarm now only redraw the clock and status line, not the whole Home screen with its app list and widgets. Less work every minute and on every step update, for smoother swipes and a little less battery
- **Icons Appear at Once**: Icons from an icon pack or a custom icon are kept as small files, so after Android closes Vega in the background Home and the drawer show them straight away instead of drawing them all again. Changing the icon pack clears them
- **Fewer Big Weather Downloads**: With the rain alert on, the background refresh downloads the full hourly forecast only when rain may be near or the saved forecast is getting old; otherwise the small current-weather request is enough. Opening Home still refreshes it

### ✨ New Features
- **Performance Check**: Settings › About › Performance check counts slow (stuttering) frames on each screen while you use Vega, with the worst frame time. Off by default; tap the result to reset it

## v0.27.1
### 🐛 Bug Fixes
- **Step Count Still Too High After a Restart**: v0.26.1's repair missed one case: when a new day's first step reading came after a phone restart, Vega could still count the phone's whole running total (tens of thousands) as today's steps. That case is now repaired automatically when you open Home
- **Reset Today's Count**: The steps sheet has a new "Reset today's count" button at the bottom, to start today again from 0 if the number is ever clearly wrong. Earlier days are not touched

## v0.27.0
### ✨ New Features
- **Rain Alert**: When the hourly forecast has rain coming in the next three hours, a line under the clock says so, such as "Rain in about 40 min · 70%". Tap it for the weather sheet. Switch it off in Settings > Home screen > Weather
- **Holiday Heads-Up**: "Tomorrow: Christmas Day" under the clock the day before a holiday, and "Today: …" on the day, from your phone's holiday calendars
- **Step Goal Ring**: A thin ring around the steps icon on Home fills towards your daily goal and turns solid when you reach it. Don't want it? Switch off "Goal ring on the steps icon"
- **Today by Hour**: The steps sheet has a small chart of today's steps hour by hour. Tap a bar for its count
- **Battery Care**: While charging, Vega can remind you to unplug at 80% or 90% and warn you when the phone runs hot (over 42 °C). Both are in Settings > Home screen > Status line
- **Lock Hidden Apps**: Turn on "Lock hidden apps" and the hidden-apps list asks for your fingerprint, face or PIN first
- **Automatic Updates Check**: Vega looks for a new version once a day and puts a small dot on Settings when one is ready
- **Weekly Backup**: Choose a folder in Settings > About > Weekly backup and Vega saves a copy of your settings there every week, keeping the newest five
- **Smarter Search**: The app drawer search now finds Vega's own options (try "pure black" or "gestures"), converts units ("5 km in miles", "100 f in c", "2 cups to ml"), and always offers "Search web" as the last result

### 🎨 UI & UX Improvements
- **Reply Right on Home**: Tapping "Reply directly…" turns it into a text box in the notification itself. Home slides up with the keyboard so the message and its buttons stay in view, and slides back down when you send. No more pop-up jumping twice

## v0.26.1
### 🐛 Bug Fixes
- **Step Count Jump After a Restart**: On phones whose step counter keeps counting through a restart (such as OnePlus), restarting the phone added the counter's whole running total (tens of thousands) to today's steps. Vega now only treats it as a fresh count when the number actually starts again from 0, and today's wrong total is repaired automatically when you open Home

## v0.26.0
### ✨ New Features
- **Monochrome Menus**: A new switch in Look > Theme turns Vega grey: Settings, every pop-up, the app list, the drawer and its letters. Only the clock (with the alarm and calendar line), the status icons and the floating button keep your accent color, and so do clock and icon previews inside menus
- **See All Clock Styles and Icon Themes**: Long-press the clock and tap the grid button next to Clock style or Icon theme to open the full list with previews, the same one as in Settings

### 🎨 UI & UX Improvements
- **Your Exact Accent Color Again**: Dark theme shows the accent color you picked, no longer a lighter shade of it
- **Same-Size Detail Sheets**: Every status detail sheet now opens at the same height; longer ones (weather, steps) scroll inside
- **One Battery Button**: The battery sheet has a single Battery settings button that opens your phone's battery page
- **No More Dots on Status Icons**: The Carbon theme lost its dot, and Dot Accent is now **Accent Duo**, a two-tone icon in your accent color

### 🐛 Bug Fixes
- **Reply From Home**: Tapping Reply on a notification now opens a reply box above the keyboard that shows the message you are answering, with Send and Dismiss always visible
- **Less Battery for Steps**: The step chip now hands Vega the count about once a minute instead of on every step, and Home updates the number every 30 seconds

## v0.25.1
### 🔒 Security
- **Signed With Vega's Own Private Key**: Updates used to be signed with a key anyone could see in the project's code, so someone could have made a fake "update". From this version Vega is signed with a private key, with a certificate that hands over from the old key, so this update installs over your current Vega as usual and keeps all your settings. Later updates signed with the old key alone are refused

## v0.25.0
### ✨ New Features
- **Status Details**: Tap a status item on Home and a detail sheet slides up:
  - **Steps**: a ring towards your daily goal, distance and calories, and a chart by **Days**, **Weeks** or **Months**. Every bar shows its count, and tapping one shows its total and daily average. Also your streak, best day and this week's total, and **set your daily goal** with − / +
  - **Battery**: level, "Full in…" while charging, an on-battery estimate, a 24-hour chart, temperature, health, charge cycles (Android 14+), voltage and capacity, with shortcuts to Battery saver and Battery usage
  - **Weather**: now, feels like, high and low, the next 12 hours, a 7-day forecast with temperature bars and rain chance, plus humidity, wind, UV, sunrise, sunset and rain
  - **Calendar** (tap the event line or the date): a month view with event dots and holidays, the day's agenda and what's next, upcoming holidays from your holiday calendar, and New event
  - **Alarm**: the next alarm with a countdown and a bedtime tip, quick timers (5–30 min), quick alarms (+30 min, +1 h, +2 h) and links to your Clock app

### 🎨 UI & UX Improvements
- **Lighter Accent in Customize Home**: The long-press Home menu and the widget sheets use the same light accent icons as Settings

## v0.24.1
### 🎨 UI & UX Improvements
- **Safer App Pop-up**: **Edit** (icon and name) now sits next to the heart at the top right, and **Uninstall** is back in the action row as the last button, so it is harder to tap by accident
- **Lighter Accent in Dark Theme**: With your own accent colour (Material You off), dark theme now uses a lighter shade of it for icons, text and buttons, so Settings icons no longer look dark red on dark red

### 🐛 Bug Fixes
- **Updater Rebuilt**: Updating now goes step by step: **Download** fills the bar to 100% and says "Download complete", then **Install** opens Android's prompt. The prompt no longer appears while the bar is still moving. You can cancel a download, close the sheet while it downloads, and if you close Android's prompt the Install button comes back. A finished download is kept, so trying again doesn't download it twice
- **No Lost Steps on Restart**: Vega now saves the step count when the screen turns off and when the phone shuts down or restarts, so the last few minutes of steps before a restart are kept too. It also starts keeping each day's total, ready for the coming steps history

## v0.24.0
### ✨ New Features
- **New Clock & Status Sheet**: Long-press the clock for a live preview of your clock and status line at Home size, on a card tinted like your wallpaper. Step through clock styles and icon themes with ‹ › (or tap the name for the full list), pick 12h/24h, turn Weather, Battery, Steps and Alarm on with four buttons, and set sizes with sliders
- **50 Clock Styles**: 20 new ones: Neo Grotesk, Gradient Fill, Outline, Flip Tiles, Stacked Pills, Minute Ring, Day Arc, Glass Card, Big Date, Timeline, Sport Italic, Tall Condensed, Wide Light, Hour Dots, Bold Analog, Words Bold, Brackets, Underline, Poster and Neon Glow
- **40 Status Icon Themes**: 20 new tile themes for weather, battery and steps: Glass Tile, Gradient Orb, Outline Ring, Duotone Tile, Candy, Midnight, Sharp Line, Bubble Pop, Soft Raised, Accent Solid, Ember, Mint Fresh, Lavender, Ocean Glass, Carbon, Paper, Outline Square, Dot Accent, Square Tile and Aurora Ring
- **Choose Your QR Scanner**: The Scan action now opens the scanner your phone's Quick Settings tile uses, or any built-in scanner Vega finds. If you prefer another, pick it in Gestures & animations > QR scanner (with a Test button)

### 🎨 UI & UX Improvements
- **Cleaner App Pop-up**: The heart (favourite) and a bin (uninstall) sit at the top right next to the app name, and all other actions fit in one row: Up, Down, Folder, Edit, Hide, Info. **Edit** changes the name and the icon in one dialog
- **Dropdowns Instead of Sideways Scrolling**: Option rows that don't fit on one line (icon shape, button icon, animations, icon packs, widget position…) are now dropdowns; short ones keep their chips. Rows of actions in the folder and widget sheets wrap to a second line instead of scrolling

### 🐛 Bug Fixes
- **Smoother Again**: v0.23 saved the step count to storage on every step, which could make opening apps stutter; it now saves only when needed. Vega also ships a startup profile so it runs smoothly straight after an update

## v0.23.0
### ✨ New Features
- **Pinch Gestures**: **Pinch in** and **Pinch out** on empty Home space are new gestures in Gestures & animations. Pinch in opens the quick customize menu by default; pick any action for either
- **Your Phone's Own Scanner**: The Scan barcode / QR action now opens the phone's built-in scanner (the one behind the Quick Settings Scan tile on OnePlus, OPPO, realme, Xiaomi, Huawei and others) instead of asking for a Google download. Phones without one still use Google's scanner, then Google Lens or the camera

### 🎨 UI & UX Improvements
- **Smoother at 120 Hz**: Vega asks the screen for its fastest refresh rate, so scrolling and animations are as smooth as your phone allows
- **Bouncy Settings**: Settings bounces softly when you scroll past the top or bottom, instead of stretching
- **One App Drawer Look**: The app drawer (swipe left) now has the same wallpaper tint and red letter headers as the A–Z list on Home, instead of a near-black background
- **More Room in Look**: The preview card at the top of Look is gone, so the settings get the whole screen

### 🐛 Bug Fixes
- **Steps Survive a Restart**: Restarting the phone no longer resets today's step count to zero; steps from before the restart are kept

## v0.22.2
### 🐛 Bug Fixes
- **Faster, Clearer Updates**: The updater now connects to GitHub's download server over IPv4 first, so it no longer sits on "Connecting…" for minutes on some mobile networks. While it works it shows the seconds spent connecting, then the percentage and megabytes downloaded
- **No Download Button Behind the Install Prompt**: Once the update is downloaded the sheet says **Ready to install** with an **Install** button (in case you closed Android's prompt) instead of showing the changelog and Download button again; a downloaded update is reused, not downloaded twice

## v0.22.1
### 🎨 UI & UX Improvements
- **Tidier Settings**: **Gestures & animations** now has three clear sections: Home screen gestures, Floating button gestures (short names: Single tap, Swipe up…) and App animations (moved here from Home screen)
- **Smaller Look Preview**: The live preview in Look is now a short card with two pages, **Clock** (clock, date, status line) and **Apps** (app and folder rows with the floating button), so the settings below get much more room. The chips pick the page (Colors and Text & sizes show Clock; Icons and Button show Apps), changing a setting jumps to the page it affects, and you can swipe or tap the dots
- **About**: "Backup & About" is now **About**: app updates, What's new and the welcome guide first, then backup & restore, and a GitHub button at the bottom that opens the project page

### 🐛 Bug Fixes
- **Round Icons in the Floating Button Sheet**: The style buttons and icon circles on the Look tab are a little smaller, so the second row of icons is no longer squeezed into ovals

## v0.22.0
### 🎨 UI & UX Improvements
- **New Floating Button Sheet**: Long-press the floating button for a compact card: your button in the middle (it changes as you pick), **Look** and **Actions** tabs (styles drawn as real buttons, all icons in two rows, your six gestures in a short list), and **Gestures** and **Settings** buttons at the bottom; Settings opens Vega's settings

### 🐛 Bug Fixes
- **Smooth Update Download**: The in-app updater no longer freezes while downloading; the progress bar now moves smoothly, shows "Connecting…" before the download starts, and "Opening Android's installer…" while the update is handed over (that step used to lock the screen)
- **No Leftover Press Card**: When you come back to Home, the app you opened no longer looks pressed; the press card shows while you tap and is gone on return (with "Back to app", the row now gives a small settle instead of a highlight)
- **A–Z Bar in the App Drawer**: The A–Z bar in the App Drawer now sits at the same height as on Home instead of starting at the very top

## v0.21.0
### ✨ New Features
- **App Animations**: Choose how apps open and how Home comes back, in Home screen › App animations. Both start on **System default**, so nothing changes until you pick
  - **Opening an app**: Grow from app, Reveal from app (both start at the row you tapped), Zoom in, Slide up, Slide from side, Fade
  - **Coming back to Home**: Back to app (Home zooms in from the row you opened and that row lights up for a moment), Zoom in, Zoom out, Slide up, Fade, Spring
  - Your phone still moves the closing app window its own way; the second choice sets how Vega's Home comes back underneath it

## v0.20.0
### 🎨 UI & UX Improvements
- **One Size for Status Icons**: Weather, battery and steps now share a single **Status icons** size (in Look › Sizes and the long-press clock sheet), so the status line stays even; the clock keeps its own size
- **Live Preview Stays in View**: In Look, the live preview and section chips stay pinned at the top while the settings below scroll
- **Compact Long-press Menu**: An app's long-press actions now sit in a tidy grid (five per row) instead of a row you had to scroll sideways

### 🐛 Bug Fixes
- **Preview Sizes**: Changing the clock size no longer makes the weather, battery and steps icons grow in the live preview; they follow the status icon size

### 🔧 Changes
- **Half-width Favorite Rows**: App and folder rows now answer taps and long presses across the left half of the favorites column (wider when a name is long); long-press the blank right half to open the launcher sheet

## v0.19.0
### 🎨 UI & UX Improvements
- **Compact Theme Colors**: The theme color list is now one swipeable row (custom picker first, then Monochrome, Silver Mono and every preset), with **All colors** to open the full grid; the current color's name or hex code shows under the title
- **Clearer Notification Buttons**: The × (dismiss) and › (expand) buttons on Home notification previews now sit on soft round backgrounds, and a small dot after the app name marks a notification you haven't expanded yet

### 🔧 Changes
- **Long-press Only on Favorites**: Removed the swipe-right (pop-up) and swipe-left (inline shortcuts) gestures on Home app rows; long-press an app for its pop-up and shortcuts. Home's own swipe left/right gestures now work everywhere again, including on app rows

## v0.18.0
### ✨ New Features
- **Swipe Left for Shortcuts**: Swipe a Home favorite to the left to open its app shortcuts right under it (for example your top WhatsApp chats); swipe again or tap × to hide them
- **Next Alarm on Home**: Your next alarm now shows under the clock, beside the next calendar event; tap it to open your alarms (switch in Home screen › Calendar & Music, or long-press the clock)
- **Smarter Search**: Drawer search now forgives typos ("whtsap" finds WhatsApp, "camrea" finds Camera), offers system settings pages ("wifi", "battery", "display"…) and can find your contacts (turn on **Search contacts** in Apps & folders › App Drawer)
- **New App Marker**: Apps installed in the last 2 days get a small dot in the App Drawer so you can find what you just installed
- **What's New Card**: After each update Vega shows what changed, once; reopen it any time from Backup & About › What's new
- **More Theme Colors + Custom Picker**: 12 new theme colors, a second monochrome option ("Silver Mono") and a **custom color** swatch that opens a hue / saturation / brightness picker with hex input

## v0.17.0
### ✨ New Features
- **Long-press Clock & Status to Customize**: Long-press the clock, date, weather, battery or steps on Home to open a quick sheet with clock style, time format, which status items show, status icon theme and their sizes

### 🎨 UI & UX Improvements
- **70% Favorite Rows**: App and folder rows answer taps and long presses across 70% of the favorites column (following your Home alignment); long-press the remaining strip to open the Home settings sheet
- **A–Z Bar Closer to the Edge**: Moved the A–Z bar a little further right, and its touch area now runs all the way to the screen edge

## v0.16.0
### ✨ New Features
- **Arrow Button Icon**: New Windows Phone style **Arrow** icon for the Home floating button
- **Button Swipe Left & Right**: The floating button now also takes left and right swipes, each with its own action
- **Barcode / QR Scanner Action**: Set any gesture or button action to **Scan barcode / QR code**; links open straight away, other codes show with Copy and Search web (uses Google's scanner, no camera permission needed)
- **App Shortcut Action**: Set any gesture or button action to one specific **App shortcut** (for example a chat, a camera mode or a payment screen): pick the app, then its shortcut

## v0.15.0
### ✨ New Features
- **Album Art in the Music Bar**: The song's cover now shows in the Home player, with an **Album art** switch to hide it
- **Compact Size Editor**: All size settings (Home apps, Drawer apps, Clock, Weather, Battery, Steps) now share one slider: tap a chip to pick what to resize, with a quick Reset

### 🎨 UI & UX Improvements
- **Reorganized Settings**: Menu grouped into *Personalize* (Home screen, Look, Apps & folders), *Behavior* (Notifications, Gestures) and *System* (Permissions, Backup & About); every section sits on a soft rounded card
- **Home screen** settings now hold everything about the Home layout: Clock (format, placement, style), Status line (icon theme, battery, steps, order), Weather, Calendar & Music and Widgets
- **Look** is split into Colors & Theme, Wallpaper & Display (wallpaper, tint, status bar, auto-rotate), Text & Sizes, Icons and Floating Button
- **Notifications** have their own page
- **Half-width Favorite Rows**: App and folder rows on Home respond across half the screen width, so long-pressing the empty right side of the favorites area opens the Home settings sheet again

## v0.14.0
### ✨ New Features
- **Interactive Music Player**: Tap the Home player to open the playing app, close it with the new **×** button (it comes back when a new track plays), and track changes now update live
- **Minimal Player Option**: New **Music player background** switch removes the pill so the player sits on the wallpaper as a clean line
- **Separate Size Sliders**: Independent sliders for **Clock**, **Weather**, **Battery** and **Steps**, plus separate **Home app name size** and new **App drawer name size** (both now go from 5% to 200%)
- **10 New Status Icon Themes** (20 in total): *Neon Night*, *Pastel Dream*, *Sunset Dial*, *Bold Outline*, *Dot Matrix*, *Sun Rays*, *Ring Badge*, *Frosted Glass*, *Ocean Calm*, *Mono Solid*
- **Auto-rotate Setting**: Off by default, which locks the launcher to portrait so the system rotate button no longer appears; turn it on to let the launcher rotate
- **Exact Accent Color (no tint)**: With Monet off, use the picked theme color exactly as chosen on neutral backgrounds instead of softened Material tones

### 🎨 UI & UX Improvements
- **Fixed-length A–Z Bar**: The A–Z bar is now the same length on Home and in the App Drawer, whatever the number of favorites, and sits about 5% in from the screen edge
- **Selected App Highlight**: The app whose pop-up is open (and any row being pressed) gets a soft theme-colored highlight
- **Bigger Long-press Area**: Home app and folder rows now respond across the full row width and label height, so a slightly-off long press opens that app's options instead of Home settings

### 🐛 Bug Fixes
- **Readable Player Text**: Fixed the music title and artist showing in a dark, barely visible color

## v0.13.0
### ✨ New Features
- **Widget Move, Resize, Replace Clock & Fill Screen**: Long-pressing any Home widget now opens a sleek bottom sheet with **Move and Resize** (freely place *Above clock*, *Below clock*, or *Below apps* + height slider), **Replace Clock With Widget**, and **Fill Screen** edge-to-edge width toggle
- **Custom Icon Pack Override Per App**: Tap **Icon** in any app's pop-up card to search and apply any icon from any installed Icon Pack to that individual app
- **OxygenOS Red, Monochrome & Curated Theme Palette + Monet Toggle**: Added an explicit **Use wallpaper Monet colors** checkbox and an expanded color palette featuring high-contrast **Monochrome**, **OxygenOS Red**, Crimson, Sunset, Sage, Cobalt Blue, Emerald, Violet, and more

### 🎨 UI & UX Improvements
- **Focused A–Z Wave Section Isolation**: Scrubbing the curved A–Z Alphabet Wave in App Drawer or Home browse now isolates and spotlights only the active letter's apps on screen until you release
- **Bottom-Anchored Home Customize & In-App Update Sheets**: Replaced centered pop-up dialogs with smooth bottom-sliding sheets (half-screen Home Customize sheet on empty long-press, and a bottom In-App Update sheet with full changelog & Download button)
- **Cohesive Unified Status Icon Themes**: Redesigned all Weather, Battery, and Steps icon pairs so every theme shares a matching stroke, badge, dial, or monochrome aesthetic (and Monochrome now renders all three strictly in monochrome ink)
- **Deduplicated Settings & Cleaner Labels**: Reorganized **Features** (data, clock format/placement, notifications, widgets) vs **Look** (colors, styles, size sliders, icons) with zero duplicate options and no item counts in headings

### 🐛 Bug Fixes
- **Balanced Home Spacing for 8–12 Favorites**: Removed the oversized fixed bottom gap so expanding the favorites list shares vertical space evenly between top and bottom instead of crowding the clock upward

## v0.12.0
### ✨ New Features
- **Custom Folder Icons from Installed Icon Packs**: Pick any icon directly from your active Icon Pack inside the Folder Editor, rendered seamlessly across Home, Folder Popups, and Settings with your active icon shape & theme
- **10 Paired Status Icon Themes**: Grouped Weather, Battery, and Steps icons into 10 coordinated themes (*Soft iOS*, *Aurora Glow*, *Vivid Flat*, *Minimal Line*, *Duotone Pill*, *Solid Bold*, *Orbit Gauge*, *Sky Badge*, *Geo Crisp*, *Monochrome Ink*) — select one theme to style all three together
- **Continuous Clock & Font Size Sliders**: Replaced fixed size chips with smooth continuous sliders for **Clock & status size (`70%–180%`)** (scaling digits, date, and status icons proportionally together) and **Font size (`75%–155%`)**
- **Live Home Theme Preview & Organized Look Sections**: Added a real-time Home Preview card and quick category filter pills (*All*, *Colors*, *Text & Clock*, *Icons*, *Button*) inside **Settings → Look**
- **Move Favorites Up/Down & Long-Press Widget Resize**: Reorder any favorite app or folder up/down directly from its Home pop-up card, and long-press any Home widget to resize height dynamically with a live slider, reorder, add, or remove

### 🎨 UI & UX Improvements
- **Modern Searchable In-App Widget Picker**: Replaced restricted OEM system widget pickers with an in-app grouped & searchable widget picker supporting direct `AppWidgetHost` binding and configuration
- **Quick Notification Dismiss (`×`) Next to Expand**: Added a compact inline `×` dismiss button right beside the `>` expand chevron on Home favorite notification rows
- **Minimalist Settings & Rounded Pill Search Bar**: Replaced heavy boxed card containers across Settings with an open, flat minimalist layout and a soft borderless rounded-pill search bar

### 🐛 Bug Fixes
- **Fixed Widgets Not Adding on Home**: Resolved binding failures from external OEM `ACTION_APPWIDGET_PICK` restrictions using native `bindAppWidgetIdIfAllowed` + permission/configure intent fallbacks
- **Fixed Replied Notifications Staying on Home**: Sending an inline reply now immediately dismisses the notification and suppresses immediate Android reply-echo reposts

## v0.11.0
### ✨ New Features
- **30 Status Icon Presets (10 Weather + 10 Battery + 10 Steps)**: Choose your favorite icon style for Weather, Battery, and Steps in **Settings → Features** with a live visual picker gallery
- **Custom Status Bar Order & Battery Display Mode**: Reorder Weather, Battery, and Steps left-to-right in any sequence, and switch Battery between **Icon + %** or **% Only**
- **Direct Inline Notification Reply & Expand on Home**: Messaging notifications pinned on favorite apps now feature an expand **`>`** arrow to read the full text, **Open**, **Dismiss**, and a **Reply directly…** bar using native `RemoteInput` right from Home

### 🎨 UI & UX Improvements
- **Integrated Messaging-Style Home Notifications**: Notifications on favorite apps now appear seamlessly inside the app row (`AppName · 2m` + `>` + sender + message) instead of a detached bottom pill
- **Favorites-Only Home Notifications**: Home screen inline notifications are now shown strictly for your favorite apps (no unwanted non-favorite cards at the bottom)
- **Tighter Single-Row Status Spacing**: Reduced spacing between Weather, Battery, and Steps for a cohesive, compact iOS/ColorOS-inspired bar
- **Exact Vega Launcher App Icon & Mode-Aware Action Button**: Home screen's floating button renders the exact Vega Launcher slipstream + 4-point velocity star glyph, while App Drawer and A–Z Browse consistently display the **Search** magnifying glass (`52.dp` height alignment)
- **Swipe Right to Return Home from App Drawer**: Swiping right anywhere inside the App Drawer smoothly slides horizontally back to Home

### 🐛 Bug Fixes
- **Fixed Long-Press Customize Menu at Center & Bottom**: Narrowed interactive hitboxes on Home favorite rows and folders to their content width so long-pressing empty wallpaper at top, center, or bottom reliably opens the Home Customize Menu
- **Fixed Black Notification Text Contrast**: Fixed Compose Material 3 translucent `Surface` content color fallback that caused notification headlines to render in unreadable dark text on dark wallpapers

## v0.10.0
### ✨ New Features
- **30 Clock Styles with Live Preview Gallery**: Choose from 30 distinct clock styles in **Settings → Features → Clock style** (including *Lockscreen Bold*, *Aqua Split*, *Editorial Serif*, *Dot Matrix*, *Word Clock*, *Analog Dial*, *Dual Tiles*, *Swiss Rail*, and more)
- **6 Icon Theme Styles & 8 Icon Shapes**: Pick *Original*, *Pastel Pill*, *Vivid Accent*, *Dark Slate*, *Frosted Glass*, or *Glyph Only* plus *Circle*, *Squircle*, *Rounded*, *Teardrop*, *Pebble*, *Hexagon*, or *Diamond* in **Settings → Look**
- **16 Custom Folder Icons & Folder Layouts**: Choose a dedicated fixed icon for any Home folder (*Folder*, *Star*, *Work*, *Social*, *Music*, *Games*, *Privacy*, *Finance*, etc.), toggle **List vs Grid (2×–5× columns)**, and optionally **hide app names** inside folders
- **Full Searchable Hide Apps Manager**: Hide or restore any app from the App Drawer & Home directly inside **Settings → Home & Apps → Hide apps from app drawer** (as well as from any app's pop-up card)

### 🎨 UI & UX Improvements
- **Unified One-Row Status Bar**: Weather temperature (number + layered ColorOS/iOS-style weather icon only, no city or condition clutter), sleek capsule Battery %, and modern dual-shoeprint Steps sit cleanly on one compact row beneath the date
- **Home Floating Vega Star Button**: Home uses the **Vega Launcher Star** icon by default while the App Drawer keeps the **Search** magnifying glass; both buttons are raised higher (`48.dp`) for comfortable thumb reach
- **Compact Bottom-Anchored Folder Experience**: Bottom folders now open anchored cleanly right near the folder instead of the middle of the screen, and the Folder Editor is a compact one-handed sheet
- **Structured In-App Changelog**: Release notes in the update dialog now render clear bulleted sections separating features, UI improvements, and bug fixes

### 🐛 Bug Fixes
- **Fixed Full-Screen Home Swipes**: Swiping left, up, or down now works across the entire screen—including directly over center favorite apps and folders—and opening the App Drawer with Swipe Left slides smoothly from the right edge
- **Fixed Icon & Folder Theme Consistency**: Improved monochrome silhouette extraction so icons with white/solid dials (including Clock) and Home folders adopt your active icon theme & shape cleanly
- **Added Long-Press Haptics**: Added crisp tactile haptic feedback on all Home, Folder, Drawer, Empty-Space, and Floating Button long-presses

## v0.9.0
- **Lower Clock & Info Strip + Top Widget Space**: clock & status block now sits cleanly above your favorites (switchable between **Above favorites** and **Top of screen**), leaving the upper canvas open for **Home Widgets** (`Top of screen` placement + quick `+` widget slot)
- **Battery % & Daily Steps + Weather Icons**: compact Battery % / charging indicator and optional **Daily Steps** counter (`ACTIVITY_RECOGNITION`) below the clock, plus toggleable **Color** vs **Monochrome** weather icons
- **Home Folders & Dynamic Shortcuts**: group multiple apps and app shortcuts into folders pinned directly on Home with 2×2 preview icons and spring-animated folder popups
- **Expandable Dismissible Home Notifications**: unread favorite notifications now expand inline beneath the app row with spring animation and an instant **Dismiss (`×`)** button
- **Icon Packs, Shapes & Sizing (`Settings → Look`)**: apply custom icon packs with selectable **Icon Shapes** (`Original`, `Circle`, `Squircle`, `Rounded Square`, `Teardrop`), resizable icon size (`20–44 dp`), theme-tinted monochrome badges, and a live preview strip
- **Anchored & Spring-Animated App Pop-Up**: long-pressing or swiping right on an app now springs open anchored right next to that app row with **App Shortcuts collapsed by default** until expanded
- **Cleaner Controls, Bigger Floating Search & Top Drawer Search**:
  - Removed the Home screen gear icon; **long-press empty Home space** opens an animated Home Customize Menu (Settings, Look, Features, Add Widget, Create Folder)
  - Default **Swipe Left** opens the **App Drawer**; **Swipe Up** opens **App Search**
  - Enlarged & lifted the bottom-right floating circle (`58.dp`), with **long-press on the Home button** opening direct tap/double-tap/swipe-up/swipe-down customization
  - App Drawer search bar now expands & docks cleanly at the **top** when typing (with calculator results right underneath)
  - Added a **Search settings…** bar in **Settings** and categorized Look/Icons sections
- **Seamless In-App Updates**: signed with the persistent repository signing certificate (`ci/debug-signing.p12`, identical to `v0.8.0`), so future updates install directly over `v0.8.0+` without uninstalling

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
