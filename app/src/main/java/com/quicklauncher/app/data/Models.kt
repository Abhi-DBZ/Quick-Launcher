package com.quicklauncher.app.data

enum class ThemeMode(val code: Int, val label: String) {
    SYSTEM(0, "System"),
    LIGHT(1, "Light"),
    DARK(2, "Dark");

    companion object {
        fun fromCode(code: Int): ThemeMode = entries.firstOrNull { it.code == code } ?: SYSTEM
    }
}

enum class ClockStyle(val code: Int, val label: String) {
    DIGITAL(0, "Classic Clean"),
    STACKED(3, "Stacked Duo"),
    MINIMAL(1, "Minimal Inline"),
    IOS_LOCKSCREEN(4, "Lockscreen Bold"),
    COLOROS_AQUA(5, "Aqua Split"),
    EDITORIAL_SERIF(6, "Editorial Serif"),
    NOTHING_DOT(7, "Dot Matrix"),
    BOLD_BLOCK(8, "Heavy Hours"),
    OUTLINE_GLOW(9, "Ghost Soft"),
    VERTICAL_RULE(10, "Vertical Stack"),
    SIDE_BY_SIDE(11, "Split Columns"),
    CAPSULE_PILL(12, "Frosted Capsule"),
    ACCENT_HOURS(13, "Accent Hours"),
    ACCENT_MINUTES(14, "Accent Minutes"),
    MONO_TERMINAL(15, "Terminal"),
    WORLD_TICKER(16, "Live Ticker"),
    BIG_HOUR_TINY_MIN(17, "Hero Hour"),
    SOFT_HALO(18, "Soft Glow"),
    FRAMED_CARD(19, "Framed Card"),
    TWO_TONE_BAR(20, "Accent Rule"),
    WORD_CLOCK(21, "Word Clock"),
    BINARY_DOTS(22, "Dot Grid"),
    ANALOG_MINIMAL(23, "Analog Dial"),
    ANALOG_HYBRID(24, "Analog + Digital"),
    SWISS_RAIL(25, "Swiss Rail"),
    RETRO_QUARTZ(26, "Quartz Mono"),
    DAY_HERO(27, "Day Headline"),
    ZEN_STRIP(28, "Zen Strip"),
    DUO_BUBBLE(29, "Dual Tiles"),
    NEO_GROTESK(30, "Neo Grotesk"),
    GRADIENT_FILL(31, "Gradient Fill"),
    OUTLINE_STROKE(32, "Outline"),
    FLIP_TILES(33, "Flip Tiles"),
    STACKED_PILLS(34, "Stacked Pills"),
    MINUTE_RING(35, "Minute Ring"),
    DAY_ARC(36, "Day Arc"),
    GLASS_CARD(37, "Glass Card"),
    BIG_DATE(38, "Big Date"),
    TIMELINE(39, "Timeline"),
    SPORT_ITALIC(40, "Sport Italic"),
    TALL_CONDENSED(41, "Tall Condensed"),
    WIDE_LIGHT(42, "Wide Light"),
    HOUR_DOTS(43, "Hour Dots"),
    BOLD_ANALOG(44, "Bold Analog"),
    WORDS_BOLD(45, "Words Bold"),
    BRACKETS(46, "Brackets"),
    UNDERLINE(47, "Underline"),
    POSTER(48, "Poster"),
    NEON_GLOW(49, "Neon Glow"),
    HIDDEN(2, "Hidden");

    companion object {
        fun fromCode(code: Int): ClockStyle = entries.firstOrNull { it.code == code } ?: DIGITAL
    }
}

enum class AppFontFamily(val code: Int, val label: String) {
    SYSTEM(0, "System"),
    SANS(1, "Sans Serif"),
    SERIF(2, "Serif"),
    MONO(3, "Monospace");

    companion object {
        fun fromCode(code: Int): AppFontFamily = entries.firstOrNull { it.code == code } ?: SYSTEM
    }
}

