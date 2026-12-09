package com.quicklauncher.app.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONArray
import org.json.JSONObject

/**
 * SharedPreferences-backed reactive settings store with full JSON backup & restore.
 * Reads synchronously at startup so the home screen renders without async flicker.
 */
class SettingsStore(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _themeMode = MutableStateFlow(ThemeMode.fromCode(prefs.getInt(KEY_THEME_MODE, 0)))
    private val _dynamicColor = MutableStateFlow(prefs.getBoolean(KEY_DYNAMIC_COLOR, true))
    private val _seedColor = MutableStateFlow(prefs.getInt(KEY_SEED_COLOR, DEFAULT_SEED_COLOR))
    private val _pureBlack = MutableStateFlow(prefs.getBoolean(KEY_PURE_BLACK, false))
    private val _showWallpaper = MutableStateFlow(prefs.getBoolean(KEY_SHOW_WALLPAPER, true))
    private val _wallpaperScrimAlpha = MutableStateFlow(prefs.getFloat(KEY_SCRIM_ALPHA, 0.48f))

    private val _fontFamily = MutableStateFlow(AppFontFamily.fromCode(prefs.getInt(KEY_FONT_FAMILY, 0)))
    private val _textSize = MutableStateFlow(TextSizeScale.fromCode(prefs.getInt(KEY_TEXT_SIZE, 1)))
    private val _fontScale = MutableStateFlow(
        if (prefs.contains(KEY_FONT_SCALE)) {
            prefs.getFloat(KEY_FONT_SCALE, 1.0f).coerceIn(MIN_FONT_SCALE, MAX_FONT_SCALE)
        } else {
            _textSize.value.multiplier
        }
    )
    private val _clockScale = MutableStateFlow(prefs.getFloat(KEY_CLOCK_SCALE, 1.0f).coerceIn(0.70f, 1.80f))
    private val _textAlign = MutableStateFlow(HomeTextAlign.fromCode(prefs.getInt(KEY_TEXT_ALIGN, 0)))
    private val _drawerFontScale = MutableStateFlow(
        prefs.getFloat(KEY_DRAWER_FONT_SCALE, _fontScale.value).coerceIn(MIN_FONT_SCALE, MAX_FONT_SCALE)
    )
    private val _weatherScale = MutableStateFlow(
        prefs.getFloat(KEY_WEATHER_SCALE, _clockScale.value).coerceIn(MIN_STATUS_SCALE, MAX_STATUS_SCALE)
    )
    private val _batteryScale = MutableStateFlow(
        prefs.getFloat(KEY_BATTERY_SCALE, _clockScale.value).coerceIn(MIN_STATUS_SCALE, MAX_STATUS_SCALE)
    )
    private val _stepsScale = MutableStateFlow(
        prefs.getFloat(KEY_STEPS_SCALE, _clockScale.value).coerceIn(MIN_STATUS_SCALE, MAX_STATUS_SCALE)
    )
    private val _musicPillBackground = MutableStateFlow(prefs.getBoolean(KEY_MUSIC_PILL_BG, true))
    private val _musicAlbumArt = MutableStateFlow(prefs.getBoolean(KEY_MUSIC_ALBUM_ART, true))
    private val _exactAccentColors = MutableStateFlow(prefs.getBoolean(KEY_EXACT_ACCENT, false))
    private val _autoRotate = MutableStateFlow(prefs.getBoolean(KEY_AUTO_ROTATE, false))
    private val _markNewApps = MutableStateFlow(prefs.getBoolean(KEY_MARK_NEW_APPS, true))
    private val _showNextAlarm = MutableStateFlow(prefs.getBoolean(KEY_SHOW_NEXT_ALARM, true))
    private val _searchContacts = MutableStateFlow(prefs.getBoolean(KEY_SEARCH_CONTACTS, false))
    private val _searchSettings = MutableStateFlow(prefs.getBoolean(KEY_SEARCH_SETTINGS, true))

    private val _clockStyle = MutableStateFlow(ClockStyle.fromCode(prefs.getInt(KEY_CLOCK_STYLE, 0)))
    private val _clockFormatMode = MutableStateFlow(prefs.getInt(KEY_CLOCK_FORMAT, CLOCK_FORMAT_SYSTEM))
    private val _maxFavorites = MutableStateFlow(prefs.getInt(KEY_MAX_FAVORITES, 7).coerceIn(1, 12))

    private val _favorites = MutableStateFlow(readStringList(KEY_FAVORITES))
    private val _hiddenApps = MutableStateFlow(readStringSet(KEY_HIDDEN_APPS))
    private val _renamedApps = MutableStateFlow(readStringMap(KEY_RENAMED_APPS))
    private val _customAppIcons = MutableStateFlow(readStringMap(KEY_CUSTOM_APP_ICONS))

    private val legacyShowIcons = prefs.getBoolean(KEY_SHOW_ICONS, false)
    private val _showHomeIcons = MutableStateFlow(prefs.getBoolean(KEY_SHOW_HOME_ICONS, legacyShowIcons))
    private val _showDrawerIcons = MutableStateFlow(prefs.getBoolean(KEY_SHOW_DRAWER_ICONS, legacyShowIcons))
    private val _iconPackPackage = MutableStateFlow(prefs.getString(KEY_ICON_PACK, "") ?: "")
    private val _autoKeyboardDrawer = MutableStateFlow(prefs.getBoolean(KEY_AUTO_KEYBOARD, false))

    private val _showWeather = MutableStateFlow(prefs.getBoolean(KEY_SHOW_WEATHER, true))
    private val _weatherUseFahrenheit = MutableStateFlow(prefs.getBoolean(KEY_WEATHER_FAHRENHEIT, false))
    private val _weatherUseGps = MutableStateFlow(prefs.getBoolean(KEY_WEATHER_GPS, false))
    private val _weatherCityName = MutableStateFlow(prefs.getString(KEY_WEATHER_CITY, "") ?: "")
    private val _weatherLat = MutableStateFlow(Double.fromBits(prefs.getLong(KEY_WEATHER_LAT, Double.NaN.toBits())))
    private val _weatherLon = MutableStateFlow(Double.fromBits(prefs.getLong(KEY_WEATHER_LON, Double.NaN.toBits())))
    private val _weatherRefreshMinutes = MutableStateFlow(prefs.getInt(KEY_WEATHER_INTERVAL, 30))

    private val _showCalendarEvent = MutableStateFlow(prefs.getBoolean(KEY_SHOW_CALENDAR, false))
    private val _showMusicControls = MutableStateFlow(prefs.getBoolean(KEY_SHOW_MUSIC, false))

    private val _showNotificationBadges = MutableStateFlow(prefs.getBoolean(KEY_NOTIF_BADGES, true))
    private val _showNotificationPreview = MutableStateFlow(prefs.getBoolean(KEY_NOTIF_PREVIEW, true))
    private val _notificationPreviewApps = MutableStateFlow(readStringSet(KEY_NOTIF_PREVIEW_APPS))

    private val _widgetPosition = MutableStateFlow(WidgetPosition.fromCode(prefs.getInt(KEY_WIDGET_POS, WidgetPosition.TOP_ABOVE_CLOCK.code)))
    private val _stackWidgets = MutableStateFlow(prefs.getBoolean(KEY_STACK_WIDGETS, true))
    private val _replaceClockWithWidget = MutableStateFlow(prefs.getBoolean(KEY_REPLACE_CLOCK_WIDGET, false))
    private val _widgetFillScreen = MutableStateFlow(prefs.getBoolean(KEY_WIDGET_FILL_SCREEN, false))
    private val _showHomeAlphabetWave = MutableStateFlow(prefs.getBoolean(KEY_HOME_WAVE, true))
    private val _hideStatusBar = MutableStateFlow(prefs.getBoolean(KEY_HIDE_STATUS_BAR, false))
    private val _homeButtonStyle = MutableStateFlow(HomeButtonStyle.fromCode(prefs.getInt(KEY_HOME_BUTTON_STYLE, HomeButtonStyle.TONAL.code)))
    private val _openAnimation = MutableStateFlow(OpenAnimation.fromCode(prefs.getInt(KEY_OPEN_ANIMATION, OpenAnimation.SYSTEM.code)))
    private val _scannerTarget = MutableStateFlow(prefs.getString(KEY_SCANNER_TARGET, "") ?: "")
    private val _closeAnimation = MutableStateFlow(CloseAnimation.fromCode(prefs.getInt(KEY_CLOSE_ANIMATION, CloseAnimation.SYSTEM.code)))
    private val _homeButtonIcon = MutableStateFlow(HomeButtonIcon.fromCode(prefs.getInt(KEY_HOME_BUTTON_ICON, HomeButtonIcon.VEGA_STAR.code)))
    private val initialIconTheme = if (prefs.contains(KEY_ICON_THEME_STYLE)) {
        IconThemeStyle.fromCode(prefs.getInt(KEY_ICON_THEME_STYLE, IconThemeStyle.ORIGINAL.code))
    } else if (prefs.getBoolean(KEY_MONO_APP_ICONS, false)) {
        IconThemeStyle.PASTEL
    } else {
        IconThemeStyle.ORIGINAL
    }
    private val _iconThemeStyle = MutableStateFlow(initialIconTheme)
    private val _monochromeAppIcons = MutableStateFlow(initialIconTheme != IconThemeStyle.ORIGINAL)
    private val _iconShape = MutableStateFlow(IconShape.fromCode(prefs.getInt(KEY_ICON_SHAPE, IconShape.DEFAULT.code)))
    private val _iconSizeDp = MutableStateFlow(prefs.getInt(KEY_ICON_SIZE_DP, 28).coerceIn(20, 44))
    private val _headerPosition = MutableStateFlow(HomeHeaderPosition.fromCode(prefs.getInt(KEY_HEADER_POS, HomeHeaderPosition.ABOVE_APPS.code)))
    private val _weatherColorIcon = MutableStateFlow(prefs.getBoolean(KEY_WEATHER_COLOR_ICON, true))
    private val _showBatteryInfo = MutableStateFlow(prefs.getBoolean(KEY_SHOW_BATTERY, true))
    private val _showStepsInfo = MutableStateFlow(prefs.getBoolean(KEY_SHOW_STEPS, false))
    private val _statusOrder = MutableStateFlow(
        StatusItemType.parseOrder(prefs.getString(KEY_STATUS_ORDER, "") ?: "")
    )
    private val _batteryDisplayMode = MutableStateFlow(
        BatteryDisplayMode.fromCode(prefs.getInt(KEY_BATTERY_DISPLAY_MODE, BatteryDisplayMode.ICON_AND_PERCENT.code))
    )
    private val initialStatusTheme = if (prefs.contains(KEY_STATUS_ICON_THEME)) {
        StatusIconTheme.fromCode(prefs.getInt(KEY_STATUS_ICON_THEME, StatusIconTheme.SOFT_IOS.code))
    } else {
        val wPreset = WeatherIconPreset.fromCode(prefs.getInt(KEY_WEATHER_ICON_PRESET, WeatherIconPreset.LAYERED.code))
        StatusIconTheme.entries.firstOrNull { it.weather == wPreset } ?: StatusIconTheme.SOFT_IOS
    }
    private val _statusIconTheme = MutableStateFlow(initialStatusTheme)
    private val _weatherIconPreset = MutableStateFlow(initialStatusTheme.weather)
    private val _batteryIconPreset = MutableStateFlow(initialStatusTheme.battery)
    private val _stepsIconPreset = MutableStateFlow(initialStatusTheme.steps)
    private val _folders = MutableStateFlow(readFolders())
    private val _onboardingDone = MutableStateFlow(prefs.getBoolean(KEY_ONBOARDING_DONE, false))
    private val _widgets = MutableStateFlow(readWidgets())
    private val _gestures = MutableStateFlow(readGestures())

    val themeMode: StateFlow<ThemeMode> = _themeMode
    val dynamicColor: StateFlow<Boolean> = _dynamicColor
    val seedColor: StateFlow<Int> = _seedColor
    val pureBlack: StateFlow<Boolean> = _pureBlack
    val showWallpaper: StateFlow<Boolean> = _showWallpaper
    val wallpaperScrimAlpha: StateFlow<Float> = _wallpaperScrimAlpha
    val fontFamily: StateFlow<AppFontFamily> = _fontFamily
    val textSize: StateFlow<TextSizeScale> = _textSize
    val fontScale: StateFlow<Float> = _fontScale
    val clockScale: StateFlow<Float> = _clockScale
    val drawerFontScale: StateFlow<Float> = _drawerFontScale
    val weatherScale: StateFlow<Float> = _weatherScale
    val batteryScale: StateFlow<Float> = _batteryScale
    val stepsScale: StateFlow<Float> = _stepsScale
    val musicPillBackground: StateFlow<Boolean> = _musicPillBackground
    val musicAlbumArt: StateFlow<Boolean> = _musicAlbumArt
    val exactAccentColors: StateFlow<Boolean> = _exactAccentColors
    val autoRotate: StateFlow<Boolean> = _autoRotate
    val markNewApps: StateFlow<Boolean> = _markNewApps
    val showNextAlarm: StateFlow<Boolean> = _showNextAlarm
    val searchContacts: StateFlow<Boolean> = _searchContacts
    val searchSettings: StateFlow<Boolean> = _searchSettings
    val textAlign: StateFlow<HomeTextAlign> = _textAlign
    val clockStyle: StateFlow<ClockStyle> = _clockStyle
    val clockFormatMode: StateFlow<Int> = _clockFormatMode
    val maxFavorites: StateFlow<Int> = _maxFavorites

    private val _stepGoal = MutableStateFlow(prefs.getInt(KEY_STEP_GOAL, 8000).coerceIn(1000, 30000))
    /** Daily step goal for the steps sheet. */
    val stepGoal: StateFlow<Int> = _stepGoal

    fun setStepGoal(goal: Int) {
        val clamped = goal.coerceIn(1000, 30000)
        _stepGoal.value = clamped
        prefs.edit().putInt(KEY_STEP_GOAL, clamped).apply()
    }
    val favorites: StateFlow<List<String>> = _favorites
    val hiddenApps: StateFlow<Set<String>> = _hiddenApps
    val renamedApps: StateFlow<Map<String, String>> = _renamedApps
    val customAppIcons: StateFlow<Map<String, String>> = _customAppIcons
    val showHomeIcons: StateFlow<Boolean> = _showHomeIcons
    val showDrawerIcons: StateFlow<Boolean> = _showDrawerIcons
    val iconPackPackage: StateFlow<String> = _iconPackPackage
    val autoKeyboardDrawer: StateFlow<Boolean> = _autoKeyboardDrawer
    val showWeather: StateFlow<Boolean> = _showWeather
    val weatherUseFahrenheit: StateFlow<Boolean> = _weatherUseFahrenheit
    val weatherUseGps: StateFlow<Boolean> = _weatherUseGps
    val weatherCityName: StateFlow<String> = _weatherCityName
    val weatherLat: StateFlow<Double> = _weatherLat
    val weatherLon: StateFlow<Double> = _weatherLon
    val weatherRefreshMinutes: StateFlow<Int> = _weatherRefreshMinutes
    val showCalendarEvent: StateFlow<Boolean> = _showCalendarEvent
    val showMusicControls: StateFlow<Boolean> = _showMusicControls
    val showNotificationBadges: StateFlow<Boolean> = _showNotificationBadges
    val showNotificationPreview: StateFlow<Boolean> = _showNotificationPreview
    val notificationPreviewApps: StateFlow<Set<String>> = _notificationPreviewApps
    val widgetPosition: StateFlow<WidgetPosition> = _widgetPosition
    val stackWidgets: StateFlow<Boolean> = _stackWidgets
    val replaceClockWithWidget: StateFlow<Boolean> = _replaceClockWithWidget
    val widgetFillScreen: StateFlow<Boolean> = _widgetFillScreen
    val showHomeAlphabetWave: StateFlow<Boolean> = _showHomeAlphabetWave
    val hideStatusBar: StateFlow<Boolean> = _hideStatusBar
    val homeButtonStyle: StateFlow<HomeButtonStyle> = _homeButtonStyle
    val openAnimation: StateFlow<OpenAnimation> = _openAnimation
    /** Which app the Scan barcode / QR action opens: "" = Auto (see BarcodeScanner). Not backed up: it is per phone. */
    val scannerTarget: StateFlow<String> = _scannerTarget
    val closeAnimation: StateFlow<CloseAnimation> = _closeAnimation
    val homeButtonIcon: StateFlow<HomeButtonIcon> = _homeButtonIcon
    val iconThemeStyle: StateFlow<IconThemeStyle> = _iconThemeStyle
    val monochromeAppIcons: StateFlow<Boolean> = _monochromeAppIcons
    val iconShape: StateFlow<IconShape> = _iconShape
    val iconSizeDp: StateFlow<Int> = _iconSizeDp
    val headerPosition: StateFlow<HomeHeaderPosition> = _headerPosition
    val weatherColorIcon: StateFlow<Boolean> = _weatherColorIcon
    val showBatteryInfo: StateFlow<Boolean> = _showBatteryInfo
    val showStepsInfo: StateFlow<Boolean> = _showStepsInfo
    val statusOrder: StateFlow<List<StatusItemType>> = _statusOrder
    val batteryDisplayMode: StateFlow<BatteryDisplayMode> = _batteryDisplayMode
    val statusIconTheme: StateFlow<StatusIconTheme> = _statusIconTheme
    val weatherIconPreset: StateFlow<WeatherIconPreset> = _weatherIconPreset
    val batteryIconPreset: StateFlow<BatteryIconPreset> = _batteryIconPreset
    val stepsIconPreset: StateFlow<StepsIconPreset> = _stepsIconPreset
    val folders: StateFlow<List<HomeFolder>> = _folders
    val onboardingDone: StateFlow<Boolean> = _onboardingDone
    val widgets: StateFlow<List<WidgetEntry>> = _widgets
    val gestures: StateFlow<Map<GestureTrigger, GestureBinding>> = _gestures

    init {
        migrateGestureDefaultsV2()
        migrateUiDefaultsV3()
    }

    private fun migrateGestureDefaultsV2() {
        if (prefs.getBoolean(KEY_GESTURES_V2_MIGRATED, false)) return
        val next = _gestures.value.toMutableMap()
        var changed = false
        if (next[GestureTrigger.SWIPE_UP]?.action == GestureActionType.APP_DRAWER) {
            next[GestureTrigger.SWIPE_UP] = GestureBinding(GestureActionType.SEARCH)
            changed = true
        }
        if (next[GestureTrigger.SWIPE_LEFT]?.action == GestureActionType.NONE) {
            next[GestureTrigger.SWIPE_LEFT] = GestureBinding(GestureActionType.APP_DRAWER)
            changed = true
        }
        if (next[GestureTrigger.LONG_PRESS]?.action == GestureActionType.SETTINGS) {
            next[GestureTrigger.LONG_PRESS] = GestureBinding(GestureActionType.HOME_MENU)
            changed = true
        }
        if (changed) {
            _gestures.value = next
            writeGestures(next)
        }
        prefs.edit().putBoolean(KEY_GESTURES_V2_MIGRATED, true).apply()
    }

    private fun migrateUiDefaultsV3() {
        if (prefs.getBoolean(KEY_UI_V3_MIGRATED, false)) return
        if (_homeButtonIcon.value == HomeButtonIcon.MATCH_ACTION || _homeButtonIcon.value == HomeButtonIcon.SEARCH) {
            setHomeButtonIcon(HomeButtonIcon.VEGA_STAR)
        }
        prefs.edit().putBoolean(KEY_UI_V3_MIGRATED, true).apply()
    }

    var favoritesInitialized: Boolean
        get() = prefs.getBoolean(KEY_FAVORITES_INIT, false)
        set(value) { prefs.edit().putBoolean(KEY_FAVORITES_INIT, value).apply() }

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
        prefs.edit().putInt(KEY_THEME_MODE, mode.code).apply()
    }

    fun setDynamicColor(enabled: Boolean) {
        _dynamicColor.value = enabled
        prefs.edit().putBoolean(KEY_DYNAMIC_COLOR, enabled).apply()
    }

    fun setSeedColor(color: Int) {
        _seedColor.value = color
        _dynamicColor.value = false
        prefs.edit().putInt(KEY_SEED_COLOR, color).putBoolean(KEY_DYNAMIC_COLOR, false).apply()
    }

    private val _monochromeMenus = MutableStateFlow(prefs.getBoolean(KEY_MONO_MENUS, false))
    /** Settings and pop-up menus in greys; Home (clock, status icons) keeps the accent colour. */
    val monochromeMenus: StateFlow<Boolean> = _monochromeMenus

    fun setMonochromeMenus(enabled: Boolean) {
        _monochromeMenus.value = enabled
        prefs.edit().putBoolean(KEY_MONO_MENUS, enabled).apply()
    }

    private val _sheetGlass = MutableStateFlow(prefs.getBoolean(KEY_SHEET_GLASS, false))
    /** Sheet background: false = Solid (dark sheets), true = Glass (frosted, Home blurred behind). */
    val sheetGlass: StateFlow<Boolean> = _sheetGlass
    fun setSheetGlass(enabled: Boolean) {
        _sheetGlass.value = enabled
        prefs.edit().putBoolean(KEY_SHEET_GLASS, enabled).apply()
    }

    private val _rainAlert = MutableStateFlow(prefs.getBoolean(KEY_RAIN_ALERT, true))
    /** "Rain in about 40 min" under the clock when the hourly forecast has rain coming. */
    val rainAlert: StateFlow<Boolean> = _rainAlert
    fun setRainAlert(enabled: Boolean) {
        _rainAlert.value = enabled
        prefs.edit().putBoolean(KEY_RAIN_ALERT, enabled).apply()
    }

    private val _holidayHeadsUp = MutableStateFlow(prefs.getBoolean(KEY_HOLIDAY_HEADS_UP, true))
    /** "Tomorrow: Christmas" under the clock, from the phone's holiday calendars. */
    val holidayHeadsUp: StateFlow<Boolean> = _holidayHeadsUp
    fun setHolidayHeadsUp(enabled: Boolean) {
        _holidayHeadsUp.value = enabled
        prefs.edit().putBoolean(KEY_HOLIDAY_HEADS_UP, enabled).apply()
    }

    private val _stepGoalRing = MutableStateFlow(prefs.getBoolean(KEY_STEP_GOAL_RING, true))
    /** A ring around the Home steps icon that fills towards the daily goal. */
    val stepGoalRing: StateFlow<Boolean> = _stepGoalRing
    fun setStepGoalRing(enabled: Boolean) {
        _stepGoalRing.value = enabled
        prefs.edit().putBoolean(KEY_STEP_GOAL_RING, enabled).apply()
    }

    private val _lockHiddenApps = MutableStateFlow(prefs.getBoolean(KEY_LOCK_HIDDEN_APPS, false))
    /** Ask for fingerprint, face or the screen lock before showing the hidden-apps list. */
    val lockHiddenApps: StateFlow<Boolean> = _lockHiddenApps
    fun setLockHiddenApps(enabled: Boolean) {
        _lockHiddenApps.value = enabled
        prefs.edit().putBoolean(KEY_LOCK_HIDDEN_APPS, enabled).apply()
    }

    private val _autoUpdateCheck = MutableStateFlow(prefs.getBoolean(KEY_AUTO_UPDATE_CHECK, true))
    /** Look for a new version once a day and put a dot on Settings when there is one. */
    val autoUpdateCheck: StateFlow<Boolean> = _autoUpdateCheck
    fun setAutoUpdateCheck(enabled: Boolean) {
        _autoUpdateCheck.value = enabled
        prefs.edit().putBoolean(KEY_AUTO_UPDATE_CHECK, enabled).apply()
    }

    private val _chargeLimit = MutableStateFlow(prefs.getInt(KEY_CHARGE_LIMIT, 0).let { if (it == 80 || it == 90) it else 0 })
    /** 0 = off; 80 or 90 = remind to unplug at that level while charging. */
    val chargeLimit: StateFlow<Int> = _chargeLimit
    fun setChargeLimit(percent: Int) {
        val v = if (percent == 80 || percent == 90) percent else 0
        _chargeLimit.value = v
        prefs.edit().putInt(KEY_CHARGE_LIMIT, v).apply()
    }

    private val _chargeHeatWarning = MutableStateFlow(prefs.getBoolean(KEY_CHARGE_HEAT_WARNING, false))
    /** Warn when the battery runs hot while charging. */
    val chargeHeatWarning: StateFlow<Boolean> = _chargeHeatWarning
    fun setChargeHeatWarning(enabled: Boolean) {
        _chargeHeatWarning.value = enabled
        prefs.edit().putBoolean(KEY_CHARGE_HEAT_WARNING, enabled).apply()
    }

    private val _autoBackupUri = MutableStateFlow(prefs.getString(KEY_AUTO_BACKUP_URI, null))
    /** Folder (a SAF tree URI) for the weekly settings backup; null = off. */
    val autoBackupUri: StateFlow<String?> = _autoBackupUri
    fun setAutoBackupUri(uri: String?) {
        _autoBackupUri.value = uri
        prefs.edit().apply { if (uri == null) remove(KEY_AUTO_BACKUP_URI) else putString(KEY_AUTO_BACKUP_URI, uri) }.apply()
    }

    private val _lastAutoBackupMs = MutableStateFlow(prefs.getLong(KEY_LAST_AUTO_BACKUP, 0L))
    val lastAutoBackupMs: StateFlow<Long> = _lastAutoBackupMs
    fun setLastAutoBackupMs(ms: Long) {
        _lastAutoBackupMs.value = ms
        prefs.edit().putLong(KEY_LAST_AUTO_BACKUP, ms).apply()
    }

    fun setPureBlack(enabled: Boolean) {
        _pureBlack.value = enabled
        prefs.edit().putBoolean(KEY_PURE_BLACK, enabled).apply()
    }

    fun setShowWallpaper(enabled: Boolean) {
        _showWallpaper.value = enabled
        prefs.edit().putBoolean(KEY_SHOW_WALLPAPER, enabled).apply()
    }

    fun setWallpaperScrimAlpha(alpha: Float) {
        val clamped = alpha.coerceIn(0f, 0.9f)
        _wallpaperScrimAlpha.value = clamped
        prefs.edit().putFloat(KEY_SCRIM_ALPHA, clamped).apply()
    }

    fun setFontFamily(family: AppFontFamily) {
        _fontFamily.value = family
        prefs.edit().putInt(KEY_FONT_FAMILY, family.code).apply()
    }

    fun setTextSize(scale: TextSizeScale) {
        _textSize.value = scale
        _fontScale.value = scale.multiplier
        prefs.edit()
            .putInt(KEY_TEXT_SIZE, scale.code)
            .putFloat(KEY_FONT_SCALE, scale.multiplier)
            .apply()
    }

    fun setFontScale(scale: Float) {
        val clamped = scale.coerceIn(MIN_FONT_SCALE, MAX_FONT_SCALE)
        _fontScale.value = clamped
        val nearest = TextSizeScale.entries.minByOrNull { kotlin.math.abs(it.multiplier - clamped) } ?: TextSizeScale.MEDIUM
        _textSize.value = nearest
        prefs.edit()
            .putFloat(KEY_FONT_SCALE, clamped)
            .putInt(KEY_TEXT_SIZE, nearest.code)
            .apply()
    }

    fun setClockScale(scale: Float) {
        val clamped = scale.coerceIn(0.70f, 1.80f)
        _clockScale.value = clamped
        prefs.edit().putFloat(KEY_CLOCK_SCALE, clamped).apply()
    }

    fun setDrawerFontScale(scale: Float) {
        val clamped = scale.coerceIn(MIN_FONT_SCALE, MAX_FONT_SCALE)
        _drawerFontScale.value = clamped
        prefs.edit().putFloat(KEY_DRAWER_FONT_SCALE, clamped).apply()
    }

    fun setWeatherScale(scale: Float) {
        val clamped = scale.coerceIn(MIN_STATUS_SCALE, MAX_STATUS_SCALE)
        _weatherScale.value = clamped
        prefs.edit().putFloat(KEY_WEATHER_SCALE, clamped).apply()
    }

    fun setBatteryScale(scale: Float) {
        val clamped = scale.coerceIn(MIN_STATUS_SCALE, MAX_STATUS_SCALE)
        _batteryScale.value = clamped
        prefs.edit().putFloat(KEY_BATTERY_SCALE, clamped).apply()
    }

    fun setStepsScale(scale: Float) {
        val clamped = scale.coerceIn(MIN_STATUS_SCALE, MAX_STATUS_SCALE)
        _stepsScale.value = clamped
        prefs.edit().putFloat(KEY_STEPS_SCALE, clamped).apply()
    }

    fun setMusicPillBackground(enabled: Boolean) {
        _musicPillBackground.value = enabled
        prefs.edit().putBoolean(KEY_MUSIC_PILL_BG, enabled).apply()
    }

    fun setMusicAlbumArt(enabled: Boolean) {
        _musicAlbumArt.value = enabled
        prefs.edit().putBoolean(KEY_MUSIC_ALBUM_ART, enabled).apply()
    }

    fun setExactAccentColors(enabled: Boolean) {
        _exactAccentColors.value = enabled
        prefs.edit().putBoolean(KEY_EXACT_ACCENT, enabled).apply()
    }

    fun setAutoRotate(enabled: Boolean) {
        _autoRotate.value = enabled
        prefs.edit().putBoolean(KEY_AUTO_ROTATE, enabled).apply()
    }

    fun setMarkNewApps(enabled: Boolean) {
        _markNewApps.value = enabled
        prefs.edit().putBoolean(KEY_MARK_NEW_APPS, enabled).apply()
    }

    fun setShowNextAlarm(enabled: Boolean) {
        _showNextAlarm.value = enabled
        prefs.edit().putBoolean(KEY_SHOW_NEXT_ALARM, enabled).apply()
    }

    fun setSearchContacts(enabled: Boolean) {
        _searchContacts.value = enabled
        prefs.edit().putBoolean(KEY_SEARCH_CONTACTS, enabled).apply()
    }

    fun setSearchSettings(enabled: Boolean) {
        _searchSettings.value = enabled
        prefs.edit().putBoolean(KEY_SEARCH_SETTINGS, enabled).apply()
    }

    /** versionCode whose "What's new" card was last shown (0 = never). Not part of backups. */
    var lastSeenVersionCode: Int
        get() = prefs.getInt(KEY_LAST_SEEN_VERSION, 0)
        set(value) { prefs.edit().putInt(KEY_LAST_SEEN_VERSION, value).apply() }

    fun setTextAlign(align: HomeTextAlign) {
        _textAlign.value = align
        prefs.edit().putInt(KEY_TEXT_ALIGN, align.code).apply()
    }

    fun setClockStyle(style: ClockStyle) {
        _clockStyle.value = style
        prefs.edit().putInt(KEY_CLOCK_STYLE, style.code).apply()
    }

    fun setClockFormatMode(mode: Int) {
        _clockFormatMode.value = mode
        prefs.edit().putInt(KEY_CLOCK_FORMAT, mode).apply()
    }

    fun setMaxFavorites(count: Int) {
        val clamped = count.coerceIn(1, 12)
        _maxFavorites.value = clamped
        prefs.edit().putInt(KEY_MAX_FAVORITES, clamped).apply()
    }

    fun setFavorites(list: List<String>) {
        val clean = list.distinct()
        _favorites.value = clean
        writeStringList(KEY_FAVORITES, clean)
    }

    fun toggleFavorite(componentKey: String) {
        val current = _favorites.value.toMutableList()
        if (current.contains(componentKey)) {
            current.remove(componentKey)
        } else {
            current.add(componentKey)
        }
        setFavorites(current)
    }

    fun moveFavorite(fromIndex: Int, toIndex: Int) {
        val current = _favorites.value.toMutableList()
        if (fromIndex !in current.indices || toIndex !in current.indices) return
        val item = current.removeAt(fromIndex)
        current.add(toIndex, item)
        setFavorites(current)
    }

    fun moveFavoriteByKey(keyOrToken: String, delta: Int) {
        val idx = _favorites.value.indexOf(keyOrToken)
        if (idx < 0) return
        val target = (idx + delta).coerceIn(0, _favorites.value.lastIndex)
        if (target != idx) moveFavorite(idx, target)
    }

    fun setAppHidden(componentKey: String, hidden: Boolean) {
        val next = _hiddenApps.value.toMutableSet()
        if (hidden) {
            next.add(componentKey)
            if (_favorites.value.contains(componentKey)) {
                setFavorites(_favorites.value - componentKey)
            }
        } else {
            next.remove(componentKey)
        }
        _hiddenApps.value = next
        writeStringSet(KEY_HIDDEN_APPS, next)
    }

    fun renameApp(componentKey: String, customLabel: String?) {
        val next = _renamedApps.value.toMutableMap()
        val trimmed = customLabel?.trim().orEmpty()
        if (trimmed.isEmpty()) {
            next.remove(componentKey)
        } else {
            next[componentKey] = trimmed
        }
        _renamedApps.value = next
        writeStringMap(KEY_RENAMED_APPS, next)
    }

    fun setCustomAppIcon(componentKey: String, iconSpec: String?) {
        val next = _customAppIcons.value.toMutableMap()
        val trimmed = iconSpec?.trim().orEmpty()
        if (trimmed.isEmpty()) {
            next.remove(componentKey)
        } else {
            next[componentKey] = trimmed
        }
        _customAppIcons.value = next
        writeStringMap(KEY_CUSTOM_APP_ICONS, next)
    }

    fun setShowHomeIcons(show: Boolean) {
        _showHomeIcons.value = show
        prefs.edit().putBoolean(KEY_SHOW_HOME_ICONS, show).apply()
    }

    fun setShowDrawerIcons(show: Boolean) {
        _showDrawerIcons.value = show
        prefs.edit().putBoolean(KEY_SHOW_DRAWER_ICONS, show).apply()
    }

    fun setIconPackPackage(pkg: String) {
        _iconPackPackage.value = pkg
        prefs.edit().putString(KEY_ICON_PACK, pkg).apply()
    }

    fun setAutoKeyboardDrawer(enabled: Boolean) {
        _autoKeyboardDrawer.value = enabled
        prefs.edit().putBoolean(KEY_AUTO_KEYBOARD, enabled).apply()
    }

    fun setShowWeather(enabled: Boolean) {
        _showWeather.value = enabled
        prefs.edit().putBoolean(KEY_SHOW_WEATHER, enabled).apply()
    }

    fun setWeatherUseFahrenheit(useFahrenheit: Boolean) {
        _weatherUseFahrenheit.value = useFahrenheit
        prefs.edit().putBoolean(KEY_WEATHER_FAHRENHEIT, useFahrenheit).apply()
    }

    fun setWeatherUseGps(useGps: Boolean) {
        _weatherUseGps.value = useGps
        prefs.edit().putBoolean(KEY_WEATHER_GPS, useGps).apply()
    }

    fun setWeatherLocation(cityName: String, lat: Double, lon: Double) {
        _weatherCityName.value = cityName
        _weatherLat.value = lat
        _weatherLon.value = lon
        prefs.edit()
            .putString(KEY_WEATHER_CITY, cityName)
            .putLong(KEY_WEATHER_LAT, lat.toBits())
            .putLong(KEY_WEATHER_LON, lon.toBits())
            .apply()
    }

    fun setWeatherRefreshMinutes(minutes: Int) {
        val valid = if (minutes >= 60) 60 else 30
        _weatherRefreshMinutes.value = valid
        prefs.edit().putInt(KEY_WEATHER_INTERVAL, valid).apply()
    }

    fun setShowCalendarEvent(enabled: Boolean) {
        _showCalendarEvent.value = enabled
        prefs.edit().putBoolean(KEY_SHOW_CALENDAR, enabled).apply()
    }

    fun setShowMusicControls(enabled: Boolean) {
        _showMusicControls.value = enabled
        prefs.edit().putBoolean(KEY_SHOW_MUSIC, enabled).apply()
    }

    fun setShowNotificationBadges(enabled: Boolean) {
        _showNotificationBadges.value = enabled
        prefs.edit().putBoolean(KEY_NOTIF_BADGES, enabled).apply()
    }

    fun setShowNotificationPreview(enabled: Boolean) {
        _showNotificationPreview.value = enabled
        prefs.edit().putBoolean(KEY_NOTIF_PREVIEW, enabled).apply()
    }

    fun toggleNotificationPreviewApp(packageName: String) {
        val next = _notificationPreviewApps.value.toMutableSet()
        if (!next.add(packageName)) next.remove(packageName)
        _notificationPreviewApps.value = next
        writeStringSet(KEY_NOTIF_PREVIEW_APPS, next)
    }

    fun setWidgetPosition(pos: WidgetPosition) {
        _widgetPosition.value = pos
        prefs.edit().putInt(KEY_WIDGET_POS, pos.code).apply()
        val updated = _widgets.value.map { it.copy(position = pos) }
        if (updated != _widgets.value) {
            _widgets.value = updated
            writeWidgets(updated)
        }
    }

    fun setStackWidgets(enabled: Boolean) {
        _stackWidgets.value = enabled
        prefs.edit().putBoolean(KEY_STACK_WIDGETS, enabled).apply()
    }

    fun setReplaceClockWithWidget(enabled: Boolean) {
        _replaceClockWithWidget.value = enabled
        prefs.edit().putBoolean(KEY_REPLACE_CLOCK_WIDGET, enabled).apply()
    }

    fun setWidgetFillScreen(enabled: Boolean) {
        _widgetFillScreen.value = enabled
        prefs.edit().putBoolean(KEY_WIDGET_FILL_SCREEN, enabled).apply()
        val updated = _widgets.value.map { it.copy(fillScreen = enabled) }
        if (updated != _widgets.value) {
            _widgets.value = updated
            writeWidgets(updated)
        }
    }

    fun setWidgetEntryPosition(appWidgetId: Int, position: WidgetPosition) {
        val next = _widgets.value.map {
            if (it.appWidgetId == appWidgetId) it.copy(position = position) else it
        }
        _widgets.value = next
        writeWidgets(next)
    }

    fun setWidgetEntryFillScreen(appWidgetId: Int, fillScreen: Boolean) {
        val next = _widgets.value.map {
            if (it.appWidgetId == appWidgetId) it.copy(fillScreen = fillScreen) else it
        }
        _widgets.value = next
        writeWidgets(next)
    }

    fun setShowHomeAlphabetWave(enabled: Boolean) {
        _showHomeAlphabetWave.value = enabled
        prefs.edit().putBoolean(KEY_HOME_WAVE, enabled).apply()
    }

    fun setHideStatusBar(hide: Boolean) {
        _hideStatusBar.value = hide
        prefs.edit().putBoolean(KEY_HIDE_STATUS_BAR, hide).apply()
    }

    fun setScannerTarget(key: String) {
        _scannerTarget.value = key
        prefs.edit().putString(KEY_SCANNER_TARGET, key).apply()
    }

    fun setOpenAnimation(value: OpenAnimation) {
        _openAnimation.value = value
        prefs.edit().putInt(KEY_OPEN_ANIMATION, value.code).apply()
    }

    fun setCloseAnimation(value: CloseAnimation) {
        _closeAnimation.value = value
        prefs.edit().putInt(KEY_CLOSE_ANIMATION, value.code).apply()
    }

    fun setHomeButtonStyle(style: HomeButtonStyle) {
        _homeButtonStyle.value = style
        prefs.edit().putInt(KEY_HOME_BUTTON_STYLE, style.code).apply()
    }

    fun setHomeButtonIcon(icon: HomeButtonIcon) {
        _homeButtonIcon.value = icon
        prefs.edit().putInt(KEY_HOME_BUTTON_ICON, icon.code).apply()
    }

    fun setIconThemeStyle(style: IconThemeStyle) {
        _iconThemeStyle.value = style
        val isThemed = style != IconThemeStyle.ORIGINAL
        _monochromeAppIcons.value = isThemed
        prefs.edit()
            .putInt(KEY_ICON_THEME_STYLE, style.code)
            .putBoolean(KEY_MONO_APP_ICONS, isThemed)
            .apply()
    }

    fun setMonochromeAppIcons(enabled: Boolean) {
        setIconThemeStyle(if (enabled) IconThemeStyle.PASTEL else IconThemeStyle.ORIGINAL)
    }

    fun setIconShape(shape: IconShape) {
        _iconShape.value = shape
        prefs.edit().putInt(KEY_ICON_SHAPE, shape.code).apply()
    }

    fun setIconSizeDp(sizeDp: Int) {
        val clamped = sizeDp.coerceIn(20, 44)
        _iconSizeDp.value = clamped
        prefs.edit().putInt(KEY_ICON_SIZE_DP, clamped).apply()
    }

    fun setHeaderPosition(position: HomeHeaderPosition) {
        _headerPosition.value = position
        prefs.edit().putInt(KEY_HEADER_POS, position.code).apply()
    }

    fun setWeatherColorIcon(enabled: Boolean) {
        _weatherColorIcon.value = enabled
        prefs.edit().putBoolean(KEY_WEATHER_COLOR_ICON, enabled).apply()
    }

    fun setShowBatteryInfo(enabled: Boolean) {
        _showBatteryInfo.value = enabled
        prefs.edit().putBoolean(KEY_SHOW_BATTERY, enabled).apply()
    }

    fun setShowStepsInfo(enabled: Boolean) {
        _showStepsInfo.value = enabled
        prefs.edit().putBoolean(KEY_SHOW_STEPS, enabled).apply()
    }

    fun setStatusOrder(order: List<StatusItemType>) {
        val clean = StatusItemType.parseOrder(StatusItemType.encodeOrder(order))
        _statusOrder.value = clean
        prefs.edit().putString(KEY_STATUS_ORDER, StatusItemType.encodeOrder(clean)).apply()
    }

    fun moveStatusItem(fromIndex: Int, toIndex: Int) {
        val cur = _statusOrder.value.toMutableList()
        if (fromIndex !in cur.indices || toIndex !in cur.indices || fromIndex == toIndex) return
        val item = cur.removeAt(fromIndex)
        cur.add(toIndex, item)
        setStatusOrder(cur)
    }

    fun setBatteryDisplayMode(mode: BatteryDisplayMode) {
        _batteryDisplayMode.value = mode
        prefs.edit().putInt(KEY_BATTERY_DISPLAY_MODE, mode.code).apply()
    }

    fun setStatusIconTheme(theme: StatusIconTheme) {
        _statusIconTheme.value = theme
        _weatherIconPreset.value = theme.weather
        _batteryIconPreset.value = theme.battery
        _stepsIconPreset.value = theme.steps
        prefs.edit()
            .putInt(KEY_STATUS_ICON_THEME, theme.code)
            .putInt(KEY_WEATHER_ICON_PRESET, theme.weather.code)
            .putInt(KEY_BATTERY_ICON_PRESET, theme.battery.code)
            .putInt(KEY_STEPS_ICON_PRESET, theme.steps.code)
            .apply()
    }

    fun setWeatherIconPreset(preset: WeatherIconPreset) {
        _weatherIconPreset.value = preset
        prefs.edit().putInt(KEY_WEATHER_ICON_PRESET, preset.code).apply()
    }

    fun setBatteryIconPreset(preset: BatteryIconPreset) {
        _batteryIconPreset.value = preset
        prefs.edit().putInt(KEY_BATTERY_ICON_PRESET, preset.code).apply()
    }

    fun setStepsIconPreset(preset: StepsIconPreset) {
        _stepsIconPreset.value = preset
        prefs.edit().putInt(KEY_STEPS_ICON_PRESET, preset.code).apply()
    }

    /**
     * Today's steps from the hardware counter, which counts from 0 at every boot. Steps
     * counted before a reboot are carried, so a restart no longer wipes the day's total.
     * A reboot shows as a new boot count, or as a counter lower than the last reading.
     */
    /** The step counter's working values; kept in memory and saved to disk now and then. */
    private data class StepState(
        val date: String,
        val baseline: Int,
        val carried: Int,
        val lastTotal: Int,
        val bootCount: Int,
        /** Wall-clock time of [lastTotal]; 0 when unknown (saved by an older version). */
        val lastMs: Long = 0L
    ) {
        /** Steps counted for [date]. */
        val steps: Int get() = carried + (lastTotal - baseline).coerceAtLeast(0)
    }

    @Volatile private var stepState: StepState? = null
    @Volatile private var stepStateDirty = false
    private var lastStepSaveMs = 0L

    private fun savedStepState(): StepState? {
        val date = prefs.getString(KEY_STEP_DATE, "") ?: ""
        val baseline = prefs.getInt(KEY_STEP_BASELINE, -1)
        if (date.isEmpty() || baseline < 0) return null
        return StepState(
            date = date,
            baseline = baseline,
            carried = prefs.getInt(KEY_STEP_CARRIED, 0),
            lastTotal = prefs.getInt(KEY_STEP_LAST_TOTAL, baseline),
            bootCount = prefs.getInt(KEY_STEP_BOOT_COUNT, -1),
            lastMs = prefs.getLong(KEY_STEP_LAST_MS, 0L)
        )
    }

    /**
     * Today's steps from the phone's step counter, which counts from 0 again after every restart.
     * A restart is spotted by Android's boot count (or the counter going backwards); the steps
     * from before it are carried over. Yesterday's total goes into the step history at midnight.
     */
    @Synchronized
    fun stepsToday(dateKey: String, sensorTotal: Int, bootCount: Int): Int {
        val nowMs = System.currentTimeMillis()
        // In memory while Vega runs (always the freshest); from disk after a restart
        val loaded = stepState ?: savedStepState()
        val prev = loaded?.let { repairImpossibleDay(repairNonResettingCounter(it)) }
        // Android says the step counter restarts from 0 with the phone, but some phones (OnePlus,
        // OPPO) keep counting through a restart, and some report a small number right after one
        // before their saved total comes back. So the counter is never trusted to move by more
        // than anyone could walk since the last reading: a bigger jump (up or down) starts a new
        // baseline and only the steps walked after it count.
        val delta = if (prev != null) sensorTotal - prev.lastTotal else 0
        val wentDown = prev != null && delta < 0
        val jumped = prev != null && delta > walkableSince(prev.lastMs, nowMs)
        val sameDay = prev != null && prev.date == dateKey
        if (prev != null && !sameDay) recordStepDay(prev.date, prev.steps)
        val carry = if (prev != null && sameDay) prev.steps else 0
        val next = when {
            prev == null -> StepState(dateKey, sensorTotal, 0, sensorTotal, bootCount, nowMs)
            // Counter restarted: a small number is the steps since the restart, so count them
            wentDown -> StepState(
                dateKey, if (sensorTotal <= walkableSinceBoot()) 0 else sensorTotal,
                carry, sensorTotal, bootCount, nowMs
            )
            // Impossible jump: ignore it, keep what was counted
            jumped -> StepState(dateKey, sensorTotal, carry, sensorTotal, bootCount, nowMs)
            !sameDay -> StepState(dateKey, sensorTotal, 0, sensorTotal, bootCount, nowMs)
            else -> prev.copy(
                baseline = minOf(prev.baseline, sensorTotal),
                lastTotal = sensorTotal,
                bootCount = if (bootCount >= 0) bootCount else prev.bootCount,
                lastMs = nowMs
            )
        }
        val rebooted = wentDown || jumped
        stepState = next
        stepStateDirty = true
        trackHourlySteps(next, newDay = prev != null && prev.date != next.date, nowMs = System.currentTimeMillis())
        // Writing on every step would keep the disk busy (and make Android wait for those
        // writes whenever Vega goes to the background), so save real changes at once, then at
        // most every 40 steps or 2 minutes. flushSteps() saves the rest at screen-off and shutdown.
        val now = nowMs
        val structural = prev == null || prev != loaded || prev.date != next.date || rebooted || prev.baseline != next.baseline
        val savedTotal = prefs.getInt(KEY_STEP_LAST_TOTAL, -1)
        if (structural || savedTotal < 0 || sensorTotal - savedTotal >= 40 || now - lastStepSaveMs > 120_000L) {
            writeStepState(next, sync = false)
        }
        return next.steps
    }

    /**
     * v0.23–v0.26 treated every restart as a counter reset (baseline 0). On phones whose counter
     * keeps its running total that added the whole total (tens of thousands) to today. Such a
     * state shows a counter far above anything walkable since the phone started: drop it back to
     * the steps carried from before the restart.
     */
    private fun repairNonResettingCounter(s: StepState): StepState {
        // Also with nothing carried: a new day that began after a restart got baseline 0 as well
        if (s.baseline != 0) return s
        val minutesSinceBoot = android.os.SystemClock.elapsedRealtime() / 60_000L
        // Nobody walks more than 40,000 steps between a restart and the end of that day
        val mostWalkable = minOf(minutesSinceBoot * MAX_STEPS_PER_MINUTE, 40_000L) + 500
        return if (s.lastTotal > mostWalkable) s.copy(baseline = s.lastTotal) else s
    }

    /** Most steps anyone could walk between [fromMs] and [nowMs] (generous: 150 a minute). */
    private fun walkableSince(fromMs: Long, nowMs: Long): Int {
        val minutes = if (fromMs in 1..nowMs) (nowMs - fromMs) / 60_000L
        else {
            // Time of the last reading unknown (older version saved it): since midnight
            val cal = java.util.Calendar.getInstance()
            cal.get(java.util.Calendar.HOUR_OF_DAY) * 60L + cal.get(java.util.Calendar.MINUTE)
        }
        return (minutes * MAX_STEPS_PER_MINUTE + 300L).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    }

    private fun walkableSinceBoot(): Int {
        val minutes = android.os.SystemClock.elapsedRealtime() / 60_000L
        return (minOf(minutes * MAX_STEPS_PER_MINUTE, 40_000L) + 500L).toInt()
    }

    /**
     * Repairs a day that already holds an impossible jump (v0.27.3 and earlier added the
     * phone counter's whole total when it dropped and came back). No hour can hold more than
     * [MAX_STEPS_PER_HOUR] steps: such hours (and the hours beside them) are dropped and the
     * day's total is rebuilt from the others. A day over [MAX_STEPS_PER_DAY] with no hourly record starts again from 0.
     */
    private fun repairImpossibleDay(s: StepState): StepState {
        loadHours()
        val hasHours = hourDate == s.date
        val badHour = hasHours && hourSteps.any { it > MAX_STEPS_PER_HOUR }
        if (!badHour && s.steps <= MAX_STEPS_PER_DAY) return s
        val kept = if (hasHours) {
            // A jump is shared over the hours its gap covered, so the hours either side of an
            // impossible one hold slices of it too: drop those as well
            val bad = hourSteps.indices.filter { hourSteps[it] > MAX_STEPS_PER_HOUR }
            for (h in bad) for (n in (h - 1)..(h + 1)) if (n in hourSteps.indices) hourSteps[n] = 0
            hourSteps.sum().coerceAtMost(s.steps)
        } else 0
        val fixed = s.copy(baseline = s.lastTotal, carried = kept)
        if (hasHours) hourLastSteps = fixed.steps
        stepState = fixed
        writeStepState(fixed, sync = false)
        return fixed
    }

    /** Starts today's count again from 0 (the steps sheet's "Reset today's count"). */
    @Synchronized
    fun resetStepsToday() {
        val s = stepState ?: savedStepState() ?: return
        val reset = s.copy(baseline = s.lastTotal, carried = 0)
        stepState = reset
        writeStepState(reset, sync = false)
        loadHours()
        if (hourDate == reset.date) {
            hourSteps = IntArray(24)
            hourLastSteps = 0
            hourLastMs = System.currentTimeMillis()
        }
    }

    /** Saves the step counter now (screen off, shutdown, Vega going to the background). */
    fun flushSteps(sync: Boolean = false) {
        val s = stepState ?: return
        if (stepStateDirty) writeStepState(s, sync)
    }

    // ---- Today's steps by hour ----
    // The counter only gives a running total, so each new reading's steps go to the hours since
    // the reading before it: to the current hour while Vega is open, and spread evenly over the
    // hours in between after Vega was away for a while.
    private var hourDate: String = ""
    private var hourSteps = IntArray(24)
    private var hourLastSteps = 0
    private var hourLastMs = 0L
    private var hoursLoaded = false

    private fun loadHours() {
        if (hoursLoaded) return
        hoursLoaded = true
        val raw = prefs.getString(KEY_STEP_HOURS, "") ?: ""
        val parts = raw.split(';')
        if (parts.size != 4) return
        val counts = parts[3].split(',').mapNotNull { it.toIntOrNull() }
        if (counts.size != 24) return
        hourDate = parts[0]
        hourLastSteps = parts[1].toIntOrNull() ?: 0
        hourLastMs = parts[2].toLongOrNull() ?: 0L
        hourSteps = counts.toIntArray()
    }

    private fun hoursString(): String =
        "$hourDate;$hourLastSteps;$hourLastMs;${hourSteps.joinToString(",")}"

    @Synchronized
    private fun trackHourlySteps(s: StepState, newDay: Boolean, nowMs: Long) {
        loadHours()
        val cal = java.util.Calendar.getInstance().apply { timeInMillis = nowMs }
        val dayStart = (cal.clone() as java.util.Calendar).apply {
            set(java.util.Calendar.HOUR_OF_DAY, 0); set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0); set(java.util.Calendar.MILLISECOND, 0)
        }.timeInMillis
        if (hourDate != s.date) {
            val fromMidnight = newDay && hourDate.isNotEmpty()
            hourDate = s.date
            hourSteps = IntArray(24)
            // A new day: its steps so far were walked since midnight. First run: unknown, start now.
            hourLastSteps = if (fromMidnight) 0 else s.steps
            hourLastMs = if (fromMidnight) dayStart else nowMs
        }
        val delta = s.steps - hourLastSteps
        if (delta < 0) {
            hourLastSteps = s.steps
            hourLastMs = nowMs
            return
        }
        if (delta > 0) {
            val from = maxOf(hourLastMs, dayStart).coerceAtMost(nowMs)
            val nowHour = ((nowMs - dayStart) / 3_600_000L).toInt().coerceIn(0, 23)
            if (nowMs - from < 60_000L) {
                hourSteps[nowHour] += delta
            } else {
                // Share the steps by how much of each hour the gap covers
                val span = (nowMs - from).toDouble()
                var given = 0
                val firstHour = ((from - dayStart) / 3_600_000L).toInt().coerceIn(0, 23)
                for (h in firstHour..nowHour) {
                    val hStart = dayStart + h * 3_600_000L
                    val overlap = minOf(nowMs, hStart + 3_600_000L) - maxOf(from, hStart)
                    if (overlap <= 0) continue
                    val part = if (h == nowHour) delta - given else (delta * (overlap / span)).toInt()
                    hourSteps[h] += part
                    given += part
                }
            }
        }
        hourLastSteps = s.steps
        hourLastMs = nowMs
    }

    /** Today's steps per hour (24 values, 0 = midnight to 1 am); all zeros before Vega saw a step today. */
    @Synchronized
    fun stepsByHour(dateKey: String): IntArray {
        loadHours()
        return if (hourDate == dateKey) hourSteps.copyOf() else IntArray(24)
    }

    private fun writeStepState(s: StepState, sync: Boolean) {
        lastStepSaveMs = System.currentTimeMillis()
        stepStateDirty = false
        val e = prefs.edit()
            .putString(KEY_STEP_DATE, s.date)
            .putInt(KEY_STEP_BASELINE, s.baseline)
            .putInt(KEY_STEP_CARRIED, s.carried)
            .putInt(KEY_STEP_LAST_TOTAL, s.lastTotal)
            .putInt(KEY_STEP_BOOT_COUNT, s.bootCount)
            .putLong(KEY_STEP_LAST_MS, s.lastMs)
        synchronized(this) { if (hoursLoaded && hourDate.isNotEmpty()) e.putString(KEY_STEP_HOURS, hoursString()) }
        if (sync) e.commit() else e.apply()
    }

    /** Daily step totals, "yyyy-MM-dd" → steps, oldest first (up to about 13 months). */
    fun stepHistory(): Map<String, Int> {
        val raw = prefs.getString(KEY_STEP_HISTORY, "") ?: ""
        if (raw.isBlank()) return emptyMap()
        return raw.split(',').mapNotNull { item ->
            val i = item.indexOf(':')
            if (i <= 0) null else item.substring(0, i) to (item.substring(i + 1).toIntOrNull() ?: return@mapNotNull null)
        }.toMap().toSortedMap()
    }

    private fun recordStepDay(dateKey: String, steps: Int) {
        if (steps <= 0 || steps > MAX_STEPS_PER_DAY) return
        val map = stepHistory().toMutableMap()
        map[dateKey] = maxOf(map[dateKey] ?: 0, steps)
        val kept = map.toSortedMap().entries.toList().takeLast(STEP_HISTORY_DAYS)
        prefs.edit().putString(KEY_STEP_HISTORY, kept.joinToString(",") { "${it.key}:${it.value}" }).apply()
    }

    /** Today's steps as last saved (for previews that do not listen to the sensor). */
    fun lastKnownStepsToday(dateKey: String): Int {
        stepState?.let { return if (it.date == dateKey) it.steps else 0 }
        if (prefs.getString(KEY_STEP_DATE, "") != dateKey) return 0
        val baseline = prefs.getInt(KEY_STEP_BASELINE, -1)
        val last = prefs.getInt(KEY_STEP_LAST_TOTAL, -1)
        if (baseline < 0 || last < baseline) return prefs.getInt(KEY_STEP_CARRIED, 0)
        return prefs.getInt(KEY_STEP_CARRIED, 0) + (last - baseline)
    }

    fun createFolder(
        name: String,
        initialAppKeys: List<String> = emptyList(),
        pinToHome: Boolean = true
    ): HomeFolder {
        val cleanName = name.trim().ifEmpty { "Folder" }
        val folder = HomeFolder(
            id = "f_${System.currentTimeMillis()}_${(_folders.value.size + 1)}",
            name = cleanName,
            appKeys = initialAppKeys.distinct()
        )
        val next = _folders.value + folder
        _folders.value = next
        writeFolders(next)
        if (pinToHome) {
            setFavorites(_favorites.value + folder.favoriteToken)
        }
        return folder
    }

    fun updateFolder(updated: HomeFolder) {
        val clean = updated.copy(
            name = updated.name.trim().ifEmpty { "Folder" },
            appKeys = updated.appKeys.distinct(),
            shortcuts = updated.shortcuts.distinctBy { "${it.packageName}:${it.shortcutId}:${it.userSerialNumber}" },
            gridColumns = updated.gridColumns.coerceIn(2, 5)
        )
        val next = _folders.value.map { if (it.id == clean.id) clean else it }
        _folders.value = next
        writeFolders(next)
    }

    fun addAppToFolder(folderId: String, componentKey: String) {
        val existing = _folders.value.firstOrNull { it.id == folderId } ?: return
        if (existing.appKeys.contains(componentKey)) return
        updateFolder(existing.copy(appKeys = existing.appKeys + componentKey))
    }

    fun deleteFolder(folderId: String) {
        val token = HomeFolder.FOLDER_PREFIX + folderId
        val nextFolders = _folders.value.filterNot { it.id == folderId }
        _folders.value = nextFolders
        writeFolders(nextFolders)
        if (_favorites.value.contains(token)) {
            setFavorites(_favorites.value - token)
        }
    }

    fun setOnboardingDone(done: Boolean) {
        _onboardingDone.value = done
        prefs.edit().putBoolean(KEY_ONBOARDING_DONE, done).apply()
    }

    fun addWidget(appWidgetId: Int, heightDp: Int = 180) {
        val next = _widgets.value.filterNot { it.appWidgetId == appWidgetId } +
            WidgetEntry(
                appWidgetId = appWidgetId,
                heightDp = heightDp.coerceIn(72, 600),
                position = _widgetPosition.value,
                fillScreen = _widgetFillScreen.value
            )
        _widgets.value = next
        writeWidgets(next)
    }

    fun resizeWidget(appWidgetId: Int, heightDp: Int) {
        val next = _widgets.value.map {
            if (it.appWidgetId == appWidgetId) it.copy(heightDp = heightDp.coerceIn(72, 600)) else it
        }
        _widgets.value = next
        writeWidgets(next)
    }

    fun moveWidget(appWidgetId: Int, delta: Int) {
        val cur = _widgets.value.toMutableList()
        val idx = cur.indexOfFirst { it.appWidgetId == appWidgetId }
        if (idx < 0) return
        val target = (idx + delta).coerceIn(0, cur.lastIndex)
        if (target == idx) return
        val item = cur.removeAt(idx)
        cur.add(target, item)
        _widgets.value = cur
        writeWidgets(cur)
    }

    fun removeWidget(appWidgetId: Int) {
        val next = _widgets.value.filterNot { it.appWidgetId == appWidgetId }
        _widgets.value = next
        writeWidgets(next)
    }

    fun setGesture(trigger: GestureTrigger, binding: GestureBinding) {
        val next = _gestures.value.toMutableMap()
        next[trigger] = binding
        _gestures.value = next
        writeGestures(next)
    }

    fun removeAppReferences(packageName: String) {
        val prefix = "$packageName/"
        val nextFavs = _favorites.value.filterNot { it.startsWith(prefix) }
        if (nextFavs.size != _favorites.value.size) setFavorites(nextFavs)
        val nextIcons = _customAppIcons.value.filterKeys { !it.startsWith(prefix) }
        if (nextIcons.size != _customAppIcons.value.size) {
            _customAppIcons.value = nextIcons
            writeStringMap(KEY_CUSTOM_APP_ICONS, nextIcons)
        }
        val nextFolders = _folders.value.map { folder ->
            folder.copy(
                appKeys = folder.appKeys.filterNot { it.startsWith(prefix) },
                shortcuts = folder.shortcuts.filterNot { it.packageName == packageName }
            )
        }
        if (nextFolders != _folders.value) {
            _folders.value = nextFolders
            writeFolders(nextFolders)
        }
    }

    fun exportToJson(): String = exportSettingsToJson(
        themeMode = _themeMode.value,
        dynamicColor = _dynamicColor.value,
        seedColor = _seedColor.value,
        pureBlack = _pureBlack.value,
        showWallpaper = _showWallpaper.value,
        wallpaperScrimAlpha = _wallpaperScrimAlpha.value,
        fontFamily = _fontFamily.value,
        textSize = _textSize.value,
        fontScale = _fontScale.value,
        clockScale = _clockScale.value,
        drawerFontScale = _drawerFontScale.value,
        weatherScale = _weatherScale.value,
        batteryScale = _batteryScale.value,
        stepsScale = _stepsScale.value,
        musicPillBackground = _musicPillBackground.value,
        musicAlbumArt = _musicAlbumArt.value,
        exactAccentColors = _exactAccentColors.value,
        autoRotate = _autoRotate.value,
        markNewApps = _markNewApps.value,
        showNextAlarm = _showNextAlarm.value,
        searchContacts = _searchContacts.value,
        searchSettings = _searchSettings.value,
        textAlign = _textAlign.value,
        clockStyle = _clockStyle.value,
        clockFormatMode = _clockFormatMode.value,
        headerPosition = _headerPosition.value,
        maxFavorites = _maxFavorites.value,
        favorites = _favorites.value,
        folders = _folders.value,
        hiddenApps = _hiddenApps.value,
        renamedApps = _renamedApps.value,
        customAppIcons = _customAppIcons.value,
        showHomeIcons = _showHomeIcons.value,
        showDrawerIcons = _showDrawerIcons.value,
        monochromeAppIcons = _monochromeAppIcons.value,
        iconThemeStyle = _iconThemeStyle.value,
        iconShape = _iconShape.value,
        iconSizeDp = _iconSizeDp.value,
        iconPackPackage = _iconPackPackage.value,
        homeButtonStyle = _homeButtonStyle.value,
        openAnimation = _openAnimation.value,
        closeAnimation = _closeAnimation.value,
        homeButtonIcon = _homeButtonIcon.value,
        autoKeyboardDrawer = _autoKeyboardDrawer.value,
        showWeather = _showWeather.value,
        weatherUseFahrenheit = _weatherUseFahrenheit.value,
        weatherUseGps = _weatherUseGps.value,
        weatherCityName = _weatherCityName.value,
        weatherLat = _weatherLat.value,
        weatherLon = _weatherLon.value,
        weatherRefreshMinutes = _weatherRefreshMinutes.value,
        weatherColorIcon = _weatherColorIcon.value,
        showBatteryInfo = _showBatteryInfo.value,
        showStepsInfo = _showStepsInfo.value,
        statusOrder = _statusOrder.value,
        batteryDisplayMode = _batteryDisplayMode.value,
        statusIconTheme = _statusIconTheme.value,
        weatherIconPreset = _weatherIconPreset.value,
        batteryIconPreset = _batteryIconPreset.value,
        stepsIconPreset = _stepsIconPreset.value,
        showCalendarEvent = _showCalendarEvent.value,
        showMusicControls = _showMusicControls.value,
        showNotificationBadges = _showNotificationBadges.value,
        showNotificationPreview = _showNotificationPreview.value,
        notificationPreviewApps = _notificationPreviewApps.value,
        widgetPosition = _widgetPosition.value,
        replaceClockWithWidget = _replaceClockWithWidget.value,
        widgetFillScreen = _widgetFillScreen.value,
        gestures = _gestures.value
    )

    fun importFromJson(jsonText: String): Boolean {
        val parsed = parseSettingsFromJson(jsonText) ?: return false
        setThemeMode(parsed.themeMode)
        _dynamicColor.value = parsed.dynamicColor
        _seedColor.value = parsed.seedColor
        prefs.edit()
            .putBoolean(KEY_DYNAMIC_COLOR, parsed.dynamicColor)
            .putInt(KEY_SEED_COLOR, parsed.seedColor)
            .apply()
        setPureBlack(parsed.pureBlack)
        setShowWallpaper(parsed.showWallpaper)
        setWallpaperScrimAlpha(parsed.wallpaperScrimAlpha)
        setFontFamily(parsed.fontFamily)
        setTextSize(parsed.textSize)
        setFontScale(parsed.fontScale)
        setClockScale(parsed.clockScale)
        setDrawerFontScale(parsed.drawerFontScale)
        setWeatherScale(parsed.weatherScale)
        setBatteryScale(parsed.batteryScale)
        setStepsScale(parsed.stepsScale)
        setMusicPillBackground(parsed.musicPillBackground)
        setMusicAlbumArt(parsed.musicAlbumArt)
        setExactAccentColors(parsed.exactAccentColors)
        setAutoRotate(parsed.autoRotate)
        setMarkNewApps(parsed.markNewApps)
        setShowNextAlarm(parsed.showNextAlarm)
        setSearchContacts(parsed.searchContacts)
        setSearchSettings(parsed.searchSettings)
        setTextAlign(parsed.textAlign)
        setClockStyle(parsed.clockStyle)
        setClockFormatMode(parsed.clockFormatMode)
        setHeaderPosition(parsed.headerPosition)
        setMaxFavorites(parsed.maxFavorites)
        setFavorites(parsed.favorites)
        _folders.value = parsed.folders
        writeFolders(parsed.folders)
        favoritesInitialized = true
        _hiddenApps.value = parsed.hiddenApps
        writeStringSet(KEY_HIDDEN_APPS, parsed.hiddenApps)
        _renamedApps.value = parsed.renamedApps
        writeStringMap(KEY_RENAMED_APPS, parsed.renamedApps)
        _customAppIcons.value = parsed.customAppIcons
        writeStringMap(KEY_CUSTOM_APP_ICONS, parsed.customAppIcons)
        setShowHomeIcons(parsed.showHomeIcons)
        setShowDrawerIcons(parsed.showDrawerIcons)
        setIconThemeStyle(parsed.iconThemeStyle)
        setIconShape(parsed.iconShape)
        setIconSizeDp(parsed.iconSizeDp)
        setIconPackPackage(parsed.iconPackPackage)
        setHomeButtonStyle(parsed.homeButtonStyle)
        setOpenAnimation(parsed.openAnimation)
        setCloseAnimation(parsed.closeAnimation)
        setHomeButtonIcon(parsed.homeButtonIcon)
        setAutoKeyboardDrawer(parsed.autoKeyboardDrawer)
        setShowWeather(parsed.showWeather)
        setWeatherUseFahrenheit(parsed.weatherUseFahrenheit)
        setWeatherUseGps(parsed.weatherUseGps)
        setWeatherLocation(parsed.weatherCityName, parsed.weatherLat, parsed.weatherLon)
        setWeatherRefreshMinutes(parsed.weatherRefreshMinutes)
        setWeatherColorIcon(parsed.weatherColorIcon)
        setShowBatteryInfo(parsed.showBatteryInfo)
        setShowStepsInfo(parsed.showStepsInfo)
        setStatusOrder(parsed.statusOrder)
        setBatteryDisplayMode(parsed.batteryDisplayMode)
        setStatusIconTheme(parsed.statusIconTheme)
        setShowCalendarEvent(parsed.showCalendarEvent)
        setShowMusicControls(parsed.showMusicControls)
        setShowNotificationBadges(parsed.showNotificationBadges)
        setShowNotificationPreview(parsed.showNotificationPreview)
        _notificationPreviewApps.value = parsed.notificationPreviewApps
        writeStringSet(KEY_NOTIF_PREVIEW_APPS, parsed.notificationPreviewApps)
        setWidgetPosition(parsed.widgetPosition)
        setReplaceClockWithWidget(parsed.replaceClockWithWidget)
        setWidgetFillScreen(parsed.widgetFillScreen)
        _gestures.value = parsed.gestures
        writeGestures(parsed.gestures)
        return true
    }

    private fun readStringList(key: String): List<String> {
        val raw = prefs.getString(key, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { arr.getString(it) }
        }.getOrDefault(emptyList())
    }

    private fun writeStringList(key: String, list: List<String>) {
        val arr = JSONArray()
        list.forEach { arr.put(it) }
        prefs.edit().putString(key, arr.toString()).apply()
    }

    private fun readStringSet(key: String): Set<String> =
        prefs.getStringSet(key, emptySet())?.toSet() ?: emptySet()

    private fun writeStringSet(key: String, set: Set<String>) {
        prefs.edit().putStringSet(key, set.toSet()).apply()
    }

    private fun readStringMap(key: String): Map<String, String> {
        val raw = prefs.getString(key, null) ?: return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                obj.keys().forEach { k -> put(k, obj.getString(k)) }
            }
        }.getOrDefault(emptyMap())
    }

    private fun writeStringMap(key: String, map: Map<String, String>) {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        prefs.edit().putString(key, obj.toString()).apply()
    }

    private fun readWidgets(): List<WidgetEntry> {
        val raw = prefs.getString(KEY_WIDGETS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                val pos = if (o.has("pos")) WidgetPosition.fromCode(o.getInt("pos")) else null
                WidgetEntry(
                    appWidgetId = o.getInt("id"),
                    heightDp = o.optInt("heightDp", 180).coerceIn(72, 600),
                    position = pos,
                    fillScreen = o.optBoolean("fillScreen", false)
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun writeWidgets(list: List<WidgetEntry>) {
        val arr = JSONArray()
        list.forEach {
            val o = JSONObject()
                .put("id", it.appWidgetId)
                .put("heightDp", it.heightDp)
                .put("fillScreen", it.fillScreen)
            if (it.position != null) {
                o.put("pos", it.position.code)
            }
            arr.put(o)
        }
        prefs.edit().putString(KEY_WIDGETS, arr.toString()).apply()
    }

    private fun readGestures(): Map<GestureTrigger, GestureBinding> {
        val defaults = defaultGestures().toMutableMap()
        val raw = prefs.getString(KEY_GESTURES, null) ?: return defaults
        runCatching {
            val obj = JSONObject(raw)
            GestureTrigger.entries.forEach { trigger ->
                val entry = obj.optJSONObject(trigger.key) ?: return@forEach
                val action = GestureActionType.fromCode(entry.optString("action"))
                val appKey = entry.optString("appKey").takeIf { it.isNotBlank() }
                defaults[trigger] = GestureBinding(action, appKey)
            }
        }
        return defaults
    }

    private fun readFolders(): List<HomeFolder> {
        val raw = prefs.getString(KEY_FOLDERS, null) ?: return emptyList()
        return runCatching { parseFoldersJsonArray(JSONArray(raw)) }.getOrDefault(emptyList())
    }

    private fun writeFolders(list: List<HomeFolder>) {
        prefs.edit().putString(KEY_FOLDERS, foldersToJsonArray(list).toString()).apply()
    }

    private fun writeGestures(map: Map<GestureTrigger, GestureBinding>) {
        val obj = JSONObject()
        map.forEach { (trigger, binding) ->
            val item = JSONObject().put("action", binding.action.code)
            if (!binding.appKey.isNullOrBlank()) item.put("appKey", binding.appKey)
            obj.put(trigger.key, item)
        }
        prefs.edit().putString(KEY_GESTURES, obj.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "quick_launcher_prefs"
        const val DEFAULT_SEED_COLOR = 0xFF3F51B5.toInt()

        const val CLOCK_FORMAT_SYSTEM = 0
        const val CLOCK_FORMAT_12H = 1
        const val CLOCK_FORMAT_24H = 2

        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_DYNAMIC_COLOR = "dynamic_color"
        private const val KEY_SEED_COLOR = "seed_color"
        private const val KEY_PURE_BLACK = "pure_black"
        private const val KEY_MONO_MENUS = "monochrome_menus"
        private const val KEY_RAIN_ALERT = "rain_alert"
        private const val KEY_SHEET_GLASS = "sheet_glass"
        private const val KEY_HOLIDAY_HEADS_UP = "holiday_heads_up"
        private const val KEY_STEP_GOAL_RING = "step_goal_ring"
        private const val KEY_LOCK_HIDDEN_APPS = "lock_hidden_apps"
        private const val KEY_AUTO_UPDATE_CHECK = "auto_update_check"
        private const val KEY_CHARGE_LIMIT = "charge_limit"
        private const val KEY_CHARGE_HEAT_WARNING = "charge_heat_warning"
        private const val KEY_AUTO_BACKUP_URI = "auto_backup_uri"
        private const val KEY_LAST_AUTO_BACKUP = "last_auto_backup"
        private const val KEY_STEP_HOURS = "step_hours"
        private const val KEY_SHOW_WALLPAPER = "show_wallpaper"
        private const val KEY_SCRIM_ALPHA = "scrim_alpha"
        private const val KEY_FONT_FAMILY = "font_family"
        private const val KEY_TEXT_SIZE = "text_size"
        private const val KEY_TEXT_ALIGN = "text_align"
        private const val KEY_CLOCK_STYLE = "clock_style"
        private const val KEY_CLOCK_FORMAT = "clock_format"
        private const val KEY_HEADER_POS = "header_position"
        private const val KEY_MAX_FAVORITES = "max_favorites"
        private const val KEY_FAVORITES = "favorites"
        private const val KEY_FAVORITES_INIT = "favorites_init"
        private const val KEY_FOLDERS = "home_folders"
        private const val KEY_HIDDEN_APPS = "hidden_apps"
        private const val KEY_RENAMED_APPS = "renamed_apps"
        private const val KEY_CUSTOM_APP_ICONS = "custom_app_icons"
        private const val KEY_SHOW_ICONS = "show_icons"
        private const val KEY_SHOW_HOME_ICONS = "show_home_icons"
        private const val KEY_SHOW_DRAWER_ICONS = "show_drawer_icons"
        private const val KEY_ICON_PACK = "icon_pack"
        private const val KEY_ICON_SHAPE = "icon_shape"
        private const val KEY_ICON_SIZE_DP = "icon_size_dp"
        private const val KEY_AUTO_KEYBOARD = "auto_keyboard_drawer"
        private const val KEY_SHOW_WEATHER = "show_weather"
        private const val KEY_WEATHER_FAHRENHEIT = "weather_fahrenheit"
        private const val KEY_WEATHER_GPS = "weather_gps"
        private const val KEY_WEATHER_CITY = "weather_city"
        private const val KEY_WEATHER_LAT = "weather_lat"
        private const val KEY_WEATHER_LON = "weather_lon"
        private const val KEY_WEATHER_INTERVAL = "weather_interval"
        private const val KEY_WEATHER_COLOR_ICON = "weather_color_icon"
        private const val KEY_SHOW_BATTERY = "show_battery_info"
        private const val KEY_SHOW_STEPS = "show_steps_info"
        private const val KEY_STEP_DATE = "step_date"
        private const val KEY_STEP_BASELINE = "step_baseline"
        private const val KEY_STEP_CARRIED = "step_carried"
        private const val KEY_STEP_LAST_TOTAL = "step_last_total"
        private const val KEY_STEP_LAST_MS = "step_last_ms"
        private const val KEY_STEP_BOOT_COUNT = "step_boot_count"
        private const val KEY_STEP_HISTORY = "step_history"
        private const val KEY_STEP_GOAL = "step_goal"
        private const val MAX_STEPS_PER_MINUTE = 150L
        private const val MAX_STEPS_PER_HOUR = 15_000
        private const val MAX_STEPS_PER_DAY = 100_000
        private const val STEP_HISTORY_DAYS = 400
        private const val KEY_SHOW_CALENDAR = "show_calendar"
        private const val KEY_SHOW_MUSIC = "show_music"
        private const val KEY_NOTIF_BADGES = "notif_badges"
        private const val KEY_NOTIF_PREVIEW = "notif_preview"
        private const val KEY_NOTIF_PREVIEW_APPS = "notif_preview_apps"
        private const val KEY_WIDGET_POS = "widget_position"
        private const val KEY_STACK_WIDGETS = "stack_widgets"
        private const val KEY_REPLACE_CLOCK_WIDGET = "replace_clock_widget"
        private const val KEY_WIDGET_FILL_SCREEN = "widget_fill_screen"
        private const val KEY_HOME_WAVE = "home_alphabet_wave"
        private const val KEY_HIDE_STATUS_BAR = "hide_status_bar"
        private const val KEY_HOME_BUTTON_STYLE = "home_button_style"
        private const val KEY_OPEN_ANIMATION = "open_animation"
        private const val KEY_SCANNER_TARGET = "scanner_target"
        private const val KEY_CLOSE_ANIMATION = "close_animation"
        private const val KEY_HOME_BUTTON_ICON = "home_button_icon"
        private const val KEY_MONO_APP_ICONS = "mono_app_icons"
        private const val KEY_ICON_THEME_STYLE = "icon_theme_style"
        private const val KEY_ONBOARDING_DONE = "onboarding_done"
        private const val KEY_WIDGETS = "widgets"
        private const val KEY_GESTURES = "gestures"
        private const val KEY_GESTURES_V2_MIGRATED = "gestures_v2_migrated"
        private const val KEY_UI_V3_MIGRATED = "ui_v3_migrated"
        private const val KEY_STATUS_ORDER = "status_order"
        private const val KEY_BATTERY_DISPLAY_MODE = "battery_display_mode"
        private const val KEY_WEATHER_ICON_PRESET = "weather_icon_preset"
        private const val KEY_BATTERY_ICON_PRESET = "battery_icon_preset"
        private const val KEY_STEPS_ICON_PRESET = "steps_icon_preset"
        private const val KEY_STATUS_ICON_THEME = "status_icon_theme"
        private const val KEY_FONT_SCALE = "font_scale"
        private const val KEY_CLOCK_SCALE = "clock_scale"
        private const val KEY_DRAWER_FONT_SCALE = "drawer_font_scale"
        private const val KEY_WEATHER_SCALE = "weather_scale"
        private const val KEY_BATTERY_SCALE = "battery_scale"
        private const val KEY_STEPS_SCALE = "steps_scale"
        private const val KEY_MUSIC_PILL_BG = "music_pill_bg"
        private const val KEY_MUSIC_ALBUM_ART = "music_album_art"
        private const val KEY_EXACT_ACCENT = "exact_accent_colors"
        private const val KEY_AUTO_ROTATE = "auto_rotate"
        private const val KEY_MARK_NEW_APPS = "mark_new_apps"
        private const val KEY_SHOW_NEXT_ALARM = "show_next_alarm"
        private const val KEY_SEARCH_CONTACTS = "search_contacts"
        private const val KEY_SEARCH_SETTINGS = "search_settings"
        private const val KEY_LAST_SEEN_VERSION = "last_seen_version_code"
        const val MIN_FONT_SCALE = 0.05f
        const val MAX_FONT_SCALE = 2.0f
        const val MIN_STATUS_SCALE = 0.50f
        const val MAX_STATUS_SCALE = 2.20f

        fun defaultGestures(): Map<GestureTrigger, GestureBinding> = mapOf(
            GestureTrigger.SWIPE_UP to GestureBinding(GestureActionType.SEARCH),
            GestureTrigger.SWIPE_DOWN to GestureBinding(GestureActionType.NOTIFICATIONS),
            GestureTrigger.SWIPE_LEFT to GestureBinding(GestureActionType.APP_DRAWER),
            GestureTrigger.SWIPE_RIGHT to GestureBinding(GestureActionType.NONE),
            GestureTrigger.DOUBLE_TAP to GestureBinding(GestureActionType.LOCK_SCREEN),
            GestureTrigger.LONG_PRESS to GestureBinding(GestureActionType.HOME_MENU),
            GestureTrigger.PINCH_IN to GestureBinding(GestureActionType.HOME_MENU),
            GestureTrigger.PINCH_OUT to GestureBinding(GestureActionType.NONE),
            GestureTrigger.BUTTON_TAP to GestureBinding(GestureActionType.SEARCH),
            GestureTrigger.BUTTON_DOUBLE_TAP to GestureBinding(GestureActionType.SETTINGS),
            GestureTrigger.BUTTON_SWIPE_UP to GestureBinding(GestureActionType.APP_DRAWER),
            GestureTrigger.BUTTON_SWIPE_DOWN to GestureBinding(GestureActionType.NOTIFICATIONS),
            GestureTrigger.BUTTON_SWIPE_LEFT to GestureBinding(GestureActionType.NONE),
            GestureTrigger.BUTTON_SWIPE_RIGHT to GestureBinding(GestureActionType.NONE),
        )
    }
}

private fun foldersToJsonArray(list: List<HomeFolder>): JSONArray {
    val arr = JSONArray()
    list.forEach { folder ->
        val obj = JSONObject()
            .put("id", folder.id)
            .put("name", folder.name)
            .put("appKeys", JSONArray(folder.appKeys))
            .put("useGrid", folder.useGrid)
            .put("gridColumns", folder.gridColumns)
            .put("hideLabels", folder.hideLabels)
            .put("iconGlyph", folder.iconGlyph.code)
        if (folder.iconPackDrawable.isNotBlank()) {
            obj.put("iconPackDrawable", folder.iconPackDrawable)
        }
        val scArr = JSONArray()
        folder.shortcuts.forEach { sc ->
            scArr.put(
                JSONObject()
                    .put("pkg", sc.packageName)
                    .put("id", sc.shortcutId)
                    .put("label", sc.label)
                    .put("user", sc.userSerialNumber)
            )
        }
        obj.put("shortcuts", scArr)
        arr.put(obj)
    }
    return arr
}

private fun parseFoldersJsonArray(arr: JSONArray): List<HomeFolder> =
    List(arr.length()) { i ->
        val o = arr.getJSONObject(i)
        val keysArr = o.optJSONArray("appKeys") ?: JSONArray()
        val appKeys = List(keysArr.length()) { keysArr.getString(it) }
        val scArr = o.optJSONArray("shortcuts") ?: JSONArray()
        val shortcuts = List(scArr.length()) { j ->
            val s = scArr.getJSONObject(j)
            FolderShortcutRef(
                packageName = s.getString("pkg"),
                shortcutId = s.getString("id"),
                label = s.getString("label"),
                userSerialNumber = s.optLong("user", 0L)
            )
        }
        HomeFolder(
            id = o.getString("id"),
            name = o.getString("name"),
            appKeys = appKeys,
            shortcuts = shortcuts,
            useGrid = o.optBoolean("useGrid", false),
            gridColumns = o.optInt("gridColumns", 3).coerceIn(2, 5),
            hideLabels = o.optBoolean("hideLabels", false),
            iconGlyph = FolderIconGlyph.fromCode(o.optString("iconGlyph", FolderIconGlyph.FOLDER.code)),
            iconPackDrawable = o.optString("iconPackDrawable", "")
        )
    }

data class SettingsSnapshot(
    val themeMode: ThemeMode,
    val dynamicColor: Boolean,
    val seedColor: Int,
    val pureBlack: Boolean,
    val showWallpaper: Boolean,
    val wallpaperScrimAlpha: Float,
    val fontFamily: AppFontFamily,
    val textSize: TextSizeScale,
    val fontScale: Float = textSize.multiplier,
    val clockScale: Float = 1.0f,
    val drawerFontScale: Float = fontScale,
    val weatherScale: Float = clockScale,
    val batteryScale: Float = clockScale,
    val stepsScale: Float = clockScale,
    val musicPillBackground: Boolean = true,
    val musicAlbumArt: Boolean = true,
    val exactAccentColors: Boolean = false,
    val autoRotate: Boolean = false,
    val markNewApps: Boolean = true,
    val showNextAlarm: Boolean = true,
    val searchContacts: Boolean = false,
    val searchSettings: Boolean = true,
    val textAlign: HomeTextAlign,
    val clockStyle: ClockStyle,
    val clockFormatMode: Int,
    val headerPosition: HomeHeaderPosition = HomeHeaderPosition.ABOVE_APPS,
    val maxFavorites: Int,
    val favorites: List<String>,
    val folders: List<HomeFolder> = emptyList(),
    val hiddenApps: Set<String>,
    val renamedApps: Map<String, String>,
    val customAppIcons: Map<String, String> = emptyMap(),
    val showHomeIcons: Boolean,
    val showDrawerIcons: Boolean,
    val monochromeAppIcons: Boolean = false,
    val iconThemeStyle: IconThemeStyle = IconThemeStyle.ORIGINAL,
    val iconShape: IconShape = IconShape.DEFAULT,
    val iconSizeDp: Int = 28,
    val iconPackPackage: String,
    val homeButtonStyle: HomeButtonStyle = HomeButtonStyle.TONAL,
    val openAnimation: OpenAnimation = OpenAnimation.SYSTEM,
    val closeAnimation: CloseAnimation = CloseAnimation.SYSTEM,
    val homeButtonIcon: HomeButtonIcon = HomeButtonIcon.VEGA_STAR,
    val autoKeyboardDrawer: Boolean,
    val showWeather: Boolean,
    val weatherUseFahrenheit: Boolean,
    val weatherUseGps: Boolean,
    val weatherCityName: String,
    val weatherLat: Double,
    val weatherLon: Double,
    val weatherRefreshMinutes: Int,
    val weatherColorIcon: Boolean = true,
    val showBatteryInfo: Boolean = true,
    val showStepsInfo: Boolean = false,
    val statusOrder: List<StatusItemType> = StatusItemType.DEFAULT_ORDER,
    val batteryDisplayMode: BatteryDisplayMode = BatteryDisplayMode.ICON_AND_PERCENT,
    val statusIconTheme: StatusIconTheme = StatusIconTheme.SOFT_IOS,
    val weatherIconPreset: WeatherIconPreset = statusIconTheme.weather,
    val batteryIconPreset: BatteryIconPreset = statusIconTheme.battery,
    val stepsIconPreset: StepsIconPreset = statusIconTheme.steps,
    val showCalendarEvent: Boolean,
    val showMusicControls: Boolean,
    val showNotificationBadges: Boolean,
    val showNotificationPreview: Boolean,
    val notificationPreviewApps: Set<String>,
    val widgetPosition: WidgetPosition,
    val replaceClockWithWidget: Boolean = false,
    val widgetFillScreen: Boolean = false,
    val gestures: Map<GestureTrigger, GestureBinding>
)

fun exportSettingsToJson(
    themeMode: ThemeMode,
    dynamicColor: Boolean,
    seedColor: Int,
    pureBlack: Boolean,
    showWallpaper: Boolean,
    wallpaperScrimAlpha: Float,
    fontFamily: AppFontFamily,
    textSize: TextSizeScale,
    fontScale: Float = textSize.multiplier,
    clockScale: Float = 1.0f,
    drawerFontScale: Float = fontScale,
    weatherScale: Float = clockScale,
    batteryScale: Float = clockScale,
    stepsScale: Float = clockScale,
    musicPillBackground: Boolean = true,
    musicAlbumArt: Boolean = true,
    exactAccentColors: Boolean = false,
    autoRotate: Boolean = false,
    markNewApps: Boolean = true,
    showNextAlarm: Boolean = true,
    searchContacts: Boolean = false,
    searchSettings: Boolean = true,
    textAlign: HomeTextAlign,
    clockStyle: ClockStyle,
    clockFormatMode: Int,
    headerPosition: HomeHeaderPosition = HomeHeaderPosition.ABOVE_APPS,
    maxFavorites: Int,
    favorites: List<String>,
    folders: List<HomeFolder> = emptyList(),
    hiddenApps: Set<String>,
    renamedApps: Map<String, String>,
    customAppIcons: Map<String, String> = emptyMap(),
    showHomeIcons: Boolean,
    showDrawerIcons: Boolean,
    monochromeAppIcons: Boolean = false,
    iconThemeStyle: IconThemeStyle = if (monochromeAppIcons) IconThemeStyle.PASTEL else IconThemeStyle.ORIGINAL,
    iconShape: IconShape = IconShape.DEFAULT,
    iconSizeDp: Int = 28,
    iconPackPackage: String,
    homeButtonStyle: HomeButtonStyle = HomeButtonStyle.TONAL,
    openAnimation: OpenAnimation = OpenAnimation.SYSTEM,
    closeAnimation: CloseAnimation = CloseAnimation.SYSTEM,
    homeButtonIcon: HomeButtonIcon = HomeButtonIcon.VEGA_STAR,
    autoKeyboardDrawer: Boolean,
    showWeather: Boolean,
    weatherUseFahrenheit: Boolean,
    weatherUseGps: Boolean,
    weatherCityName: String,
    weatherLat: Double,
    weatherLon: Double,
    weatherRefreshMinutes: Int,
    weatherColorIcon: Boolean = true,
    showBatteryInfo: Boolean = true,
    showStepsInfo: Boolean = false,
    statusOrder: List<StatusItemType> = StatusItemType.DEFAULT_ORDER,
    batteryDisplayMode: BatteryDisplayMode = BatteryDisplayMode.ICON_AND_PERCENT,
    statusIconTheme: StatusIconTheme = StatusIconTheme.SOFT_IOS,
    weatherIconPreset: WeatherIconPreset = statusIconTheme.weather,
    batteryIconPreset: BatteryIconPreset = statusIconTheme.battery,
    stepsIconPreset: StepsIconPreset = statusIconTheme.steps,
    showCalendarEvent: Boolean,
    showMusicControls: Boolean,
    showNotificationBadges: Boolean,
    showNotificationPreview: Boolean,
    notificationPreviewApps: Set<String>,
    widgetPosition: WidgetPosition,
    replaceClockWithWidget: Boolean = false,
    widgetFillScreen: Boolean = false,
    gestures: Map<GestureTrigger, GestureBinding>
): String {
    val root = JSONObject()
    root.put("backupVersion", 7)
    root.put("themeMode", themeMode.code)
    root.put("dynamicColor", dynamicColor)
    root.put("seedColor", seedColor)
    root.put("pureBlack", pureBlack)
    root.put("showWallpaper", showWallpaper)
    root.put("wallpaperScrimAlpha", wallpaperScrimAlpha.toDouble())
    root.put("fontFamily", fontFamily.code)
    root.put("textSize", textSize.code)
    root.put("fontScale", fontScale.toDouble())
    root.put("clockScale", clockScale.toDouble())
    root.put("drawerFontScale", drawerFontScale.toDouble())
    root.put("weatherScale", weatherScale.toDouble())
    root.put("batteryScale", batteryScale.toDouble())
    root.put("stepsScale", stepsScale.toDouble())
    root.put("musicPillBackground", musicPillBackground)
    root.put("musicAlbumArt", musicAlbumArt)
    root.put("exactAccentColors", exactAccentColors)
    root.put("autoRotate", autoRotate)
    root.put("markNewApps", markNewApps)
    root.put("showNextAlarm", showNextAlarm)
    root.put("searchContacts", searchContacts)
    root.put("searchSettings", searchSettings)
    root.put("textAlign", textAlign.code)
    root.put("clockStyle", clockStyle.code)
    root.put("clockFormatMode", clockFormatMode)
    root.put("headerPosition", headerPosition.code)
    root.put("maxFavorites", maxFavorites)
    root.put("favorites", JSONArray(favorites))
    root.put("folders", foldersToJsonArray(folders))
    root.put("hiddenApps", JSONArray(hiddenApps.toList()))
    root.put("renamedApps", JSONObject(renamedApps))
    root.put("customAppIcons", JSONObject(customAppIcons))
    root.put("showHomeIcons", showHomeIcons)
    root.put("showDrawerIcons", showDrawerIcons)
    root.put("monochromeAppIcons", iconThemeStyle != IconThemeStyle.ORIGINAL || monochromeAppIcons)
    root.put("iconThemeStyle", iconThemeStyle.code)
    root.put("iconShape", iconShape.code)
    root.put("iconSizeDp", iconSizeDp)
    root.put("iconPackPackage", iconPackPackage)
    root.put("homeButtonStyle", homeButtonStyle.code)
    root.put("openAnimation", openAnimation.code)
    root.put("closeAnimation", closeAnimation.code)
    root.put("homeButtonIcon", homeButtonIcon.code)
    root.put("autoKeyboardDrawer", autoKeyboardDrawer)
    root.put("showWeather", showWeather)
    root.put("weatherUseFahrenheit", weatherUseFahrenheit)
    root.put("weatherUseGps", weatherUseGps)
    root.put("weatherCityName", weatherCityName)
    if (!weatherLat.isNaN() && !weatherLon.isNaN()) {
        root.put("weatherLat", weatherLat)
        root.put("weatherLon", weatherLon)
    }
    root.put("weatherRefreshMinutes", weatherRefreshMinutes)
    root.put("weatherColorIcon", weatherColorIcon)
    root.put("showBatteryInfo", showBatteryInfo)
    root.put("showStepsInfo", showStepsInfo)
    root.put("statusOrder", StatusItemType.encodeOrder(statusOrder))
    root.put("batteryDisplayMode", batteryDisplayMode.code)
    root.put("statusIconTheme", statusIconTheme.code)
    root.put("weatherIconPreset", weatherIconPreset.code)
    root.put("batteryIconPreset", batteryIconPreset.code)
    root.put("stepsIconPreset", stepsIconPreset.code)
    root.put("showCalendarEvent", showCalendarEvent)
    root.put("showMusicControls", showMusicControls)
    root.put("showNotificationBadges", showNotificationBadges)
    root.put("showNotificationPreview", showNotificationPreview)
    root.put("notificationPreviewApps", JSONArray(notificationPreviewApps.toList()))
    root.put("widgetPosition", widgetPosition.code)
    root.put("replaceClockWithWidget", replaceClockWithWidget)
    root.put("widgetFillScreen", widgetFillScreen)
    val gesturesObj = JSONObject()
    gestures.forEach { (trigger, binding) ->
        val g = JSONObject().put("action", binding.action.code)
        if (!binding.appKey.isNullOrBlank()) g.put("appKey", binding.appKey)
        gesturesObj.put(trigger.key, g)
    }
    root.put("gestures", gesturesObj)
    return root.toString(2)
}

fun parseSettingsFromJson(jsonText: String): SettingsSnapshot? = runCatching {
    val root = JSONObject(jsonText)
    val favArr = root.optJSONArray("favorites") ?: JSONArray()
    val favorites = List(favArr.length()) { favArr.getString(it) }
    val foldersArr = root.optJSONArray("folders") ?: JSONArray()
    val folders = runCatching { parseFoldersJsonArray(foldersArr) }.getOrDefault(emptyList())
    val hiddenArr = root.optJSONArray("hiddenApps") ?: JSONArray()
    val hiddenApps = (0 until hiddenArr.length()).map { hiddenArr.getString(it) }.toSet()
    val renamedObj = root.optJSONObject("renamedApps") ?: JSONObject()
    val renamedApps = buildMap {
        renamedObj.keys().forEach { k -> put(k, renamedObj.getString(k)) }
    }
    val customIconsObj = root.optJSONObject("customAppIcons") ?: JSONObject()
    val customAppIcons = buildMap {
        customIconsObj.keys().forEach { k -> put(k, customIconsObj.getString(k)) }
    }
    val notifArr = root.optJSONArray("notificationPreviewApps") ?: JSONArray()
    val notifApps = (0 until notifArr.length()).map { notifArr.getString(it) }.toSet()

    val gesturesMap = SettingsStore.defaultGestures().toMutableMap()
    val gObj = root.optJSONObject("gestures")
    if (gObj != null) {
        GestureTrigger.entries.forEach { trigger ->
            val item = gObj.optJSONObject(trigger.key) ?: return@forEach
            val action = GestureActionType.fromCode(item.optString("action"))
            val appKey = item.optString("appKey").takeIf { it.isNotBlank() }
            gesturesMap[trigger] = GestureBinding(action, appKey)
        }
    }

    val legacyIcons = root.optBoolean("showIcons", false)
    val legacyMono = root.optBoolean("monochromeAppIcons", false)
    val parsedIconTheme = if (root.has("iconThemeStyle")) {
        IconThemeStyle.fromCode(root.optInt("iconThemeStyle", IconThemeStyle.ORIGINAL.code))
    } else if (legacyMono) {
        IconThemeStyle.PASTEL
    } else {
        IconThemeStyle.ORIGINAL
    }

    val parsedTextSize = TextSizeScale.fromCode(root.optInt("textSize", 1))
    val parsedFontScale = if (root.has("fontScale")) {
        root.optDouble("fontScale", parsedTextSize.multiplier.toDouble()).toFloat().coerceIn(SettingsStore.MIN_FONT_SCALE, SettingsStore.MAX_FONT_SCALE)
    } else {
        parsedTextSize.multiplier
    }
    val parsedClockScale = if (root.has("clockScale")) {
        root.optDouble("clockScale", 1.0).toFloat().coerceIn(0.70f, 1.80f)
    } else {
        1.0f
    }
    val parsedWeatherPreset = WeatherIconPreset.fromCode(root.optInt("weatherIconPreset", WeatherIconPreset.LAYERED.code))
    val parsedStatusTheme = if (root.has("statusIconTheme")) {
        StatusIconTheme.fromCode(root.optInt("statusIconTheme", StatusIconTheme.SOFT_IOS.code))
    } else {
        StatusIconTheme.entries.firstOrNull { it.weather == parsedWeatherPreset } ?: StatusIconTheme.SOFT_IOS
    }

    SettingsSnapshot(
        themeMode = ThemeMode.fromCode(root.optInt("themeMode", 0)),
        dynamicColor = root.optBoolean("dynamicColor", true),
        seedColor = root.optInt("seedColor", SettingsStore.DEFAULT_SEED_COLOR),
        pureBlack = root.optBoolean("pureBlack", false),
        showWallpaper = root.optBoolean("showWallpaper", true),
        wallpaperScrimAlpha = root.optDouble("wallpaperScrimAlpha", 0.48).toFloat().coerceIn(0f, 0.9f),
        fontFamily = AppFontFamily.fromCode(root.optInt("fontFamily", 0)),
        textSize = parsedTextSize,
        fontScale = parsedFontScale,
        clockScale = parsedClockScale,
        drawerFontScale = root.optDouble("drawerFontScale", parsedFontScale.toDouble()).toFloat()
            .coerceIn(SettingsStore.MIN_FONT_SCALE, SettingsStore.MAX_FONT_SCALE),
        weatherScale = root.optDouble("weatherScale", parsedClockScale.toDouble()).toFloat()
            .coerceIn(SettingsStore.MIN_STATUS_SCALE, SettingsStore.MAX_STATUS_SCALE),
        batteryScale = root.optDouble("batteryScale", parsedClockScale.toDouble()).toFloat()
            .coerceIn(SettingsStore.MIN_STATUS_SCALE, SettingsStore.MAX_STATUS_SCALE),
        stepsScale = root.optDouble("stepsScale", parsedClockScale.toDouble()).toFloat()
            .coerceIn(SettingsStore.MIN_STATUS_SCALE, SettingsStore.MAX_STATUS_SCALE),
        musicPillBackground = root.optBoolean("musicPillBackground", true),
        musicAlbumArt = root.optBoolean("musicAlbumArt", true),
        exactAccentColors = root.optBoolean("exactAccentColors", false),
        autoRotate = root.optBoolean("autoRotate", false),
        markNewApps = root.optBoolean("markNewApps", true),
        showNextAlarm = root.optBoolean("showNextAlarm", true),
        searchContacts = root.optBoolean("searchContacts", false),
        searchSettings = root.optBoolean("searchSettings", true),
        textAlign = HomeTextAlign.fromCode(root.optInt("textAlign", 0)),
        clockStyle = ClockStyle.fromCode(root.optInt("clockStyle", 0)),
        clockFormatMode = root.optInt("clockFormatMode", SettingsStore.CLOCK_FORMAT_SYSTEM),
        headerPosition = HomeHeaderPosition.fromCode(root.optInt("headerPosition", HomeHeaderPosition.ABOVE_APPS.code)),
        maxFavorites = root.optInt("maxFavorites", 7).coerceIn(1, 12),
        favorites = favorites,
        folders = folders,
        hiddenApps = hiddenApps,
        renamedApps = renamedApps,
        customAppIcons = customAppIcons,
        showHomeIcons = if (root.has("showHomeIcons")) root.optBoolean("showHomeIcons", false) else legacyIcons,
        showDrawerIcons = if (root.has("showDrawerIcons")) root.optBoolean("showDrawerIcons", false) else legacyIcons,
        monochromeAppIcons = parsedIconTheme != IconThemeStyle.ORIGINAL,
        iconThemeStyle = parsedIconTheme,
        iconShape = IconShape.fromCode(root.optInt("iconShape", IconShape.DEFAULT.code)),
        iconSizeDp = root.optInt("iconSizeDp", 28).coerceIn(20, 44),
        iconPackPackage = root.optString("iconPackPackage", ""),
        homeButtonStyle = HomeButtonStyle.fromCode(root.optInt("homeButtonStyle", HomeButtonStyle.TONAL.code)),
        openAnimation = OpenAnimation.fromCode(root.optInt("openAnimation", OpenAnimation.SYSTEM.code)),
        closeAnimation = CloseAnimation.fromCode(root.optInt("closeAnimation", CloseAnimation.SYSTEM.code)),
        homeButtonIcon = HomeButtonIcon.fromCode(root.optInt("homeButtonIcon", HomeButtonIcon.VEGA_STAR.code)),
        autoKeyboardDrawer = root.optBoolean("autoKeyboardDrawer", false),
        showWeather = root.optBoolean("showWeather", true),
        weatherUseFahrenheit = root.optBoolean("weatherUseFahrenheit", false),
        weatherUseGps = root.optBoolean("weatherUseGps", false),
        weatherCityName = root.optString("weatherCityName", ""),
        weatherLat = if (root.has("weatherLat")) root.getDouble("weatherLat") else Double.NaN,
        weatherLon = if (root.has("weatherLon")) root.getDouble("weatherLon") else Double.NaN,
        weatherRefreshMinutes = if (root.optInt("weatherRefreshMinutes", 30) >= 60) 60 else 30,
        weatherColorIcon = root.optBoolean("weatherColorIcon", true),
        showBatteryInfo = root.optBoolean("showBatteryInfo", true),
        showStepsInfo = root.optBoolean("showStepsInfo", false),
        statusOrder = StatusItemType.parseOrder(root.optString("statusOrder", "")),
        batteryDisplayMode = BatteryDisplayMode.fromCode(root.optInt("batteryDisplayMode", BatteryDisplayMode.ICON_AND_PERCENT.code)),
        statusIconTheme = parsedStatusTheme,
        weatherIconPreset = parsedStatusTheme.weather,
        batteryIconPreset = parsedStatusTheme.battery,
        stepsIconPreset = parsedStatusTheme.steps,
        showCalendarEvent = root.optBoolean("showCalendarEvent", false),
        showMusicControls = root.optBoolean("showMusicControls", false),
        showNotificationBadges = root.optBoolean("showNotificationBadges", true),
        showNotificationPreview = root.optBoolean("showNotificationPreview", true),
        notificationPreviewApps = notifApps,
        widgetPosition = WidgetPosition.fromCode(root.optInt("widgetPosition", WidgetPosition.TOP_ABOVE_CLOCK.code)),
        replaceClockWithWidget = root.optBoolean("replaceClockWithWidget", false),
        widgetFillScreen = root.optBoolean("widgetFillScreen", false),
        gestures = gesturesMap
    )
}.getOrNull()
