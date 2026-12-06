package com.quicklauncher.app

import com.quicklauncher.app.data.AppFontFamily
import com.quicklauncher.app.data.ClockStyle
import com.quicklauncher.app.data.GestureActionType
import com.quicklauncher.app.data.GestureBinding
import com.quicklauncher.app.data.GestureTrigger
import com.quicklauncher.app.data.HomeButtonIcon
import com.quicklauncher.app.data.HomeButtonStyle
import com.quicklauncher.app.data.HomeTextAlign
import com.quicklauncher.app.data.SettingsStore
import com.quicklauncher.app.data.TextSizeScale
import com.quicklauncher.app.data.ThemeMode
import com.quicklauncher.app.data.WidgetPosition
import com.quicklauncher.app.data.exportSettingsToJson
import com.quicklauncher.app.data.parseSettingsFromJson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class SettingsBackupTest {
    @Test
    fun exportAndParseRoundTripPreservesSettings() {
        val gestures = SettingsStore.defaultGestures().toMutableMap().apply {
            put(GestureTrigger.SWIPE_LEFT, GestureBinding(GestureActionType.LAUNCH_APP, "com.camera/Main"))
            put(GestureTrigger.BUTTON_TAP, GestureBinding(GestureActionType.APP_DRAWER))
            put(GestureTrigger.BUTTON_SWIPE_UP, GestureBinding(GestureActionType.SEARCH))
        }

        val json = exportSettingsToJson(
            themeMode = ThemeMode.DARK,
            dynamicColor = false,
            seedColor = 0xFF00897B.toInt(),
            pureBlack = true,
            showWallpaper = false,
            wallpaperScrimAlpha = 0.6f,
            fontFamily = AppFontFamily.MONO,
            textSize = TextSizeScale.LARGE,
            textAlign = HomeTextAlign.CENTER,
            clockStyle = ClockStyle.MINIMAL,
            clockFormatMode = SettingsStore.CLOCK_FORMAT_24H,
            maxFavorites = 8,
            favorites = listOf("com.phone/Dialer", "com.msg/Chat"),
            hiddenApps = setOf("com.bloat/App"),
            renamedApps = mapOf("com.msg/Chat" to "Texts"),
            showHomeIcons = false,
            showDrawerIcons = true,
            monochromeAppIcons = true,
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
            showCalendarEvent = true,
            showMusicControls = true,
            showNotificationBadges = true,
            showNotificationPreview = false,
            notificationPreviewApps = setOf("com.msg"),
            widgetPosition = WidgetPosition.ABOVE_FAVORITES,
            gestures = gestures
        )

        val restored = parseSettingsFromJson(json)
        assertNotNull(restored)
        assertEquals(ThemeMode.DARK, restored!!.themeMode)
        assertEquals(false, restored.dynamicColor)
        assertEquals(true, restored.pureBlack)
        assertEquals(AppFontFamily.MONO, restored.fontFamily)
        assertEquals(TextSizeScale.LARGE, restored.textSize)
        assertEquals(HomeTextAlign.CENTER, restored.textAlign)
        assertEquals(ClockStyle.MINIMAL, restored.clockStyle)
        assertEquals(8, restored.maxFavorites)
        assertEquals(listOf("com.phone/Dialer", "com.msg/Chat"), restored.favorites)
        assertEquals(setOf("com.bloat/App"), restored.hiddenApps)
        assertEquals("Texts", restored.renamedApps["com.msg/Chat"])
        assertEquals(false, restored.showHomeIcons)
        assertEquals(true, restored.showDrawerIcons)
        assertEquals(true, restored.monochromeAppIcons)
        assertEquals(HomeButtonStyle.ACCENT_FILLED, restored.homeButtonStyle)
        assertEquals(HomeButtonIcon.VEGA_STAR, restored.homeButtonIcon)
        assertEquals("Tokyo", restored.weatherCityName)
        assertEquals(60, restored.weatherRefreshMinutes)
        assertEquals(WidgetPosition.ABOVE_FAVORITES, restored.widgetPosition)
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