enum class TextSizeScale(val code: Int, val label: String, val multiplier: Float) {
    SMALL(0, "Small", 0.88f),
    MEDIUM(1, "Medium", 1.0f),
    LARGE(2, "Large", 1.15f),
    XLARGE(3, "Extra Large", 1.32f);

    companion object {
        fun fromCode(code: Int): TextSizeScale = entries.firstOrNull { it.code == code } ?: MEDIUM
    }
}

enum class HomeTextAlign(val code: Int, val label: String) {
    LEFT(0, "Left"),
    CENTER(1, "Center"),
    RIGHT(2, "Right");

    companion object {
        fun fromCode(code: Int): HomeTextAlign = entries.firstOrNull { it.code == code } ?: LEFT
    }
}

enum class WidgetPosition(val code: Int, val label: String) {
    TOP_ABOVE_CLOCK(2, "Above clock"),
    ABOVE_FAVORITES(0, "Below clock"),
    BELOW_FAVORITES(1, "Below apps");

    companion object {
        fun fromCode(code: Int): WidgetPosition = entries.firstOrNull { it.code == code } ?: TOP_ABOVE_CLOCK
    }
}

enum class IconShape(val code: Int, val label: String) {
    DEFAULT(0, "Original"),
    CIRCLE(1, "Circle"),
    SQUIRCLE(2, "Squircle"),
    SQUARE(3, "Rounded"),
    TEARDROP(4, "Teardrop"),
    PEBBLE(5, "Pebble"),
    HEXAGON(6, "Hexagon"),
    DIAMOND(7, "Diamond");

    companion object {
        fun fromCode(code: Int): IconShape = entries.firstOrNull { it.code == code } ?: DEFAULT
    }
}

enum class IconThemeStyle(val code: Int, val label: String) {
    ORIGINAL(0, "Original"),
    PASTEL(1, "Pastel Pill"),
    VIVID(2, "Vivid Accent"),
    DARK_SLATE(3, "Dark Slate"),
    FROSTED(4, "Frosted Glass"),
    GLYPH_ONLY(5, "Glyph Only");

    companion object {
        fun fromCode(code: Int): IconThemeStyle = entries.firstOrNull { it.code == code } ?: ORIGINAL
    }
}

enum class HomeHeaderPosition(val code: Int, val label: String) {
    ABOVE_APPS(0, "Above apps"),
    TOP(1, "Top of screen");

    companion object {
        fun fromCode(code: Int): HomeHeaderPosition = entries.firstOrNull { it.code == code } ?: ABOVE_APPS
    }
}

enum class HomeButtonStyle(val code: Int, val label: String) {
    ACCENT_FILLED(0, "Theme Accent"),
    TONAL(1, "Soft Tonal"),
    SURFACE_GLASS(2, "Adaptive Surface"),
    OUTLINED(3, "Minimal Outline"),
    ICON_ONLY(4, "Floating Icon");

    companion object {
        fun fromCode(code: Int): HomeButtonStyle = entries.firstOrNull { it.code == code } ?: TONAL
    }
}

/** How an app appears when it is opened from Vega. SYSTEM keeps the phone's own animation. */
enum class OpenAnimation(val code: Int, val label: String) {
    SYSTEM(0, "System default"),
    GROW(1, "Grow from app"),
    REVEAL(2, "Reveal from app"),
    ZOOM(3, "Zoom in"),
    SLIDE_UP(4, "Slide up"),
    SLIDE_SIDE(5, "Slide from side"),
    FADE(6, "Fade");

    companion object {
        fun fromCode(code: Int): OpenAnimation = entries.firstOrNull { it.code == code } ?: SYSTEM
    }
}

/** How Vega's Home comes back after an app closes. SYSTEM adds nothing to the phone's own animation. */
enum class CloseAnimation(val code: Int, val label: String) {
    SYSTEM(0, "System default"),
    BACK_TO_APP(1, "Back to app"),
    ZOOM_IN(2, "Zoom in"),
    ZOOM_OUT(3, "Zoom out"),
    SLIDE_UP(4, "Slide up"),
    FADE(5, "Fade"),
    SPRING(6, "Spring");

