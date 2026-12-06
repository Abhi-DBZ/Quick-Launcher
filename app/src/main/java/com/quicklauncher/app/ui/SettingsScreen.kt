package com.quicklauncher.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.quicklauncher.app.BuildConfig
import com.quicklauncher.app.core.CalendarRepository
import com.quicklauncher.app.core.IconLoader
import com.quicklauncher.app.core.IconPackInfo
import com.quicklauncher.app.core.SystemActions
import com.quicklauncher.app.core.WeatherRepository
import com.quicklauncher.app.data.AppEntry
import com.quicklauncher.app.data.AppFontFamily
import com.quicklauncher.app.data.CityResult
import com.quicklauncher.app.data.ClockStyle
import com.quicklauncher.app.data.GestureActionType
import com.quicklauncher.app.data.GestureBinding
import com.quicklauncher.app.data.GestureTrigger
import com.quicklauncher.app.data.HomeTextAlign
import com.quicklauncher.app.data.SettingsStore
import com.quicklauncher.app.data.TextSizeScale
import com.quicklauncher.app.data.ThemeMode
import com.quicklauncher.app.data.WidgetPosition
import com.quicklauncher.app.service.LauncherAccessibilityService
import com.quicklauncher.app.service.NotificationStore
import com.quicklauncher.app.widget.AppWidgetHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    settings: SettingsStore,
    allApps: List<AppEntry>,
    favoriteApps: List<AppEntry>,
    iconLoader: IconLoader,
    weatherRepository: WeatherRepository,
    calendarRepository: CalendarRepository,
    widgetHelper: AppWidgetHelper,
    isDefaultHome: Boolean,
    openWeatherDialogInitially: Boolean,
    onRequestDefaultHome: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    onRequestCalendarPermission: () -> Unit,
    onAddWidget: () -> Unit,
    onRemoveWidget: (Int) -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val themeMode by settings.themeMode.collectAsState()
    val dynamicColor by settings.dynamicColor.collectAsState()
    val seedColor by settings.seedColor.collectAsState()
    val pureBlack by settings.pureBlack.collectAsState()
    val showWallpaper by settings.showWallpaper.collectAsState()
    val scrimAlpha by settings.wallpaperScrimAlpha.collectAsState()
    val fontFamily by settings.fontFamily.collectAsState()
    val textSize by settings.textSize.collectAsState()
    val textAlign by settings.textAlign.collectAsState()
    val clockStyle by settings.clockStyle.collectAsState()
    val clockFormatMode by settings.clockFormatMode.collectAsState()
    val maxFavorites by settings.maxFavorites.collectAsState()
    val hiddenApps by settings.hiddenApps.collectAsState()
    val showIcons by settings.showIcons.collectAsState()
    val iconPackPackage by settings.iconPackPackage.collectAsState()
    val autoKeyboard by settings.autoKeyboardDrawer.collectAsState()
    val showWeather by settings.showWeather.collectAsState()
    val weatherFahrenheit by settings.weatherUseFahrenheit.collectAsState()
    val weatherUseGps by settings.weatherUseGps.collectAsState()
    val weatherCity by settings.weatherCityName.collectAsState()
    val weatherInterval by settings.weatherRefreshMinutes.collectAsState()
    val showCalendar by settings.showCalendarEvent.collectAsState()
    val showMusic by settings.showMusicControls.collectAsState()
    val showBadges by settings.showNotificationBadges.collectAsState()
    val showNotifPreview by settings.showNotificationPreview.collectAsState()
    val notifPreviewApps by settings.notificationPreviewApps.collectAsState()
    val widgetPos by settings.widgetPosition.collectAsState()
    val widgets by settings.widgets.collectAsState()
    val gestures by settings.gestures.collectAsState()

    var showReorderFavorites by remember { mutableStateOf(false) }
    var showHiddenAppsDialog by remember { mutableStateOf(false) }
    var showIconPackDialog by remember { mutableStateOf(false) }
    var showCitySearchDialog by remember { mutableStateOf(openWeatherDialogInitially) }
    var showNotifAppsDialog by remember { mutableStateOf(false) }
    var editingGesture by remember { mutableStateOf<GestureTrigger?>(null) }
    var pickingAppForGesture by remember { mutableStateOf<GestureTrigger?>(null) }

    val notifAccessGranted = NotificationStore.isAccessGranted(context)
    val accessibilityEnabled = LauncherAccessibilityService.isEnabled(context)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = "Vega Launcher Settings",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Default Launcher
                SettingsSection("Home") {
                    SettingRow(
                        title = "Default home app",
                        subtitle = if (isDefaultHome) "Vega Launcher is your default home" else "Tap to set as default home",
                        onClick = onRequestDefaultHome
                    )
                    SettingRow(
                        title = "Reorder favorites",
                        subtitle = "${favoriteApps.size} pinned (showing up to $maxFavorites)",
                        onClick = { showReorderFavorites = true }
                    )
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                        Text(
                            text = "Favorites shown on home: $maxFavorites",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Slider(
                            value = maxFavorites.toFloat(),
                            onValueChange = { settings.setMaxFavorites(it.roundToInt()) },
                            valueRange = 1f..12f,
                            steps = 10
                        )
                    }
                }

                // Appearance
                SettingsSection("Appearance") {
                    ChipRowSetting(
                        title = "Theme",
                        options = ThemeMode.entries,
                        selected = themeMode,
                        labelOf = { it.label },
                        onSelect = settings::setThemeMode
                    )
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                        SwitchSetting(
                            title = "Material You dynamic color",
                            subtitle = "Match colors from your wallpaper",
                            checked = dynamicColor,
                            onCheckedChange = settings::setDynamicColor
                        )
                    }
                    if (!dynamicColor || android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.S) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                            Text("Accent color", style = MaterialTheme.typography.bodyLarge)
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PRESET_COLORS.forEach { (name, argb) ->
                                    val isSelected = seedColor == argb && !dynamicColor
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(Color(argb))
                                            .border(
                                                width = if (isSelected) 2.5.dp else 1.dp,
                                                color = if (isSelected) MaterialTheme.colorScheme.onBackground else Color.Transparent,
                                                shape = CircleShape
                                            )
                                            .clickable { settings.setSeedColor(argb) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected) {
                                            Icon(
                                                Icons.Rounded.Check,
                                                contentDescription = name,
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    SwitchSetting(
                        title = "Pure black dark mode",
                        subtitle = "AMOLED black surfaces when dark mode is active",
                        checked = pureBlack,
                        onCheckedChange = settings::setPureBlack
                    )
                    SwitchSetting(
                        title = "Show system wallpaper",
                        subtitle = "Use your wallpaper behind the home screen",
                        checked = showWallpaper,
                        onCheckedChange = settings::setShowWallpaper
                    )
                    if (showWallpaper) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                            Text(
                                text = "Wallpaper tint opacity: ${(scrimAlpha * 100).roundToInt()}%",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Slider(
                                value = scrimAlpha,
                                onValueChange = settings::setWallpaperScrimAlpha,
                                valueRange = 0f..0.85f
                            )
                        }
                    }
                    ChipRowSetting(
                        title = "Font",
                        options = AppFontFamily.entries,
                        selected = fontFamily,
                        labelOf = { it.label },
                        onSelect = settings::setFontFamily
                    )
                    ChipRowSetting(
                        title = "Text size",
                        options = TextSizeScale.entries,
                        selected = textSize,
                        labelOf = { it.label },
                        onSelect = settings::setTextSize
                    )
                    ChipRowSetting(
                        title = "Home alignment",
                        options = HomeTextAlign.entries,
                        selected = textAlign,
                        labelOf = { it.label },
                        onSelect = settings::setTextAlign
                    )
                    ChipRowSetting(
                        title = "Clock style",
                        options = ClockStyle.entries,
                        selected = clockStyle,
                        labelOf = { it.label },
                        onSelect = settings::setClockStyle
                    )
                    ChipRowSetting(
                        title = "Time format",
                        options = listOf(
                            SettingsStore.CLOCK_FORMAT_SYSTEM to "System",
                            SettingsStore.CLOCK_FORMAT_12H to "12h",
                            SettingsStore.CLOCK_FORMAT_24H to "24h"
                        ),
                        selected = listOf(
                            SettingsStore.CLOCK_FORMAT_SYSTEM to "System",
                            SettingsStore.CLOCK_FORMAT_12H to "12h",
                            SettingsStore.CLOCK_FORMAT_24H to "24h"
                        ).first { it.first == clockFormatMode },
                        labelOf = { it.second },
                        onSelect = { settings.setClockFormatMode(it.first) }
                    )
                    SwitchSetting(
                        title = "Show icons beside names",
                        subtitle = "Off by default for pure text speed; loads lazily when enabled",
                        checked = showIcons,
                        onCheckedChange = settings::setShowIcons
                    )
                    if (showIcons) {
                        SettingRow(
                            title = "Icon pack",
                            subtitle = iconPackPackage.ifBlank { "System icons" },
                            onClick = { showIconPackDialog = true }
                        )
                    }
                }

                // Gestures
                SettingsSection("Gestures") {
                    GestureTrigger.entries.forEach { trigger ->
                        val binding = gestures[trigger] ?: GestureBinding(GestureActionType.NONE)
                        val desc = if (binding.action == GestureActionType.LAUNCH_APP) {
                            val appName = allApps.firstOrNull { it.componentKey == binding.appKey }?.displayLabel
                                ?: "Choose app"
                            "Launch $appName"
                        } else {
                            binding.action.label
                        }
                        SettingRow(
                            title = trigger.label,
                            subtitle = desc,
                            onClick = { editingGesture = trigger }
                        )
                    }
                    SettingRow(
                        title = "Double-tap lock service",
                        subtitle = if (accessibilityEnabled) {
                            "Enabled — double tap can lock your screen"
                        } else {
                            "Optional Accessibility service required for screen lock. Tap to enable."
                        },
                        onClick = { SystemActions.openAccessibilitySettings(context) }
                    )
                }

                // Weather, Calendar & Music
                SettingsSection("Weather, Calendar & Music") {
                    SwitchSetting(
                        title = "Show weather line",
                        subtitle = "Uses free Open-Meteo API (updates every ${weatherInterval}m via WorkManager)",
                        checked = showWeather,
                        onCheckedChange = {
                            settings.setShowWeather(it)
                            weatherRepository.schedulePeriodicUpdates()
                            if (it) scope.launch { weatherRepository.refreshNow() }
                        }
                    )
                    if (showWeather) {
                        SettingRow(
                            title = "Weather city",
                            subtitle = weatherCity.ifBlank { "Not set — tap to search city" },
                            onClick = { showCitySearchDialog = true }
                        )
                        SwitchSetting(
                            title = "Use device location (optional)",
                            subtitle = "Coarse location for automatic local weather",
                            checked = weatherUseGps,
                            onCheckedChange = { enabled ->
                                settings.setWeatherUseGps(enabled)
                                if (enabled) onRequestLocationPermission()
                                scope.launch { weatherRepository.refreshNow() }
                            }
                        )
                        SwitchSetting(
                            title = "Use Fahrenheit (°F)",
                            subtitle = if (weatherFahrenheit) "Showing °F" else "Showing °C",
                            checked = weatherFahrenheit,
                            onCheckedChange = settings::setWeatherUseFahrenheit
                        )
                        ChipRowSetting(
                            title = "Weather refresh interval",
                            options = listOf(30, 60),
                            selected = weatherInterval,
                            labelOf = { "${it}m" },
                            onSelect = {
                                settings.setWeatherRefreshMinutes(it)
                                weatherRepository.schedulePeriodicUpdates()
                            }
                        )
                    }
                    SwitchSetting(
                        title = "Next calendar event",
                        subtitle = "Shows your upcoming event under the clock",
                        checked = showCalendar,
                        onCheckedChange = { enabled ->
                            settings.setShowCalendarEvent(enabled)
                            if (enabled && !calendarRepository.hasPermission()) {
                                onRequestCalendarPermission()
                            } else {
                                scope.launch { calendarRepository.refresh(enabled) }
                            }
                        }
                    )
                    SwitchSetting(
                        title = "Music controls (now playing)",
                        subtitle = if (notifAccessGranted) "Shows playback controls when audio is active" else "Requires Notification Access permission below",
                        checked = showMusic,
                        onCheckedChange = settings::setShowMusicControls
                    )
                }

                // Notifications
                SettingsSection("Notifications") {
                    SettingRow(
                        title = "Notification access",
                        subtitle = if (notifAccessGranted) {
                            "Granted — unread dots & home previews active locally"
                        } else {
                            "Needed only on-device for unread dots & home previews. Tap to allow."
                        },
                        onClick = { SystemActions.openNotificationListenerSettings(context) }
                    )
                    SwitchSetting(
                        title = "Unread dots beside apps",
                        subtitle = "Shows a subtle dot next to apps with unread notifications",
                        checked = showBadges,
                        onCheckedChange = settings::setShowNotificationBadges
                    )
                    SwitchSetting(
                        title = "Home notification preview",
                        subtitle = "Shows latest unread notification on home screen",
                        checked = showNotifPreview,
                        onCheckedChange = settings::setShowNotificationPreview
                    )
                    if (showNotifPreview) {
                        SettingRow(
                            title = "Preview apps",
                            subtitle = if (notifPreviewApps.isEmpty()) "All favorite apps" else "${notifPreviewApps.size} selected apps",
                            onClick = { showNotifAppsDialog = true }
                        )
                    }
                }

                // Widgets
                SettingsSection("Widgets") {
                    SettingRow(
                        title = "Add Android widget",
                        subtitle = "Pin a system or app widget to the home screen",
                        onClick = onAddWidget
                    )
                    ChipRowSetting(
                        title = "Widget area placement",
                        options = WidgetPosition.entries,
                        selected = widgetPos,
                        labelOf = { it.label },
                        onSelect = settings::setWidgetPosition
                    )
                    widgets.forEach { w ->
                        val label = widgetHelper.getAppWidgetInfo(w.appWidgetId)
                            ?.loadLabel(context.packageManager)
                            ?: "Widget #${w.appWidgetId}"
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(label, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("Height: ${w.heightDp} dp", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { settings.resizeWidget(w.appWidgetId, w.heightDp - 20) }) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Shorter")
                            }
                            IconButton(onClick = { settings.resizeWidget(w.appWidgetId, w.heightDp + 20) }) {
                                Icon(Icons.Rounded.Add, contentDescription = "Taller")
                            }
                            IconButton(onClick = { onRemoveWidget(w.appWidgetId) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove widget")
                            }
                        }
                    }
                }

                // Drawer & Backup
                SettingsSection("Drawer & Backup") {
                    SwitchSetting(
                        title = "Open keyboard in drawer",
                        subtitle = "Focus the bottom search bar automatically on swipe up",
                        checked = autoKeyboard,
                        onCheckedChange = settings::setAutoKeyboardDrawer
                    )
                    SettingRow(
                        title = "Hidden apps",
                        subtitle = "${hiddenApps.size} hidden",
                        onClick = { showHiddenAppsDialog = true }
                    )
                    SettingRow(
                        title = "Export backup (JSON)",
                        subtitle = "Save favorites, hidden apps, custom names, gestures & look",
                        onClick = onExportBackup
                    )
                    SettingRow(
                        title = "Restore backup (JSON)",
                        subtitle = "Load settings from a previously exported file",
                        onClick = onImportBackup
                    )
                }

                Text(
                    text = "Vega Launcher v${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 12.dp)
                )
            }
        }
    }

    // Reorder favorites dialog
    if (showReorderFavorites) {
        val favKeys by settings.favorites.collectAsState()
        val byKey = remember(allApps) { allApps.associateBy { it.componentKey } }
        AlertDialog(
            onDismissRequest = { showReorderFavorites = false },
            title = { Text("Reorder favorites") },
            text = {
                if (favKeys.isEmpty()) {
                    Text("No favorite apps yet. Long-press any app in the drawer to add it.")
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                        items(favKeys.size) { index ->
                            val key = favKeys[index]
                            val label = byKey[key]?.displayLabel ?: key
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = label,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                IconButton(
                                    enabled = index > 0,
                                    onClick = { settings.moveFavorite(index, index - 1) }
                                ) {
                                    Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move up")
                                }
                                IconButton(
                                    enabled = index < favKeys.lastIndex,
                                    onClick = { settings.moveFavorite(index, index + 1) }
                                ) {
                                    Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move down")
                                }
                                IconButton(onClick = { settings.toggleFavorite(key) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove")
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showReorderFavorites = false }) { Text("Done") }
            }
        )
    }

    // Hidden apps dialog
    if (showHiddenAppsDialog) {
        val hiddenList = remember(allApps, hiddenApps) {
            allApps.filter { hiddenApps.contains(it.componentKey) }
        }
        AlertDialog(
            onDismissRequest = { showHiddenAppsDialog = false },
            title = { Text("Hidden apps") },
            text = {
                if (hiddenList.isEmpty()) {
                    Text("No hidden apps.")
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 340.dp)) {
                        items(hiddenList, key = { it.componentKey }) { app ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { settings.setAppHidden(app.componentKey, false) }
                                    .padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(app.displayLabel, modifier = Modifier.weight(1f))
                                Text("Unhide", color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showHiddenAppsDialog = false }) { Text("Done") }
            }
        )
    }

    // Icon pack picker
    if (showIconPackDialog) {
        var packs by remember { mutableStateOf<List<IconPackInfo>>(emptyList()) }
        LaunchedEffect(Unit) {
            packs = withContext(Dispatchers.IO) { iconLoader.detectIconPacks() }
        }
        AlertDialog(
            onDismissRequest = { showIconPackDialog = false },
            title = { Text("Icon pack") },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    settings.setIconPackPackage("")
                                    iconLoader.clearCache()
                                    showIconPackDialog = false
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("System icons", modifier = Modifier.weight(1f))
                            if (iconPackPackage.isBlank()) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                    items(packs, key = { it.packageName }) { pack ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    settings.setIconPackPackage(pack.packageName)
                                    iconLoader.clearCache()
                                    showIconPackDialog = false
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(pack.label, modifier = Modifier.weight(1f))
                            if (iconPackPackage == pack.packageName) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showIconPackDialog = false }) { Text("Close") }
            }
        )
    }

    // Open-Meteo city search dialog
    if (showCitySearchDialog) {
        var cityQuery by remember { mutableStateOf(weatherCity) }
        var results by remember { mutableStateOf<List<CityResult>>(emptyList()) }
        var searching by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showCitySearchDialog = false },
            title = { Text("Weather city") },
            text = {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = cityQuery,
                            onValueChange = { cityQuery = it },
                            singleLine = true,
                            label = { Text("City name") },
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        TextButton(
                            enabled = !searching && cityQuery.trim().length >= 2,
                            onClick = {
                                searching = true
                                scope.launch {
                                    results = weatherRepository.searchCities(cityQuery)
                                    searching = false
                                }
                            }
                        ) {
                            Text(if (searching) "..." else "Find")
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    LazyColumn(modifier = Modifier.heightIn(max = 260.dp)) {
                        items(results) { city ->
                            Text(
                                text = city.displayName,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        settings.setWeatherLocation(city.name, city.latitude, city.longitude)
                                        settings.setWeatherUseGps(false)
                                        showCitySearchDialog = false
                                        scope.launch { weatherRepository.refreshNow() }
                                    }
                                    .padding(vertical = 10.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCitySearchDialog = false }) { Text("Close") }
            }
        )
    }

    // Notification preview app selector
    if (showNotifAppsDialog) {
        var filterText by remember { mutableStateOf("") }
        val filtered = remember(allApps, filterText) {
            if (filterText.isBlank()) allApps
            else allApps.filter { it.displayLabel.contains(filterText, ignoreCase = true) }
        }
        AlertDialog(
            onDismissRequest = { showNotifAppsDialog = false },
            title = { Text("Preview notifications from") },
            text = {
                Column {
                    OutlinedTextField(
                        value = filterText,
                        onValueChange = { filterText = it },
                        singleLine = true,
                        placeholder = { Text("Filter apps…") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                        items(filtered, key = { it.componentKey }) { app ->
                            val checked = notifPreviewApps.contains(app.packageName)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { settings.toggleNotificationPreviewApp(app.packageName) }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { settings.toggleNotificationPreviewApp(app.packageName) }
                                )
                                Text(app.displayLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showNotifAppsDialog = false }) { Text("Done") }
            }
        )
    }

    // Gesture action dialog
    editingGesture?.let { trigger ->
        AlertDialog(
            onDismissRequest = { editingGesture = null },
            title = { Text(trigger.label) },
            text = {
                Column {
                    GestureActionType.entries.forEach { actionType ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (actionType == GestureActionType.LAUNCH_APP) {
                                        editingGesture = null
                                        pickingAppForGesture = trigger
                                    } else {
                                        settings.setGesture(trigger, GestureBinding(actionType))
                                        editingGesture = null
                                    }
                                }
                                .padding(vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(actionType.label)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { editingGesture = null }) { Text("Cancel") }
            }
        )
    }

    // Gesture app picker dialog
    pickingAppForGesture?.let { trigger ->
        var appSearch by remember { mutableStateOf("") }
        val filtered = remember(allApps, appSearch) {
            if (appSearch.isBlank()) allApps
            else allApps.filter { it.displayLabel.contains(appSearch, ignoreCase = true) }
        }
        AlertDialog(
            onDismissRequest = { pickingAppForGesture = null },
            title = { Text("Pick app for ${trigger.label}") },
            text = {
                Column {
                    OutlinedTextField(
                        value = appSearch,
                        onValueChange = { appSearch = it },
                        singleLine = true,
                        placeholder = { Text("Search apps…") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                        items(filtered, key = { it.componentKey }) { app ->
                            Text(
                                text = app.displayLabel,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        settings.setGesture(
                                            trigger,
                                            GestureBinding(GestureActionType.LAUNCH_APP, app.componentKey)
                                        )
                                        pickingAppForGesture = null
                                    }
                                    .padding(vertical = 11.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pickingAppForGesture = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
        )
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(content = content)
        }
    }
}

@Composable
private fun SettingRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp)
    ) {
        Text(text = title, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
}

@Composable
private fun SwitchSetting(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
}

@Composable
private fun <T> ChipRowSetting(
    title: String,
    options: List<T>,
    selected: T,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(text = title, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { option ->
                FilterChip(
                    selected = option == selected,
                    onClick = { onSelect(option) },
                    label = { Text(labelOf(option)) }
                )
            }
        }
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
}
