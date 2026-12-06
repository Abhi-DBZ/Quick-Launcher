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
    DIGITAL(0, "Digital"),
    STACKED(3, "Stacked"),
    MINIMAL(1, "Minimal"),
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
    ABOVE_FAVORITES(0, "Above apps"),
    BELOW_FAVORITES(1, "Below apps"),
    TOP_ABOVE_CLOCK(2, "Top of screen");

    companion object {
        fun fromCode(code: Int): WidgetPosition = entries.firstOrNull { it.code == code } ?: TOP_ABOVE_CLOCK
    }
}

enum class IconShape(val code: Int, val label: String) {
    DEFAULT(0, "Original"),
    CIRCLE(1, "Circle"),
    SQUIRCLE(2, "Rounded"),
    SQUARE(3, "Square"),
    TEARDROP(4, "Teardrop");

    companion object {
        fun fromCode(code: Int): IconShape = entries.firstOrNull { it.code == code } ?: DEFAULT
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

enum class HomeButtonIcon(val code: Int, val label: String) {
    VEGA_STAR(0, "Vega Star"),
    SEARCH(1, "Search"),
    APPS(2, "Apps Grid"),
    SPARKLE(3, "Sparkle"),
    BOLT(4, "Wind Bolt"),
    COMPASS(5, "Compass"),
    ADD(6, "Plus"),
    MATCH_ACTION(7, "Match Action");

    companion object {
        fun fromCode(code: Int): HomeButtonIcon = entries.firstOrNull { it.code == code } ?: MATCH_ACTION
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
    BUTTON_TAP("button_tap", "Button single tap", isHomeButton = true),
    BUTTON_DOUBLE_TAP("button_double_tap", "Button double tap", isHomeButton = true),
    BUTTON_SWIPE_UP("button_swipe_up", "Button swipe up", isHomeButton = true),
    BUTTON_SWIPE_DOWN("button_swipe_down", "Button swipe down", isHomeButton = true)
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
    val isWorkProfile: Boolean = false
)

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

data class HomeFolder(
    val id: String,
    val name: String,
    val appKeys: List<String> = emptyList(),
    val shortcuts: List<FolderShortcutRef> = emptyList()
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
    val heightDp: Int = 180
)

data class WeatherData(
    val temperatureC: Double,
    val weatherCode: Int,
    val description: String,
    val cityName: String,
    val updatedAtMs: Long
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
    val timestampMs: Long
)

data class CalendarEventSummary(
    val title: String,
    val startTimeMs: Long,
    val allDay: Boolean
)

data class MediaPlaybackState(
    val title: String,
    val artist: String,
    val isPlaying: Boolean,
    val packageName: String
)