    companion object {
        fun fromCode(code: Int): CloseAnimation = entries.firstOrNull { it.code == code } ?: SYSTEM
    }
}

enum class HomeButtonIcon(val code: Int, val label: String) {
    VEGA_STAR(0, "Vega Star"),
    SEARCH(1, "Search"),
    APPS(2, "Apps Grid"),
    SPARKLE(3, "Sparkle"),
    BOLT(4, "Wind Bolt"),
    COMPASS(5, "Compass"),
    ADD(6, "Plus"),
    MATCH_ACTION(7, "Match Action"),
    ARROW(8, "Arrow");

    companion object {
        fun fromCode(code: Int): HomeButtonIcon = entries.firstOrNull { it.code == code } ?: VEGA_STAR
    }
}

enum class GestureTrigger(
    val key: String,
    val label: String,
    val isHomeButton: Boolean = false
) {
    SWIPE_UP("swipe_up", "Swipe up"),
    SWIPE_DOWN("swipe_down", "Swipe down"),
    SWIPE_LEFT("swipe_left", "Swipe left"),
    SWIPE_RIGHT("swipe_right", "Swipe right"),
    DOUBLE_TAP("double_tap", "Double tap"),
    LONG_PRESS("long_press", "Long press empty space"),
    PINCH_IN("pinch_in", "Pinch in"),
    PINCH_OUT("pinch_out", "Pinch out"),
    BUTTON_TAP("button_tap", "Button single tap", isHomeButton = true),
    BUTTON_DOUBLE_TAP("button_double_tap", "Button double tap", isHomeButton = true),
    BUTTON_SWIPE_UP("button_swipe_up", "Button swipe up", isHomeButton = true),
    BUTTON_SWIPE_DOWN("button_swipe_down", "Button swipe down", isHomeButton = true),
    BUTTON_SWIPE_LEFT("button_swipe_left", "Button swipe left", isHomeButton = true),
    BUTTON_SWIPE_RIGHT("button_swipe_right", "Button swipe right", isHomeButton = true)
}

enum class GestureActionType(val code: String, val label: String) {
    APP_DRAWER("app_drawer", "Open app drawer"),
    NOTIFICATIONS("notifications", "Expand notifications"),
    LOCK_SCREEN("lock_screen", "Lock screen"),
    BLACKOUT_SLEEP("blackout_sleep", "Sleep screen (blackout)"),
    HOME_MENU("home_menu", "Quick customize menu"),
    SETTINGS("settings", "Open settings"),
    SEARCH("search", "Open drawer & search"),
    LAUNCH_APP("launch_app", "Launch app"),
    APP_SHORTCUT("app_shortcut", "App shortcut"),
    SCAN_BARCODE("scan_barcode", "Scan barcode / QR code"),
    NONE("none", "Do nothing");

    companion object {
        fun fromCode(code: String?): GestureActionType =
            entries.firstOrNull { it.code == code } ?: NONE
    }
}

data class GestureBinding(
    val action: GestureActionType,
    val appKey: String? = null
)

data class AppEntry(
    val componentKey: String,
    val packageName: String,
    val activityName: String,
    val originalLabel: String,
    val displayLabel: String = originalLabel,
    val userSerialNumber: Long = 0L,
    val isWorkProfile: Boolean = false,
    /** When the package was first installed (epoch ms), 0 if unknown. Drives the "new app" dot. */
    val firstInstallTimeMs: Long = 0L
) {
    fun isRecentlyInstalled(nowMs: Long): Boolean =
        firstInstallTimeMs > 0L && nowMs - firstInstallTimeMs in 0L until NEW_APP_WINDOW_MS

    companion object {
        /** How long a newly installed app keeps its marker in the drawer: 2 days. */
        const val NEW_APP_WINDOW_MS = 2L * 24L * 60L * 60L * 1000L
    }
}

data class AppShortcutItem(
    val id: String,
    val packageName: String,
    val label: String,
    val userSerialNumber: Long
)

data class FolderShortcutRef(
    val packageName: String,
    val shortcutId: String,
    val label: String,
    val userSerialNumber: Long = 0L
)

