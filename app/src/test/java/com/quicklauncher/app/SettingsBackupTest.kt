package com.quicklauncher.app

import com.quicklauncher.app.core.WeatherParser
import com.quicklauncher.app.data.AppFontFamily
import com.quicklauncher.app.data.BatteryDisplayMode
import com.quicklauncher.app.data.BatteryIconPreset
import com.quicklauncher.app.data.ClockStyle
import com.quicklauncher.app.data.FolderIconGlyph
import com.quicklauncher.app.data.FolderShortcutRef
import com.quicklauncher.app.data.GestureActionType
import com.quicklauncher.app.data.GestureBinding
import com.quicklauncher.app.data.GestureTrigger
import com.quicklauncher.app.data.HomeButtonIcon
import com.quicklauncher.app.data.HomeButtonStyle
import com.quicklauncher.app.data.HomeFolder
import com.quicklauncher.app.data.HomeHeaderPosition
import com.quicklauncher.app.data.HomeTextAlign
import com.quicklauncher.app.data.IconShape
import com.quicklauncher.app.data.IconThemeStyle
import com.quicklauncher.app.data.SettingsStore
import com.quicklauncher.app.data.StatusIconTheme
import com.quicklauncher.app.data.StatusItemType
import com.quicklauncher.app.data.StepsIconPreset
import com.quicklauncher.app.data.TextSizeScale
import com.quicklauncher.app.data.ThemeMode
import com.quicklauncher.app.data.WeatherIconPreset
import com.quicklauncher.app.data.WidgetPosition
import com.quicklauncher.app.data.exportSettingsToJson
import com.quicklauncher.app.data.parseSettingsFromJson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class SettingsBackupTest {
    @Test
    fun clockStyleHasFiftyOptionsAndWeatherCompactFormatsDegreeOnly() {
        assertEquals(50, ClockStyle.entries.size)
        assertEquals(40, StatusIconTheme.entries.size)
        assertEquals(40, WeatherIconPreset.entries.size)
        assertEquals(40, BatteryIconPreset.entries.size)
        assertEquals(40, StepsIconPreset.entries.size)
        // Every modern theme (codes 20-39) has a tile style, and codes never repeat
        StatusIconTheme.entries.filter { it.code >= 20 }.forEach { theme ->
            assertNotNull(com.quicklauncher.app.ui.ModernStatusStyle.forCode(theme.code))
        }
        assertEquals(ClockStyle.entries.size, ClockStyle.entries.map { it.code }.toSet().size)
        assertEquals(StatusIconTheme.entries.size, StatusIconTheme.entries.map { it.code }.toSet().size)
        assertEquals(
            listOf(StatusItemType.STEPS, StatusItemType.WEATHER, StatusItemType.BATTERY),
            StatusItemType.parseOrder("steps,weather,battery")
        )
        assertEquals("28°", WeatherParser.formatCompactTemperature(28.2, false))
    }

    @Test
    fun defaultGesturesMatchSpec() {
        val defaults = SettingsStore.defaultGestures()
        assertEquals(GestureActionType.SEARCH, defaults[GestureTrigger.SWIPE_UP]?.action)
        assertEquals(GestureActionType.APP_DRAWER, defaults[GestureTrigger.SWIPE_LEFT]?.action)
        assertEquals(GestureActionType.HOME_MENU, defaults[GestureTrigger.LONG_PRESS]?.action)
    }

    @Test
    fun exportAndParseRoundTripPreservesSettings() {
        val gestures = SettingsStore.defaultGestures().toMutableMap().apply {
            put(GestureTrigger.SWIPE_LEFT, GestureBinding(GestureActionType.LAUNCH_APP, "com.camera/Main"))
            put(GestureTrigger.BUTTON_TAP, GestureBinding(GestureActionType.APP_DRAWER))
            put(GestureTrigger.BUTTON_SWIPE_UP, GestureBinding(GestureActionType.SEARCH))
        }
        val folders = listOf(
            HomeFolder(
                id = "f_work",
                name = "Work",
                appKeys = listOf("com.mail/Main", "com.notes/Main"),
                shortcuts = listOf(FolderShortcutRef("com.mail", "compose", "New email", 0L)),
                useGrid = true,
                gridColumns = 4,
                hideLabels = true,
                iconGlyph = FolderIconGlyph.WORK,
                iconPackDrawable = "folder_work"
            )
        )

        val customOrder = listOf(StatusItemType.BATTERY, StatusItemType.STEPS, StatusItemType.WEATHER)

        val json = exportSettingsToJson(
            themeMode = ThemeMode.DARK,
            dynamicColor = false,
            seedColor = 0xFF00897B.toInt(),
            pureBlack = true,
            showWallpaper = false,
            wallpaperScrimAlpha = 0.6f,
            fontFamily = AppFontFamily.MONO,
            textSize = TextSizeScale.LARGE,
            fontScale = 1.24f,
            clockScale = 1.42f,
            textAlign = HomeTextAlign.CENTER,
            clockStyle = ClockStyle.IOS_LOCKSCREEN,
            clockFormatMode = SettingsStore.CLOCK_FORMAT_24H,
            headerPosition = HomeHeaderPosition.TOP,
            maxFavorites = 8,
            favorites = listOf("com.phone/Dialer", "folder:f_work", "com.msg/Chat"),
            folders = folders,
            hiddenApps = setOf("com.bloat/App"),
            renamedApps = mapOf("com.msg/Chat" to "Texts"),
            customAppIcons = mapOf("com.camera/Main" to "com.pack.icons:ic_cam"),
            showHomeIcons = false,
            showDrawerIcons = true,
            monochromeAppIcons = true,
            iconThemeStyle = IconThemeStyle.DARK_SLATE,
            iconShape = IconShape.PEBBLE,
            iconSizeDp = 34,
            iconPackPackage = "com.pack.icons",
            homeButtonStyle = HomeButtonStyle.ACCENT_FILLED,
            homeButtonIcon = HomeButtonIcon.VEGA_STAR,
            autoKeyboardDrawer = true,
            showWeather = true,
            weatherUseFahrenheit = true,
            weatherUseGps = false,
            weatherCityName = "Tokyo",
            weatherLat = 35.68,
            weatherLon = 139.76,
            weatherRefreshMinutes = 60,
            weatherColorIcon = false,
            showBatteryInfo = false,
            showStepsInfo = true,
            statusOrder = customOrder,
            batteryDisplayMode = BatteryDisplayMode.PERCENT_ONLY,
            statusIconTheme = StatusIconTheme.ORBIT_GAUGE,
            showCalendarEvent = true,
            showMusicControls = true,
            showNotificationBadges = true,
            showNotificationPreview = false,
            notificationPreviewApps = setOf("com.msg"),
            widgetPosition = WidgetPosition.TOP_ABOVE_CLOCK,
            replaceClockWithWidget = true,
            widgetFillScreen = true,
            gestures = gestures
        )

        val restored = parseSettingsFromJson(json)
        assertNotNull(restored)
        assertEquals(ThemeMode.DARK, restored!!.themeMode)
        assertEquals(false, restored.dynamicColor)
        assertEquals(true, restored.pureBlack)
        assertEquals(AppFontFamily.MONO, restored.fontFamily)
        assertEquals(TextSizeScale.LARGE, restored.textSize)
        assertEquals(1.24f, restored.fontScale, 0.001f)
        assertEquals(1.42f, restored.clockScale, 0.001f)
        assertEquals(HomeTextAlign.CENTER, restored.textAlign)
        assertEquals(ClockStyle.IOS_LOCKSCREEN, restored.clockStyle)
        assertEquals(HomeHeaderPosition.TOP, restored.headerPosition)
        assertEquals(8, restored.maxFavorites)
        assertEquals(listOf("com.phone/Dialer", "folder:f_work", "com.msg/Chat"), restored.favorites)
        assertEquals(1, restored.folders.size)
        val restoredFolder = restored.folders.first()
        assertEquals("Work", restoredFolder.name)
        assertEquals(listOf("com.mail/Main", "com.notes/Main"), restoredFolder.appKeys)
        assertEquals("compose", restoredFolder.shortcuts.first().shortcutId)
        assertEquals(true, restoredFolder.useGrid)
        assertEquals(4, restoredFolder.gridColumns)
        assertEquals(true, restoredFolder.hideLabels)
        assertEquals(FolderIconGlyph.WORK, restoredFolder.iconGlyph)
        assertEquals("folder_work", restoredFolder.iconPackDrawable)
        assertEquals(setOf("com.bloat/App"), restored.hiddenApps)
        assertEquals("Texts", restored.renamedApps["com.msg/Chat"])
        assertEquals("com.pack.icons:ic_cam", restored.customAppIcons["com.camera/Main"])
        assertEquals(false, restored.showHomeIcons)
        assertEquals(true, restored.showDrawerIcons)
        assertEquals(true, restored.monochromeAppIcons)
        assertEquals(IconThemeStyle.DARK_SLATE, restored.iconThemeStyle)
        assertEquals(IconShape.PEBBLE, restored.iconShape)
        assertEquals(34, restored.iconSizeDp)
        assertEquals(HomeButtonStyle.ACCENT_FILLED, restored.homeButtonStyle)
        assertEquals(HomeButtonIcon.VEGA_STAR, restored.homeButtonIcon)
        assertEquals("Tokyo", restored.weatherCityName)
        assertEquals(60, restored.weatherRefreshMinutes)
        assertEquals(false, restored.weatherColorIcon)
        assertEquals(false, restored.showBatteryInfo)
        assertEquals(true, restored.showStepsInfo)
        assertEquals(customOrder, restored.statusOrder)
        assertEquals(BatteryDisplayMode.PERCENT_ONLY, restored.batteryDisplayMode)
        assertEquals(StatusIconTheme.ORBIT_GAUGE, restored.statusIconTheme)
        assertEquals(StatusIconTheme.ORBIT_GAUGE.weather, restored.weatherIconPreset)
        assertEquals(StatusIconTheme.ORBIT_GAUGE.battery, restored.batteryIconPreset)
        assertEquals(StatusIconTheme.ORBIT_GAUGE.steps, restored.stepsIconPreset)
        assertEquals(WidgetPosition.TOP_ABOVE_CLOCK, restored.widgetPosition)
        assertEquals(true, restored.replaceClockWithWidget)
        assertEquals(true, restored.widgetFillScreen)
        assertEquals(
            GestureBinding(GestureActionType.LAUNCH_APP, "com.camera/Main"),
            restored.gestures[GestureTrigger.SWIPE_LEFT]
        )
        assertEquals(
            GestureBinding(GestureActionType.APP_DRAWER),
            restored.gestures[GestureTrigger.BUTTON_TAP]
        )
        assertEquals(
            GestureBinding(GestureActionType.SEARCH),
            restored.gestures[GestureTrigger.BUTTON_SWIPE_UP]
        )
    }

    @Test
    fun invalidJsonReturnsNull() {
        assertNull(parseSettingsFromJson("{not-valid"))
    }
}