enum class FolderIconGlyph(val code: String, val label: String) {
    FOLDER("folder", "Folder"),
    STAR("star", "Star"),
    WORK("work", "Work"),
    HEART("heart", "Heart"),
    CHAT("chat", "Social"),
    MUSIC("music", "Music"),
    GAME("game", "Games"),
    SHOP("shop", "Shop"),
    CAMERA("camera", "Media"),
    BOOK("book", "Read"),
    TOOLS("tools", "Tools"),
    SHIELD("shield", "Privacy"),
    BOLT("bolt", "Quick"),
    SPARKLE("sparkle", "Magic"),
    TRAVEL("travel", "Travel"),
    FINANCE("finance", "Finance");

    companion object {
        fun fromCode(code: String): FolderIconGlyph = entries.firstOrNull { it.code == code } ?: FOLDER
    }
}

data class HomeFolder(
    val id: String,
    val name: String,
    val appKeys: List<String> = emptyList(),
    val shortcuts: List<FolderShortcutRef> = emptyList(),
    val useGrid: Boolean = false,
    val gridColumns: Int = 3,
    val hideLabels: Boolean = false,
    val iconGlyph: FolderIconGlyph = FolderIconGlyph.FOLDER,
    val iconPackDrawable: String = ""
) {
    val favoriteToken: String get() = FOLDER_PREFIX + id

    companion object {
        const val FOLDER_PREFIX = "folder:"
        fun isFolderToken(key: String): Boolean = key.startsWith(FOLDER_PREFIX)
        fun folderIdFromToken(key: String): String = key.removePrefix(FOLDER_PREFIX)
    }
}

data class WidgetEntry(
    val appWidgetId: Int,
    val heightDp: Int = 180,
    val position: WidgetPosition? = null,
    val fillScreen: Boolean = false
)

data class WeatherData(
    val temperatureC: Double,
    val weatherCode: Int,
    val description: String,
    val cityName: String,
    val updatedAtMs: Long
)

/** Full forecast for the weather sheet (times are local, "yyyy-MM-ddTHH:mm"). */
data class WeatherForecast(
    val cityName: String,
    val updatedAtMs: Long,
    val temperatureC: Double,
    val feelsLikeC: Double,
    val humidity: Int,
    val windKmh: Double,
    val weatherCode: Int,
    val isDay: Boolean,
    val hourly: List<HourForecast>,
    val daily: List<DayForecast>
)

data class HourForecast(val time: String, val temperatureC: Double, val weatherCode: Int, val isDay: Boolean, val rainChance: Int)

data class DayForecast(
    val date: String,
    val weatherCode: Int,
    val maxC: Double,
    val minC: Double,
    val rainChance: Int,
    val rainMm: Double,
    val sunrise: String,
    val sunset: String,
    val uvMax: Double
)

data class CityResult(
    val name: String,
    val region: String,
    val country: String,
    val latitude: Double,
    val longitude: Double
) {
    val displayName: String
        get() = listOf(name, region, country).filter { it.isNotBlank() }.distinct().joinToString(", ")
}

data class NotificationPreview(
    val key: String,
    val packageName: String,
    val appName: String,
    val title: String,
    val text: String,
    val timestampMs: Long,
    val canReply: Boolean = false
)

enum class StatusItemType(val code: String, val label: String) {
    WEATHER("weather", "Weather"),
    BATTERY("battery", "Battery"),
    STEPS("steps", "Steps");

    companion object {
        val DEFAULT_ORDER = listOf(WEATHER, BATTERY, STEPS)
        fun parseOrder(raw: String): List<StatusItemType> {
            val parsed = raw.split(',').mapNotNull { token ->
                entries.firstOrNull { it.code == token.trim() }
            }.distinct()
            val missing = entries.filterNot { it in parsed }
            return (parsed + missing).ifEmpty { DEFAULT_ORDER }
        }
        fun encodeOrder(list: List<StatusItemType>): String =
            list.distinct().joinToString(",") { it.code }
    }
}

enum class BatteryDisplayMode(val code: Int, val label: String) {
    ICON_AND_PERCENT(0, "Icon + %"),
    PERCENT_ONLY(1, "% Only");

    companion object {
        fun fromCode(code: Int): BatteryDisplayMode = entries.firstOrNull { it.code == code } ?: ICON_AND_PERCENT
    }
}

enum class WeatherIconPreset(val code: Int, val label: String) {
    LAYERED(0, "Layered"),
    GLOW(1, "Soft Glow"),
    FLAT(2, "Flat Vivid"),
    THIN_LINE(3, "Thin Line"),
    DUOTONE(4, "Duotone"),
    SOLID(5, "Solid Clean"),
    ORB(6, "Solar Orb"),
    BADGE(7, "Sky Badge"),
    CRISP(8, "Geo Crisp"),
    MONO_INK(9, "Monochrome"),
    NEON(10, "Neon"),
    PASTEL(11, "Pastel"),
    SUNSET(12, "Sunset"),
    BOLD_LINE(13, "Bold Line"),
    DOT_RAYS(14, "Dot Rays"),
    RAYS(15, "Sun Rays"),
    RING_BADGE(16, "Ring Badge"),
    FROSTED(17, "Frosted"),
    OCEAN(18, "Ocean"),
    MONO_SOLID(19, "Mono Solid"),
    M_GLASS_TILE(20, "Glass Tile"),
    M_GRADIENT_ORB(21, "Gradient Orb"),
    M_OUTLINE_RING(22, "Outline Ring"),
    M_DUOTONE_TILE(23, "Duotone Tile"),
    M_CANDY(24, "Candy"),
    M_MIDNIGHT(25, "Midnight"),
    M_SHARP_LINE(26, "Sharp Line"),
    M_BUBBLE_POP(27, "Bubble Pop"),
    M_SOFT_RAISED(28, "Soft Raised"),
    M_ACCENT_SOLID(29, "Accent Solid"),
    M_EMBER(30, "Ember"),
    M_MINT_FRESH(31, "Mint Fresh"),
    M_LAVENDER(32, "Lavender"),
    M_OCEAN_GLASS(33, "Ocean Glass"),
    M_CARBON(34, "Carbon"),
    M_PAPER(35, "Paper"),
    M_OUTLINE_SQUARE(36, "Outline Square"),
    M_DOT_ACCENT(37, "Dot Accent"),
    M_SQUARE_TILE(38, "Square Tile"),
    M_AURORA_RING(39, "Aurora Ring");

    companion object {
        fun fromCode(code: Int): WeatherIconPreset = entries.firstOrNull { it.code == code } ?: LAYERED
    }
}

enum class BatteryIconPreset(val code: Int, val label: String) {
    CAPSULE(0, "iOS Capsule"),
    VERTICAL(1, "Vertical Cell"),
    RING(2, "Circle Ring"),
    BOLT(3, "Bolt Fill"),
    BARS(4, "4-Bar Meter"),
    PILL_DOT(5, "Status Dot"),
    PULSE(6, "Power Pulse"),
    SHIELD(7, "Shield"),
    ECO_LEAF(8, "Eco Leaf"),
    GAUGE_ARC(9, "Speed Arc"),
    NEON_GLOW(10, "Neon Glow"),
    SOFT_PILL(11, "Soft Pill"),
    HALF_DIAL(12, "Half Dial"),
    BOLD_FRAME(13, "Bold Frame"),
    DOT_ROW(14, "Dot Row"),
    SEGMENT_5(15, "5 Segments"),
    RING_TILE(16, "Ring Tile"),
    FROSTED(17, "Frosted"),
    PROGRESS_LINE(18, "Progress Line"),
    SOLID_CELL(19, "Solid Cell"),
    M_GLASS_TILE(20, "Glass Tile"),
    M_GRADIENT_ORB(21, "Gradient Orb"),
    M_OUTLINE_RING(22, "Outline Ring"),
    M_DUOTONE_TILE(23, "Duotone Tile"),
    M_CANDY(24, "Candy"),
    M_MIDNIGHT(25, "Midnight"),
    M_SHARP_LINE(26, "Sharp Line"),
    M_BUBBLE_POP(27, "Bubble Pop"),
    M_SOFT_RAISED(28, "Soft Raised"),
    M_ACCENT_SOLID(29, "Accent Solid"),
    M_EMBER(30, "Ember"),
    M_MINT_FRESH(31, "Mint Fresh"),
    M_LAVENDER(32, "Lavender"),
    M_OCEAN_GLASS(33, "Ocean Glass"),
    M_CARBON(34, "Carbon"),
    M_PAPER(35, "Paper"),
    M_OUTLINE_SQUARE(36, "Outline Square"),
    M_DOT_ACCENT(37, "Dot Accent"),
    M_SQUARE_TILE(38, "Square Tile"),
    M_AURORA_RING(39, "Aurora Ring");

    companion object {
        fun fromCode(code: Int): BatteryIconPreset = entries.firstOrNull { it.code == code } ?: CAPSULE
    }
}

enum class StepsIconPreset(val code: Int, val label: String) {
    SOLES(0, "Dual Soles"),
    FOOTPRINT(1, "Footprint"),
    RUNNER(2, "Sprint"),
    FLAME(3, "Move Flame"),
    RING(4, "Move Ring"),
    PULSE(5, "Cadence"),
    TRAIL(6, "Trail Boot"),
    CHEVRON(7, "Forward"),
    BADGE(8, "Goal Star"),
    DOTS(9, "Pace Dots"),
    NEON_GLOW(10, "Neon Soles"),
    SOFT_PILL(11, "Soft Pill"),
    HALF_DIAL(12, "Half Dial"),
    BOLD_OUTLINE(13, "Bold Outline"),
    DOT_TRAIL(14, "Dot Trail"),
    STRIDE_BARS(15, "Stride Bars"),
    RING_TILE(16, "Ring Tile"),
    FROSTED(17, "Frosted"),
    WALKER(18, "Walker"),
    SOLID_FOOT(19, "Solid Foot"),
    M_GLASS_TILE(20, "Glass Tile"),
    M_GRADIENT_ORB(21, "Gradient Orb"),
    M_OUTLINE_RING(22, "Outline Ring"),
    M_DUOTONE_TILE(23, "Duotone Tile"),
    M_CANDY(24, "Candy"),
    M_MIDNIGHT(25, "Midnight"),
    M_SHARP_LINE(26, "Sharp Line"),
    M_BUBBLE_POP(27, "Bubble Pop"),
    M_SOFT_RAISED(28, "Soft Raised"),
    M_ACCENT_SOLID(29, "Accent Solid"),
    M_EMBER(30, "Ember"),
    M_MINT_FRESH(31, "Mint Fresh"),
    M_LAVENDER(32, "Lavender"),
    M_OCEAN_GLASS(33, "Ocean Glass"),
    M_CARBON(34, "Carbon"),
    M_PAPER(35, "Paper"),
    M_OUTLINE_SQUARE(36, "Outline Square"),
    M_DOT_ACCENT(37, "Dot Accent"),
    M_SQUARE_TILE(38, "Square Tile"),
    M_AURORA_RING(39, "Aurora Ring");

    companion object {
        fun fromCode(code: Int): StepsIconPreset = entries.firstOrNull { it.code == code } ?: SOLES
    }
}

/**
 * Status icon themes pairing coordinated Weather, Battery and Steps styles. Codes 20-39 are
 * the "modern" tile themes drawn by ModernStatusIcon (see ModernStatusStyle).
 */
enum class StatusIconTheme(
    val code: Int,
    val label: String,
    val weather: WeatherIconPreset,
    val battery: BatteryIconPreset,
    val steps: StepsIconPreset
) {
    SOFT_IOS(0, "Soft iOS", WeatherIconPreset.LAYERED, BatteryIconPreset.CAPSULE, StepsIconPreset.SOLES),
    AURORA_GLOW(1, "Aurora Glow", WeatherIconPreset.GLOW, BatteryIconPreset.RING, StepsIconPreset.RING),
    VIVID_FLAT(2, "Vivid Flat", WeatherIconPreset.FLAT, BatteryIconPreset.BOLT, StepsIconPreset.RUNNER),
    MINIMAL_LINE(3, "Minimal Line", WeatherIconPreset.THIN_LINE, BatteryIconPreset.VERTICAL, StepsIconPreset.PULSE),
    DUOTONE_PILL(4, "Duotone Pill", WeatherIconPreset.DUOTONE, BatteryIconPreset.PILL_DOT, StepsIconPreset.BADGE),
    SOLID_BOLD(5, "Solid Bold", WeatherIconPreset.SOLID, BatteryIconPreset.BARS, StepsIconPreset.FLAME),
    ORBIT_GAUGE(6, "Orbit Gauge", WeatherIconPreset.ORB, BatteryIconPreset.GAUGE_ARC, StepsIconPreset.CHEVRON),
    SKY_BADGE(7, "Sky Badge", WeatherIconPreset.BADGE, BatteryIconPreset.SHIELD, StepsIconPreset.DOTS),
    GEO_CRISP(8, "Geo Crisp", WeatherIconPreset.CRISP, BatteryIconPreset.PULSE, StepsIconPreset.TRAIL),
    MONOCHROME_INK(9, "Monochrome", WeatherIconPreset.MONO_INK, BatteryIconPreset.ECO_LEAF, StepsIconPreset.FOOTPRINT),
    NEON_NIGHT(10, "Neon Night", WeatherIconPreset.NEON, BatteryIconPreset.NEON_GLOW, StepsIconPreset.NEON_GLOW),
    PASTEL_DREAM(11, "Pastel Dream", WeatherIconPreset.PASTEL, BatteryIconPreset.SOFT_PILL, StepsIconPreset.SOFT_PILL),
    SUNSET_DIAL(12, "Sunset Dial", WeatherIconPreset.SUNSET, BatteryIconPreset.HALF_DIAL, StepsIconPreset.HALF_DIAL),
    BOLD_OUTLINE(13, "Bold Outline", WeatherIconPreset.BOLD_LINE, BatteryIconPreset.BOLD_FRAME, StepsIconPreset.BOLD_OUTLINE),
    DOT_MATRIX(14, "Dot Matrix", WeatherIconPreset.DOT_RAYS, BatteryIconPreset.DOT_ROW, StepsIconPreset.DOT_TRAIL),
    SUN_RAYS(15, "Sun Rays", WeatherIconPreset.RAYS, BatteryIconPreset.SEGMENT_5, StepsIconPreset.STRIDE_BARS),
    RING_BADGE(16, "Ring Badge", WeatherIconPreset.RING_BADGE, BatteryIconPreset.RING_TILE, StepsIconPreset.RING_TILE),
    FROSTED_GLASS(17, "Frosted Glass", WeatherIconPreset.FROSTED, BatteryIconPreset.FROSTED, StepsIconPreset.FROSTED),
    OCEAN_CALM(18, "Ocean Calm", WeatherIconPreset.OCEAN, BatteryIconPreset.PROGRESS_LINE, StepsIconPreset.WALKER),
    MONO_SOLID(19, "Mono Solid", WeatherIconPreset.MONO_SOLID, BatteryIconPreset.SOLID_CELL, StepsIconPreset.SOLID_FOOT),
    M_GLASS_TILE(20, "Glass Tile", WeatherIconPreset.M_GLASS_TILE, BatteryIconPreset.M_GLASS_TILE, StepsIconPreset.M_GLASS_TILE),
    M_GRADIENT_ORB(21, "Gradient Orb", WeatherIconPreset.M_GRADIENT_ORB, BatteryIconPreset.M_GRADIENT_ORB, StepsIconPreset.M_GRADIENT_ORB),
    M_OUTLINE_RING(22, "Outline Ring", WeatherIconPreset.M_OUTLINE_RING, BatteryIconPreset.M_OUTLINE_RING, StepsIconPreset.M_OUTLINE_RING),
    M_DUOTONE_TILE(23, "Duotone Tile", WeatherIconPreset.M_DUOTONE_TILE, BatteryIconPreset.M_DUOTONE_TILE, StepsIconPreset.M_DUOTONE_TILE),
    M_CANDY(24, "Candy", WeatherIconPreset.M_CANDY, BatteryIconPreset.M_CANDY, StepsIconPreset.M_CANDY),
    M_MIDNIGHT(25, "Midnight", WeatherIconPreset.M_MIDNIGHT, BatteryIconPreset.M_MIDNIGHT, StepsIconPreset.M_MIDNIGHT),
    M_SHARP_LINE(26, "Sharp Line", WeatherIconPreset.M_SHARP_LINE, BatteryIconPreset.M_SHARP_LINE, StepsIconPreset.M_SHARP_LINE),
    M_BUBBLE_POP(27, "Bubble Pop", WeatherIconPreset.M_BUBBLE_POP, BatteryIconPreset.M_BUBBLE_POP, StepsIconPreset.M_BUBBLE_POP),
    M_SOFT_RAISED(28, "Soft Raised", WeatherIconPreset.M_SOFT_RAISED, BatteryIconPreset.M_SOFT_RAISED, StepsIconPreset.M_SOFT_RAISED),
    M_ACCENT_SOLID(29, "Accent Solid", WeatherIconPreset.M_ACCENT_SOLID, BatteryIconPreset.M_ACCENT_SOLID, StepsIconPreset.M_ACCENT_SOLID),
    M_EMBER(30, "Ember", WeatherIconPreset.M_EMBER, BatteryIconPreset.M_EMBER, StepsIconPreset.M_EMBER),
    M_MINT_FRESH(31, "Mint Fresh", WeatherIconPreset.M_MINT_FRESH, BatteryIconPreset.M_MINT_FRESH, StepsIconPreset.M_MINT_FRESH),
    M_LAVENDER(32, "Lavender", WeatherIconPreset.M_LAVENDER, BatteryIconPreset.M_LAVENDER, StepsIconPreset.M_LAVENDER),
    M_OCEAN_GLASS(33, "Ocean Glass", WeatherIconPreset.M_OCEAN_GLASS, BatteryIconPreset.M_OCEAN_GLASS, StepsIconPreset.M_OCEAN_GLASS),
    M_CARBON(34, "Carbon", WeatherIconPreset.M_CARBON, BatteryIconPreset.M_CARBON, StepsIconPreset.M_CARBON),
    M_PAPER(35, "Paper", WeatherIconPreset.M_PAPER, BatteryIconPreset.M_PAPER, StepsIconPreset.M_PAPER),
    M_OUTLINE_SQUARE(36, "Outline Square", WeatherIconPreset.M_OUTLINE_SQUARE, BatteryIconPreset.M_OUTLINE_SQUARE, StepsIconPreset.M_OUTLINE_SQUARE),
    M_DOT_ACCENT(37, "Dot Accent", WeatherIconPreset.M_DOT_ACCENT, BatteryIconPreset.M_DOT_ACCENT, StepsIconPreset.M_DOT_ACCENT),
    M_SQUARE_TILE(38, "Square Tile", WeatherIconPreset.M_SQUARE_TILE, BatteryIconPreset.M_SQUARE_TILE, StepsIconPreset.M_SQUARE_TILE),
    M_AURORA_RING(39, "Aurora Ring", WeatherIconPreset.M_AURORA_RING, BatteryIconPreset.M_AURORA_RING, StepsIconPreset.M_AURORA_RING);

    /** Themes that always draw Weather, Battery and Steps in a single ink colour. */
    val isMonochrome: Boolean get() = this == MONOCHROME_INK || this == MONO_SOLID

    companion object {
        fun fromCode(code: Int): StatusIconTheme = entries.firstOrNull { it.code == code } ?: SOFT_IOS
    }
}

data class CalendarEventSummary(
    val title: String,
    val startTimeMs: Long,
    val allDay: Boolean
)

data class MediaPlaybackState(
    val title: String,
    val artist: String,
    val isPlaying: Boolean,
    val packageName: String,
    val albumArt: android.graphics.Bitmap? = null
)
