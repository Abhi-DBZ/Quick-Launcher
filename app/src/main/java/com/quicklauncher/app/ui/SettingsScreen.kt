package com.quicklauncher.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.layout
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Checkbox
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.Manifest
import com.quicklauncher.app.core.ContactSearch
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.quicklauncher.app.BuildConfig
import com.quicklauncher.app.core.AppReleaseInfo
import com.quicklauncher.app.core.AppUpdater
import com.quicklauncher.app.core.CalendarRepository
import com.quicklauncher.app.core.IconLoader
import com.quicklauncher.app.core.IconPackInfo
import com.quicklauncher.app.core.SystemActions
import com.quicklauncher.app.core.UpdateState
import com.quicklauncher.app.core.release
import com.quicklauncher.app.core.WeatherRepository
import com.quicklauncher.app.data.AppEntry
import com.quicklauncher.app.data.CloseAnimation
import com.quicklauncher.app.data.OpenAnimation
import com.quicklauncher.app.data.AppFontFamily
import com.quicklauncher.app.data.BatteryDisplayMode
import com.quicklauncher.app.data.CityResult
import com.quicklauncher.app.data.ClockStyle
import com.quicklauncher.app.data.FolderIconGlyph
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
import com.quicklauncher.app.data.ThemeMode
import com.quicklauncher.app.data.WidgetPosition
import com.quicklauncher.app.service.LauncherAccessibilityService
import com.quicklauncher.app.service.NotificationStore
import com.quicklauncher.app.widget.AppWidgetHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

enum class SettingsCategory(val title: String) {
    MENU("Settings"),
    FEATURES("Home screen"),
    LOOK("Look"),
    HOME_APPS("Apps & folders"),
    NOTIFICATIONS("Notifications"),
    GESTURES("Gestures & animations"),
    PERMISSIONS("Permissions"),
    BACKUP("About")
}

private enum class LookSubSection(val label: String) {
    ALL("All"),
    COLORS("Colors"),
    TEXT_CLOCK("Text"),
    ICONS("Icons"),
    BUTTON("Button")
}

private data class SettingsSearchEntry(
    val title: String,
    val keywords: String,
    val category: SettingsCategory
)

private val SETTINGS_SEARCH_INDEX = listOf(
    SettingsSearchEntry("Time format & clock placement", "clock time date 12h 24h position above apps top", SettingsCategory.FEATURES),
    SettingsSearchEntry("Battery percentage, daily steps & bar order", "battery steps counter order percent only icon", SettingsCategory.FEATURES),
    SettingsSearchEntry("Weather forecast, city & GPS", "weather temperature forecast city gps celsius fahrenheit", SettingsCategory.FEATURES),
    SettingsSearchEntry("Calendar next event & music player", "calendar agenda music media controls album art player background", SettingsCategory.FEATURES),
    SettingsSearchEntry("Clock style & status icon theme", "clock style status icon theme weather color", SettingsCategory.FEATURES),
    SettingsSearchEntry("Inline notifications & quick dismiss", "notifications preview reply dismiss badges dots", SettingsCategory.NOTIFICATIONS),
    SettingsSearchEntry("Home widgets, replace clock & fill screen", "widget add pin stack resize move replace clock fill screen", SettingsCategory.FEATURES),
    SettingsSearchEntry("Theme, Monet wallpaper colors & OxygenOS Red", "theme dark light amoled black monet monochrome oxygenos red color", SettingsCategory.LOOK),
    SettingsSearchEntry("Text sizes: app names, clock, weather, battery, steps", "font size slider app name drawer text size clock weather battery steps alignment", SettingsCategory.LOOK),
    SettingsSearchEntry("Wallpaper, status bar & auto-rotate", "wallpaper tint scrim status bar hide auto rotate rotation portrait landscape", SettingsCategory.LOOK),
    SettingsSearchEntry("Exact accent color & Monet", "exact accent tint monet wallpaper colors", SettingsCategory.LOOK),
    SettingsSearchEntry("Icon pack, custom icons, shape & size", "icon pack folder shape circle squircle teardrop size resize tint", SettingsCategory.LOOK),
    SettingsSearchEntry("Home floating button theme", "floating button search circle icon style", SettingsCategory.LOOK),
    SettingsSearchEntry("App opening & closing animations", "animation open close transition zoom slide fade grow reveal spring back to app", SettingsCategory.GESTURES),
    SettingsSearchEntry("Favorites & max count", "favorites reorder remove limit move", SettingsCategory.HOME_APPS),
    SettingsSearchEntry("Home folders & shortcuts", "folder group shortcuts apps icon pack", SettingsCategory.HOME_APPS),
    SettingsSearchEntry("Hidden apps & Alphabet Wave", "hidden alphabet wave drawer keyboard", SettingsCategory.HOME_APPS),
    SettingsSearchEntry("Home gestures, floating button gestures & app animations", "gestures swipe left up down double tap long press customize button animation open close", SettingsCategory.GESTURES),
    SettingsSearchEntry("Default home, notifications & step permissions", "permissions default home notification lock steps activity", SettingsCategory.PERMISSIONS),
    SettingsSearchEntry("Updates, backup & about", "update release download backup export import restore guide about github version", SettingsCategory.BACKUP),
    SettingsSearchEntry("Daily update check & weekly backup", "automatic auto update check daily weekly backup folder", SettingsCategory.BACKUP),
    SettingsSearchEntry("Rain alert", "rain alert umbrella forecast shower storm snow weather", SettingsCategory.FEATURES),
    SettingsSearchEntry("Holiday heads-up", "holiday festival tomorrow today calendar", SettingsCategory.FEATURES),
    SettingsSearchEntry("Step goal ring", "steps goal ring progress walk", SettingsCategory.FEATURES),
    SettingsSearchEntry("Battery care: unplug reminder & heat warning", "battery charging unplug 80 90 limit health heat hot temperature reminder", SettingsCategory.FEATURES),
    SettingsSearchEntry("Lock hidden apps", "lock hidden apps fingerprint pin face private secure", SettingsCategory.HOME_APPS),
    SettingsSearchEntry("Pure black dark mode & monochrome menus", "pure black amoled dark mode monochrome grey menus", SettingsCategory.LOOK),
    SettingsSearchEntry("Sheet background: Solid or Glass", "sheet background glass frosted blur transparent solid popup menu", SettingsCategory.LOOK)
)

/** A Vega option found by drawer search. */
internal data class VegaSettingHit(val title: String, val category: SettingsCategory)

/** Vega's own options matching [query]: every word must appear in the title or keywords. */
internal fun searchVegaSettings(query: String, limit: Int = 3): List<VegaSettingHit> {
    val q = query.trim().lowercase()
    if (q.length < 3) return emptyList()
    val words = q.split(Regex("\\s+")).filter { it.isNotEmpty() }
    return SETTINGS_SEARCH_INDEX.asSequence()
        .mapNotNull { e ->
            val title = e.title.lowercase()
            val hay = "$title ${e.keywords} ${e.category.title.lowercase()}"
            if (!words.all { hay.contains(it) }) return@mapNotNull null
            val score = when {
                title.startsWith(q) -> 0
                title.contains(q) -> 1
                e.keywords.contains(q) -> 2
                else -> 3
            }
            score to e
        }
        .sortedBy { it.first }
        .map { VegaSettingHit(it.second.title, it.second.category) }
        .take(limit)
        .toList()
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: SettingsStore,
    category: SettingsCategory,
    onSelectCategory: (SettingsCategory) -> Unit,
    allApps: List<AppEntry>,
    favoriteApps: List<AppEntry>,
    iconLoader: IconLoader,
    weatherRepository: WeatherRepository,
    calendarRepository: CalendarRepository,
    widgetHelper: AppWidgetHelper,
    appUpdater: AppUpdater,
    isDefaultHome: Boolean,
    openWeatherDialogInitially: Boolean,
    onRequestDefaultHome: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    onRequestCalendarPermission: () -> Unit,
    onRequestActivityPermission: () -> Unit = {},
    onAddWidget: () -> Unit,
    onRemoveWidget: (Int) -> Unit,
    onCreateFolder: () -> Unit = {},
    onEditFolder: (HomeFolder) -> Unit = {},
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
    val monochromeMenus by settings.monochromeMenus.collectAsState()
    val sheetGlass by settings.sheetGlass.collectAsState()
    val showWallpaper by settings.showWallpaper.collectAsState()
    val scrimAlpha by settings.wallpaperScrimAlpha.collectAsState()
    val fontFamily by settings.fontFamily.collectAsState()
    val fontScale by settings.fontScale.collectAsState()
    val clockScale by settings.clockScale.collectAsState()
    val drawerFontScale by settings.drawerFontScale.collectAsState()
    val weatherScale by settings.weatherScale.collectAsState()
    val openAnimation by settings.openAnimation.collectAsState()
    val closeAnimation by settings.closeAnimation.collectAsState()
    val musicPillBackground by settings.musicPillBackground.collectAsState()
    val musicAlbumArt by settings.musicAlbumArt.collectAsState()
    val exactAccentColors by settings.exactAccentColors.collectAsState()
    val autoRotate by settings.autoRotate.collectAsState()
    val markNewApps by settings.markNewApps.collectAsState()
    val showNextAlarm by settings.showNextAlarm.collectAsState()
    val searchContacts by settings.searchContacts.collectAsState()
    val searchSettings by settings.searchSettings.collectAsState()
    var showWhatsNewSheet by remember { mutableStateOf(false) }
    var showColorPicker by remember { mutableStateOf(false) }
    val contactsPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> settings.setSearchContacts(granted) }
    val rainAlert by settings.rainAlert.collectAsState()
    val holidayHeadsUp by settings.holidayHeadsUp.collectAsState()
    val stepGoalRing by settings.stepGoalRing.collectAsState()
    val lockHiddenApps by settings.lockHiddenApps.collectAsState()
    val autoUpdateCheck by settings.autoUpdateCheck.collectAsState()
    val chargeLimit by settings.chargeLimit.collectAsState()
    val chargeHeatWarning by settings.chargeHeatWarning.collectAsState()
    val autoBackupUri by settings.autoBackupUri.collectAsState()
    val lastAutoBackupMs by settings.lastAutoBackupMs.collectAsState()
    // Battery care posts notifications: ask once when it is turned on (Android 13+)
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            android.widget.Toast.makeText(context, "Allow notifications for Vega to get battery reminders", android.widget.Toast.LENGTH_LONG).show()
        }
    }
    fun askNotificationPermission() {
        if (android.os.Build.VERSION.SDK_INT >= 33 && !com.quicklauncher.app.core.BatteryCare.canNotify(context)) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    fun runBackupNow() {
        scope.launch {
            val err = com.quicklauncher.app.core.AutoBackup.backupNow(context)
            android.widget.Toast.makeText(context, err ?: "Settings backed up", android.widget.Toast.LENGTH_SHORT).show()
        }
    }
    val backupFolderLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            }
            settings.setAutoBackupUri(uri.toString())
            com.quicklauncher.app.core.AutoBackup.schedule(context, replace = true)
            runBackupNow()
        }
    }
    val textAlign by settings.textAlign.collectAsState()
    val clockStyle by settings.clockStyle.collectAsState()
    val clockFormatMode by settings.clockFormatMode.collectAsState()
    val headerPosition by settings.headerPosition.collectAsState()
    val showBatteryInfo by settings.showBatteryInfo.collectAsState()
    val showStepsInfo by settings.showStepsInfo.collectAsState()
    val statusOrder by settings.statusOrder.collectAsState()
    val batteryDisplayMode by settings.batteryDisplayMode.collectAsState()
    val statusIconTheme by settings.statusIconTheme.collectAsState()
    val maxFavorites by settings.maxFavorites.collectAsState()
    val hiddenApps by settings.hiddenApps.collectAsState()
    val folders by settings.folders.collectAsState()
    val showHomeIcons by settings.showHomeIcons.collectAsState()
    val showDrawerIcons by settings.showDrawerIcons.collectAsState()
    val monochromeAppIcons by settings.monochromeAppIcons.collectAsState()
    val iconThemeStyle by settings.iconThemeStyle.collectAsState()
    val iconPackPackage by settings.iconPackPackage.collectAsState()
    val iconShape by settings.iconShape.collectAsState()
    val iconSizeDp by settings.iconSizeDp.collectAsState()
    val autoKeyboard by settings.autoKeyboardDrawer.collectAsState()
    val showWeather by settings.showWeather.collectAsState()
    val weatherColorIcon by settings.weatherColorIcon.collectAsState()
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
    val stackWidgets by settings.stackWidgets.collectAsState()
    val replaceClockWithWidget by settings.replaceClockWithWidget.collectAsState()
    val widgetFillScreen by settings.widgetFillScreen.collectAsState()
    val showHomeWave by settings.showHomeAlphabetWave.collectAsState()
    val hideStatusBar by settings.hideStatusBar.collectAsState()
    val homeButtonStyle by settings.homeButtonStyle.collectAsState()
    val homeButtonIcon by settings.homeButtonIcon.collectAsState()
    val widgets by settings.widgets.collectAsState()
    val gestures by settings.gestures.collectAsState()

    var settingsSearchQuery by remember { mutableStateOf("") }
    var lookSubSection by remember { mutableStateOf(LookSubSection.ALL) }
    var showClockStylePicker by remember { mutableStateOf(false) }
    var showStatusThemePicker by remember { mutableStateOf(false) }
    var showReorderFavorites by remember { mutableStateOf(false) }
    var showHiddenAppsDialog by remember { mutableStateOf(false) }
    var showIconPackDialog by remember { mutableStateOf(false) }
    var showCitySearchDialog by remember { mutableStateOf(openWeatherDialogInitially) }
    var showNotifAppsDialog by remember { mutableStateOf(false) }
    var showUpdateDialog by remember { mutableStateOf(false) }
    var editingGesture by remember { mutableStateOf<GestureTrigger?>(null) }
    var showScannerPicker by remember { mutableStateOf(false) }
    val scannerTarget by settings.scannerTarget.collectAsState()

    val updateState by appUpdater.state.collectAsState()
    // Permission and access checks ask the system (slow calls): read them when Settings opens
    // and again each time Vega comes back (after a permission screen), not on every redraw
    var resumeTick by remember { mutableStateOf(0) }
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) resumeTick++
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val notifAccessGranted = remember(resumeTick) { NotificationStore.isAccessGranted(context) }
    val accessibilityEnabled = remember(resumeTick) { LauncherAccessibilityService.isEnabled(context) }
    val calendarGranted = remember(resumeTick) { calendarRepository.hasPermission() }
    val activityGranted = remember(resumeTick) {
        android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.Q ||
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACTIVITY_RECOGNITION) ==
            android.content.pm.PackageManager.PERMISSION_GRANTED
    }

    // Glass style: see-through page and frosted cards over the wallpaper; the dialogs below stay solid
    val glass = rememberSheetGlass()
    MaybeGlass(glass) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = if (glass) Color.Transparent else MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    if (category != SettingsCategory.MENU) {
                        onSelectCategory(SettingsCategory.MENU)
                    } else {
                        onBack()
                    }
                }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = category.title,
                    style = MaterialTheme.typography.titleLarge
                )
            }

            AnimatedContent(
                targetState = category,
                transitionSpec = {
                    if (targetState != SettingsCategory.MENU && initialState == SettingsCategory.MENU) {
                        (slideInHorizontally(tween(160)) { it / 5 } + fadeIn(tween(150))) togetherWith
                            fadeOut(tween(100))
                    } else if (targetState == SettingsCategory.MENU && initialState != SettingsCategory.MENU) {
                        fadeIn(tween(150)) togetherWith
                            (slideOutHorizontally(tween(150)) { it / 5 } + fadeOut(tween(130)))
                    } else {
                        fadeIn(tween(140)) togetherWith fadeOut(tween(120))
                    }
                },
                label = "settings_category_nav"
            ) { activeCat ->
              Column(modifier = Modifier.fillMaxSize()) {
                // Sample folder for the live preview and the folder-icon preview further down
                val samplePreviewFolder = remember(folders) {
                    folders.firstOrNull() ?: HomeFolder(
                        id = "preview_folder",
                        name = "Work",
                        appKeys = emptyList(),
                        iconGlyph = FolderIconGlyph.FOLDER
                    )
                }
                if (activeCat == SettingsCategory.LOOK) {
                    // Section chips stay pinned while the settings below scroll
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                    AdaptiveChoiceRow(
                        title = null,
                        options = LookSubSection.entries,
                        selected = lookSubSection,
                        labelOf = { it.label },
                        onSelect = { lookSubSection = it },
                        horizontalPadding = 0.dp,
                        chipShape = CircleShape
                    )
                    }
                }
                val settingsBounce = rememberBounceOverscroll()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState(), overscrollEffect = settingsBounce)
                        .bounceOffset(settingsBounce)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    when (activeCat) {
                        SettingsCategory.MENU -> {
                            Surface(
                                shape = CircleShape,
                                color = if (glass) Color.Transparent
                                else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .then(if (glass) Modifier.glassPanel(CircleShape) else Modifier)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Box(
                                        modifier = Modifier.weight(1f),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        if (settingsSearchQuery.isEmpty()) {
                                            Text(
                                                text = "Search settings…",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
                                            )
                                        }
                                        BasicTextField(
                                            value = settingsSearchQuery,
                                            onValueChange = { settingsSearchQuery = it },
                                            singleLine = true,
                                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                                color = MaterialTheme.colorScheme.onSurface
                                            ),
                                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    if (settingsSearchQuery.isNotBlank()) {
                                        IconButton(
                                            onClick = { settingsSearchQuery = "" },
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Clear search",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            val q = settingsSearchQuery.trim().lowercase()
                            if (q.isNotEmpty()) {
                                val matches = remember(q) {
                                    SETTINGS_SEARCH_INDEX.filter {
                                        it.title.lowercase().contains(q) ||
                                            it.keywords.contains(q) ||
                                            it.category.title.lowercase().contains(q)
                                    }
                                }
                                SettingsSection("Matching Settings") {
                                    if (matches.isEmpty()) {
                                        Text(
                                            text = "No matching setting for \"$settingsSearchQuery\"",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(16.dp)
                                        )
                                    } else {
                                        matches.forEachIndexed { idx, entry ->
                                            SettingRow(
                                                title = entry.title,
                                                subtitle = "Open in ${entry.category.title}",
                                                onClick = {
                                                    settingsSearchQuery = ""
                                                    onSelectCategory(entry.category)
                                                }
                                            )
                                            if (idx < matches.lastIndex) {
                                                HorizontalDivider(
                                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (!isDefaultHome) {
                                Surface(
                                    onClick = onRequestDefaultHome,
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
                                        Text(
                                            text = "Set Vega Launcher as default home",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = "Tap to switch your home screen",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                        )
                                    }
                                }
                            }

                            val backupSubtitle = when (val u = updateState) {
                                is UpdateState.Available -> "Update available: v${u.release.version}"
                                is UpdateState.Downloading -> "Downloading update… ${(u.progress * 100).roundToInt()}%"
                                is UpdateState.Downloaded -> "Update v${u.release.version} ready to install"
                                else -> "Updates · JSON backup · v${BuildConfig.VERSION_NAME}"
                            }
                            MenuGroup("Personalize") {
                                CategoryMenuRow(
                                    icon = if (glass) Icons.Outlined.Home else Icons.Rounded.Home,
                                    title = "Home screen",
                                    subtitle = "Clock, status line, weather, music, widgets",
                                    onClick = { onSelectCategory(SettingsCategory.FEATURES) }
                                )
                                CategoryMenuRow(
                                    icon = if (glass) Icons.Outlined.Palette else Icons.Rounded.Palette,
                                    title = "Look",
                                    subtitle = "${themeMode.label} theme · text sizes · icons · button",
                                    onClick = {
                                        lookSubSection = LookSubSection.ALL
                                        onSelectCategory(SettingsCategory.LOOK)
                                    }
                                )
                                CategoryMenuRow(
                                    icon = if (glass) Icons.Outlined.Apps else Icons.Rounded.Apps,
                                    title = "Apps & folders",
                                    subtitle = "${favoriteApps.size} favorites · ${folders.size} folders · ${hiddenApps.size} hidden",
                                    showDivider = false,
                                    onClick = { onSelectCategory(SettingsCategory.HOME_APPS) }
                                )
                            }
                            MenuGroup("Behavior") {
                                CategoryMenuRow(
                                    icon = if (glass) Icons.Outlined.Notifications else Icons.Rounded.Notifications,
                                    title = "Notifications",
                                    subtitle = if (notifAccessGranted) "Unread dots & inline previews" else "Access off — tap to set up",
                                    onClick = { onSelectCategory(SettingsCategory.NOTIFICATIONS) }
                                )
                                CategoryMenuRow(
                                    icon = if (glass) Icons.Outlined.TouchApp else Icons.Rounded.TouchApp,
                                    title = "Gestures & animations",
                                    subtitle = "Home gestures, floating button, app animations",
                                    showDivider = false,
                                    onClick = { onSelectCategory(SettingsCategory.GESTURES) }
                                )
                            }
                            MenuGroup("System") {
                                CategoryMenuRow(
                                    icon = if (glass) Icons.Outlined.VerifiedUser else Icons.Rounded.VerifiedUser,
                                    title = "Permissions",
                                    subtitle = buildString {
                                        append(if (notifAccessGranted) "Notifications on" else "Notifications off")
                                        append(" · ")
                                        append(if (accessibilityEnabled) "Lock on" else "Lock off")
                                    },
                                    onClick = { onSelectCategory(SettingsCategory.PERMISSIONS) }
                                )
                                CategoryMenuRow(
                                    icon = if (glass) Icons.Outlined.Info else Icons.Rounded.Info,
                                    title = "About",
                                    subtitle = backupSubtitle,
                                    badge = updateState is UpdateState.Available || updateState is UpdateState.Downloaded,
                                    showDivider = false,
                                    onClick = { onSelectCategory(SettingsCategory.BACKUP) }
                                )
                            }
                        }

                        SettingsCategory.FEATURES -> {
                            SettingsSection("Clock") {
                                val formats = listOf(
                                    SettingsStore.CLOCK_FORMAT_SYSTEM to "System",
                                    SettingsStore.CLOCK_FORMAT_12H to "12h",
                                    SettingsStore.CLOCK_FORMAT_24H to "24h"
                                )
                                ChipRowSetting(
                                    title = "Time format",
                                    options = formats,
                                    selected = formats.first { it.first == clockFormatMode },
                                    labelOf = { it.second },
                                    onSelect = { settings.setClockFormatMode(it.first) }
                                )
                                ChipRowSetting(
                                    title = "Clock placement",
                                    options = HomeHeaderPosition.entries,
                                    selected = headerPosition,
                                    labelOf = { it.label },
                                    onSelect = settings::setHeaderPosition
                                )
                                SettingRow(
                                    title = "Clock style",
                                    subtitle = "${clockStyle.label} — tap to preview & pick",
                                    onClick = { showClockStylePicker = true }
                                )
                            }

                            SettingsSection("Status line") {
                                StatusPresetSettingRow(
                                    title = "Status icon theme",
                                    subtitle = statusIconTheme.label,
                                    onClick = { showStatusThemePicker = true },
                                    preview = {
                                        val isMono = statusIconTheme.isMonochrome || !weatherColorIcon
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            WeatherPresetIcon(
                                                code = 2,
                                                preset = statusIconTheme.weather,
                                                colorMode = weatherColorIcon && !statusIconTheme.isMonochrome,
                                                tint = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.size(if (isModernStatusPreset(statusIconTheme.weather.code)) 20.dp else 16.dp)
                                            )
                                            BatteryPresetIcon(
                                                percent = 78,
                                                isCharging = false,
                                                preset = statusIconTheme.battery,
                                                tint = MaterialTheme.colorScheme.onSurface,
                                                monochrome = isMono,
                                                modifier = if (isModernStatusPreset(statusIconTheme.battery.code)) Modifier.size(20.dp) else Modifier.size(width = 18.dp, height = 11.dp)
                                            )
                                            StepsPresetIcon(
                                                preset = statusIconTheme.steps,
                                                tint = if (isMono) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(if (isModernStatusPreset(statusIconTheme.steps.code)) 20.dp else 15.dp)
                                            )
                                        }
                                    }
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f))
                                SwitchSetting(
                                    title = "Color weather icons",
                                    subtitle = "Multi-color weather artwork (monochrome when off)",
                                    checked = weatherColorIcon,
                                    onCheckedChange = settings::setWeatherColorIcon
                                )
                                SwitchSetting(
                                    title = "Battery percentage",
                                    subtitle = "Shows compact battery % & charging status",
                                    checked = showBatteryInfo,
                                    onCheckedChange = settings::setShowBatteryInfo
                                )
                                if (showBatteryInfo) {
                                    ChipRowSetting(
                                        title = "Battery display",
                                        options = BatteryDisplayMode.entries,
                                        selected = batteryDisplayMode,
                                        labelOf = { it.label },
                                        onSelect = settings::setBatteryDisplayMode
                                    )
                                }
                                SwitchSetting(
                                    title = "Daily steps counter",
                                    subtitle = if (activityGranted) {
                                        "Shows today's on-device step count under the clock"
                                    } else {
                                        "Requests Physical Activity permission to count daily steps"
                                    },
                                    checked = showStepsInfo,
                                    onCheckedChange = { enabled ->
                                        settings.setShowStepsInfo(enabled)
                                        if (enabled && !activityGranted) {
                                            onRequestActivityPermission()
                                        }
                                    }
                                )
                                if (showStepsInfo) {
                                    SwitchSetting(
                                        title = "Goal ring on the steps icon",
                                        subtitle = if (stepGoalRing) "Fills towards your daily goal, solid when you reach it" else "Plain steps icon",
                                        checked = stepGoalRing,
                                        onCheckedChange = settings::setStepGoalRing
                                    )
                                }
                                ChipRowSetting(
                                    title = "Unplug reminder",
                                    options = listOf(0, 80, 90),
                                    selected = chargeLimit,
                                    labelOf = { if (it == 0) "Off" else "$it%" },
                                    onSelect = {
                                        settings.setChargeLimit(it)
                                        if (it > 0) askNotificationPermission()
                                    }
                                )
                                SwitchSetting(
                                    title = "Heat warning while charging",
                                    subtitle = "A notification when the battery passes 42 °C on the charger",
                                    checked = chargeHeatWarning,
                                    onCheckedChange = { enabled ->
                                        settings.setChargeHeatWarning(enabled)
                                        if (enabled) askNotificationPermission()
                                    }
                                )
                                StatusBarOrderSetting(
                                    order = statusOrder,
                                    onMove = settings::moveStatusItem
                                )
                            }

                            SettingsSection("Weather (Open-Meteo)") {
                                SwitchSetting(
                                    title = "Show weather line",
                                    subtitle = "Updates every ${weatherInterval}m in background",
                                    checked = showWeather,
                                    onCheckedChange = {
                                        settings.setShowWeather(it)
                                        weatherRepository.schedulePeriodicUpdates()
                                        if (it) scope.launch { weatherRepository.refreshNow() }
                                    }
                                )
                                if (showWeather) {
                                    SettingRow(
                                        title = "City",
                                        subtitle = weatherCity.ifBlank { "Tap to search city" },
                                        onClick = { showCitySearchDialog = true }
                                    )
                                    SwitchSetting(
                                        title = "Use device location",
                                        subtitle = "Optional coarse GPS for local weather",
                                        checked = weatherUseGps,
                                        onCheckedChange = { enabled ->
                                            settings.setWeatherUseGps(enabled)
                                            if (enabled) onRequestLocationPermission()
                                            scope.launch { weatherRepository.refreshNow() }
                                        }
                                    )
                                    SwitchSetting(
                                        title = "Fahrenheit (°F)",
                                        subtitle = if (weatherFahrenheit) "Showing °F" else "Showing °C",
                                        checked = weatherFahrenheit,
                                        onCheckedChange = settings::setWeatherUseFahrenheit
                                    )
                                    SwitchSetting(
                                        title = "Rain alert",
                                        subtitle = "\"Rain in about 40 min · 70%\" under the clock when rain is near",
                                        checked = rainAlert,
                                        onCheckedChange = { enabled ->
                                            settings.setRainAlert(enabled)
                                            if (enabled) scope.launch { weatherRepository.refreshForecast(maxAgeMs = 0L) }
                                        }
                                    )
                                    ChipRowSetting(
                                        title = "Refresh interval",
                                        options = listOf(30, 60),
                                        selected = weatherInterval,
                                        labelOf = { "${it}m" },
                                        onSelect = {
                                            settings.setWeatherRefreshMinutes(it)
                                            weatherRepository.schedulePeriodicUpdates()
                                        }
                                    )
                                }
                            }

                            SettingsSection("Calendar & Music") {
                                SwitchSetting(
                                    title = "Next alarm",
                                    subtitle = "Shows your next alarm under the clock, beside the calendar event",
                                    checked = showNextAlarm,
                                    onCheckedChange = settings::setShowNextAlarm
                                )
                                SwitchSetting(
                                    title = "Next calendar event",
                                    subtitle = if (calendarGranted) "Shows upcoming event under clock" else "Requests calendar read permission",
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
                                    title = "Holiday heads-up",
                                    subtitle = if (calendarGranted) "\"Tomorrow: Christmas\" the day before a holiday" else "Requests calendar read permission",
                                    checked = holidayHeadsUp && calendarGranted,
                                    onCheckedChange = { enabled ->
                                        settings.setHolidayHeadsUp(enabled)
                                        if (enabled && !calendarRepository.hasPermission()) {
                                            onRequestCalendarPermission()
                                        } else {
                                            scope.launch { calendarRepository.refresh(showCalendar) }
                                        }
                                    }
                                )
                                SwitchSetting(
                                    title = "Music controls (now playing)",
                                    subtitle = if (notifAccessGranted) "Shows playback controls when audio plays" else "Requires Notification Access in Permissions",
                                    checked = showMusic,
                                    onCheckedChange = { enabled ->
                                        settings.setShowMusicControls(enabled)
                                        if (enabled && !notifAccessGranted) {
                                            SystemActions.openNotificationListenerSettings(context)
                                        }
                                    }
                                )
                                if (showMusic) {
                                    SwitchSetting(
                                        title = "Music player background",
                                        subtitle = "Rounded pill behind the player; turn off for a clean, minimal line",
                                        checked = musicPillBackground,
                                        onCheckedChange = settings::setMusicPillBackground
                                    )
                                    SwitchSetting(
                                        title = "Album art",
                                        subtitle = "Show the song's cover in the music bar",
                                        checked = musicAlbumArt,
                                        onCheckedChange = settings::setMusicAlbumArt
                                    )
                                }
                            }

                            SettingsSection("Home Widgets") {
                                SettingRow(
                                    title = "Add Android widget",
                                    subtitle = "Pin a system or app widget (long-press on Home to edit)",
                                    onClick = onAddWidget
                                )
                                ChipRowSetting(
                                    title = "Default placement",
                                    options = WidgetPosition.entries,
                                    selected = widgetPos,
                                    labelOf = { it.label },
                                    onSelect = settings::setWidgetPosition
                                )
                                SwitchSetting(
                                    title = "Replace clock with widget",
                                    subtitle = "Hide Vega clock so your clock/weather widget takes over",
                                    checked = replaceClockWithWidget,
                                    onCheckedChange = settings::setReplaceClockWithWidget
                                )
                                SwitchSetting(
                                    title = "Fill screen width",
                                    subtitle = "Stretch widgets edge-to-edge on Home",
                                    checked = widgetFillScreen,
                                    onCheckedChange = settings::setWidgetFillScreen
                                )
                                SwitchSetting(
                                    title = "Stack multiple widgets",
                                    subtitle = "Swipe horizontally between widgets in one card",
                                    checked = stackWidgets,
                                    onCheckedChange = settings::setStackWidgets
                                )
                                widgets.forEach { w ->
                                    val label = remember(w.appWidgetId) {
                                        widgetHelper.getAppWidgetInfo(w.appWidgetId)
                                            ?.loadLabel(context.packageManager)
                                            ?: "Widget #${w.appWidgetId}"
                                    }
                                    val slotLabel = (w.position ?: widgetPos).label
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(label, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text("$slotLabel · ${w.heightDp} dp", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                        }

                        SettingsCategory.LOOK -> {
                            if (lookSubSection == LookSubSection.ALL || lookSubSection == LookSubSection.COLORS) {
                                SettingsSection("Colors & Theme") {
                                    ChipRowSetting(
                                        title = "Theme",
                                        options = ThemeMode.entries,
                                        selected = themeMode,
                                        labelOf = { it.label },
                                        onSelect = settings::setThemeMode
                                    )
                                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { settings.setDynamicColor(!dynamicColor) }
                                                .padding(horizontal = 16.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Monet wallpaper tint",
                                                    style = MaterialTheme.typography.bodyLarge
                                                )
                                                Spacer(Modifier.height(2.dp))
                                                Text(
                                                    text = "Off: use the color you pick below",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Spacer(Modifier.width(12.dp))
                                            Checkbox(
                                                checked = dynamicColor,
                                                onCheckedChange = settings::setDynamicColor
                                            )
                                        }
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f))
                                    }
                                    ThemeColorPicker(
                                        seedColor = seedColor,
                                        usingMonet = dynamicColor && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S,
                                        onPick = settings::setSeedColor,
                                        onCustom = { showColorPicker = true }
                                    )
                                    if (!dynamicColor || android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.S) {
                                        SwitchSetting(
                                            title = "Exact accent color (no tint)",
                                            subtitle = "Use the picked color as-is on neutral backgrounds instead of softened Material tones",
                                            checked = exactAccentColors,
                                            onCheckedChange = settings::setExactAccentColors
                                        )
                                    }
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f))
                                    SwitchSetting(
                                        title = "Pure black dark mode",
                                        subtitle = "AMOLED black surfaces in dark theme",
                                        checked = pureBlack,
                                        onCheckedChange = settings::setPureBlack
                                    )
                                    SwitchSetting(
                                        title = "Monochrome menus",
                                        subtitle = "Vega in greys; only the clock, status icons and the floating button keep your accent color",
                                        checked = monochromeMenus,
                                        onCheckedChange = settings::setMonochromeMenus
                                    )
                                    ChipRowSetting(
                                        title = "Sheet background",
                                        options = listOf(false, true),
                                        selected = sheetGlass,
                                        labelOf = { if (it) "Glass" else "Solid" },
                                        onSelect = settings::setSheetGlass
                                    )
                                    Text(
                                        text = "Glass: status sheets, the clock sheet, the Home menu, the floating button sheet and the drawer search are frosted and white, with Home blurred behind",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 10.dp)
                                    )
                                }
                                SettingsSection("Wallpaper & Display") {
                                    SwitchSetting(
                                        title = "Show system wallpaper",
                                        subtitle = "Transparent home over your wallpaper",
                                        checked = showWallpaper,
                                        onCheckedChange = settings::setShowWallpaper
                                    )
                                    if (showWallpaper) {
                                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                                            Text(
                                                text = "Wallpaper tint: ${(scrimAlpha * 100).roundToInt()}%",
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                            Slider(
                                                value = scrimAlpha,
                                                onValueChange = settings::setWallpaperScrimAlpha,
                                                valueRange = 0f..0.85f
                                            )
                                        }
                                    }
                                    SwitchSetting(
                                        title = "Hide status bar",
                                        subtitle = "Ultra-clean fullscreen look on Home",
                                        checked = hideStatusBar,
                                        onCheckedChange = settings::setHideStatusBar
                                    )
                                    SwitchSetting(
                                        title = "Auto-rotate",
                                        subtitle = if (autoRotate) "Launcher turns with the phone" else "Locked to portrait; the system rotate button stays hidden",
                                        checked = autoRotate,
                                        onCheckedChange = settings::setAutoRotate
                                    )
                                }
                            }

                            if (lookSubSection == LookSubSection.ALL || lookSubSection == LookSubSection.TEXT_CLOCK) {
                                SettingsSection("Text & Sizes") {
                                    ChipRowSetting(
                                        title = "Font family",
                                        options = AppFontFamily.entries,
                                        selected = fontFamily,
                                        labelOf = { it.label },
                                        onSelect = settings::setFontFamily
                                    )
                                    CompactSizeEditor(
                                        items = listOf(
                                            SizeEditorItem("Home apps", fontScale, settings::setFontScale, SettingsStore.MIN_FONT_SCALE..SettingsStore.MAX_FONT_SCALE),
                                            SizeEditorItem("Drawer apps", drawerFontScale, settings::setDrawerFontScale, SettingsStore.MIN_FONT_SCALE..SettingsStore.MAX_FONT_SCALE),
                                            SizeEditorItem("Clock", clockScale, settings::setClockScale, 0.70f..1.80f),
                                            // Weather, battery and steps share one size so the status line stays even
                                            SizeEditorItem("Status icons", weatherScale, { v -> settings.setWeatherScale(v); settings.setBatteryScale(v); settings.setStepsScale(v) }, SettingsStore.MIN_STATUS_SCALE..SettingsStore.MAX_STATUS_SCALE)
                                        )
                                    )
                                    ChipRowSetting(
                                        title = "Home alignment",
                                        options = HomeTextAlign.entries,
                                        selected = textAlign,
                                        labelOf = { it.label },
                                        onSelect = settings::setTextAlign
                                    )
                                }
                            }

                            if (lookSubSection == LookSubSection.ALL || lookSubSection == LookSubSection.ICONS) {
                                SettingsSection("Icons, Packs & Folder Theme") {
                                    val previewApps = remember(favoriteApps, allApps) {
                                        favoriteApps.ifEmpty { allApps }.take(3)
                                    }
                                    if (previewApps.isNotEmpty()) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                                        ) {
                                            previewApps.forEach { previewApp ->
                                                LazyAppIcon(
                                                    app = previewApp,
                                                    iconLoader = iconLoader,
                                                    packPackage = iconPackPackage,
                                                    size = iconSizeDp.dp,
                                                    monochromeTint = monochromeAppIcons,
                                                    iconThemeStyle = iconThemeStyle,
                                                    iconShape = iconShape
                                                )
                                            }
                                            LazyFolderIcon(
                                                folder = samplePreviewFolder,
                                                iconLoader = iconLoader,
                                                packPackage = iconPackPackage,
                                                size = iconSizeDp.dp,
                                                monochromeTint = monochromeAppIcons,
                                                iconThemeStyle = iconThemeStyle,
                                                iconShape = iconShape
                                            )
                                            Spacer(Modifier.weight(1f))
                                            Text(
                                                text = "${iconThemeStyle.label}\n${iconShape.label} · ${iconSizeDp} dp",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                textAlign = TextAlign.End
                                            )
                                        }
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f))
                                    }
                                    SwitchSetting(
                                        title = "Icons on home screen",
                                        subtitle = "Show app icons beside favorites (text-only when off)",
                                        checked = showHomeIcons,
                                        onCheckedChange = settings::setShowHomeIcons
                                    )
                                    SwitchSetting(
                                        title = "Icons in app drawer",
                                        subtitle = "Show app icons beside names in drawer (also toggleable from drawer)",
                                        checked = showDrawerIcons,
                                        onCheckedChange = settings::setShowDrawerIcons
                                    )
                                    SettingRow(
                                        title = "Icon pack",
                                        subtitle = iconPackPackage.ifBlank { "System default icons" },
                                        onClick = { showIconPackDialog = true }
                                    )
                                    ChipRowSetting(
                                        title = "Icon theme style",
                                        options = IconThemeStyle.entries,
                                        selected = iconThemeStyle,
                                        labelOf = { it.label },
                                        onSelect = settings::setIconThemeStyle
                                    )
                                    ChipRowSetting(
                                        title = "Icon shape",
                                        options = IconShape.entries,
                                        selected = iconShape,
                                        labelOf = { it.label },
                                        onSelect = settings::setIconShape
                                    )
                                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Icon size",
                                                style = MaterialTheme.typography.bodyLarge
                                            )
                                            Text(
                                                text = "$iconSizeDp dp",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Slider(
                                            value = iconSizeDp.toFloat(),
                                            onValueChange = { settings.setIconSizeDp(it.roundToInt()) },
                                            valueRange = 20f..44f,
                                            steps = 11
                                        )
                                    }
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f))
                                }
                            }

                            if (lookSubSection == LookSubSection.ALL || lookSubSection == LookSubSection.BUTTON) {
                                SettingsSection("Home Floating Button") {
                                    ChipRowSetting(
                                        title = "Button theme",
                                        options = HomeButtonStyle.entries,
                                        selected = homeButtonStyle,
                                        labelOf = { it.label },
                                        onSelect = settings::setHomeButtonStyle
                                    )
                                    ChipRowSetting(
                                        title = "Button icon",
                                        options = HomeButtonIcon.entries,
                                        selected = homeButtonIcon,
                                        labelOf = { it.label },
                                        onSelect = settings::setHomeButtonIcon
                                    )
                                    SettingRow(
                                        title = "Customize button actions",
                                        subtitle = "Set single tap, double tap, swipe up & swipe down",
                                        onClick = { onSelectCategory(SettingsCategory.GESTURES) }
                                    )
                                }
                            }
                        }

                        SettingsCategory.HOME_APPS -> {
                            SettingsSection("Favorites") {
                                SettingRow(
                                    title = "Reorder or remove favorites",
                                    subtitle = "${favoriteApps.size} apps · ${folders.size} folders",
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
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f))
                            }

                            SettingsSection("Home Folders") {
                                SettingRow(
                                    title = "Create folder",
                                    subtitle = "Group favorite apps & shortcuts with custom layout & pack icon",
                                    onClick = onCreateFolder
                                )
                                folders.forEach { folder ->
                                    val modeText = if (folder.useGrid) "Grid ${folder.gridColumns}×" else "List"
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onEditFolder(folder) }
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        LazyFolderIcon(
                                            folder = folder,
                                            iconLoader = iconLoader,
                                            packPackage = iconPackPackage,
                                            size = 32.dp,
                                            monochromeTint = monochromeAppIcons,
                                            iconThemeStyle = iconThemeStyle,
                                            iconShape = iconShape
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(text = folder.name, style = MaterialTheme.typography.bodyLarge)
                                            Text(
                                                text = "${folder.appKeys.size} apps · $modeText — tap to edit",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                                        )
                                    }
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f))
                                }
                            }

                            SettingsSection("App Drawer & Alphabet Wave") {
                                SwitchSetting(
                                    title = "Alphabet wave on home screen",
                                    subtitle = "Scrub right edge on Home to jump into any letter",
                                    checked = showHomeWave,
                                    onCheckedChange = settings::setShowHomeAlphabetWave
                                )
                                SwitchSetting(
                                    title = "Auto-open keyboard",
                                    subtitle = "Expand search and focus keyboard in drawer",
                                    checked = autoKeyboard,
                                    onCheckedChange = settings::setAutoKeyboardDrawer
                                )
                                SwitchSetting(
                                    title = "Mark new apps",
                                    subtitle = "A small dot beside apps installed in the last 2 days",
                                    checked = markNewApps,
                                    onCheckedChange = settings::setMarkNewApps
                                )
                                SwitchSetting(
                                    title = "Search settings pages",
                                    subtitle = "Typing \"wifi\" or \"battery\" also offers that system settings page",
                                    checked = searchSettings,
                                    onCheckedChange = settings::setSearchSettings
                                )
                                SwitchSetting(
                                    title = "Search contacts",
                                    subtitle = if (searchContacts && !ContactSearch.hasPermission(context)) {
                                        "Contacts permission needed: tap to allow"
                                    } else {
                                        "Drawer search also finds people in your contacts"
                                    },
                                    checked = searchContacts && ContactSearch.hasPermission(context),
                                    onCheckedChange = { enabled ->
                                        if (enabled && !ContactSearch.hasPermission(context)) {
                                            contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                                        } else {
                                            settings.setSearchContacts(enabled)
                                        }
                                    }
                                )
                                SettingRow(
                                    title = "Hide apps from app drawer",
                                    subtitle = if (hiddenApps.isEmpty()) "None hidden — tap to choose apps" else "${hiddenApps.size} hidden from drawer & Home",
                                    onClick = {
                                        if (lockHiddenApps) {
                                            com.quicklauncher.app.core.DeviceAuth.authenticate(
                                                context, "Hidden apps", "Confirm it's you to see your hidden apps"
                                            ) { showHiddenAppsDialog = true }
                                        } else {
                                            showHiddenAppsDialog = true
                                        }
                                    }
                                )
                                SwitchSetting(
                                    title = "Lock hidden apps",
                                    subtitle = if (com.quicklauncher.app.core.DeviceAuth.isDeviceSecure(context)) {
                                        "Fingerprint, face or PIN before the hidden-apps list opens"
                                    } else {
                                        "Set a screen lock on the phone first"
                                    },
                                    checked = lockHiddenApps,
                                    onCheckedChange = { enabled ->
                                        if (!com.quicklauncher.app.core.DeviceAuth.isDeviceSecure(context)) {
                                            android.widget.Toast.makeText(context, "Set a screen lock (PIN, pattern or password) first", android.widget.Toast.LENGTH_LONG).show()
                                        } else {
                                            // Changing the lock needs the lock too
                                            com.quicklauncher.app.core.DeviceAuth.authenticate(
                                                context, "Lock hidden apps", if (enabled) "Confirm to turn the lock on" else "Confirm to turn the lock off"
                                            ) { settings.setLockHiddenApps(enabled) }
                                        }
                                    }
                                )
                            }
                        }

                        SettingsCategory.NOTIFICATIONS -> {
                            SettingsSection("Notifications") {
                                if (!notifAccessGranted) {
                                    SettingRow(
                                        title = "Enable Notification Access",
                                        subtitle = "Needed locally on-device for unread dots & home previews",
                                        onClick = { SystemActions.openNotificationListenerSettings(context) }
                                    )
                                }
                                SwitchSetting(
                                    title = "Unread dots beside apps",
                                    subtitle = "Shows a subtle dot next to apps with notifications",
                                    checked = showBadges,
                                    onCheckedChange = settings::setShowNotificationBadges
                                )
                                SwitchSetting(
                                    title = "Home notification previews",
                                    subtitle = "Shows latest unread message inline on home",
                                    checked = showNotifPreview,
                                    onCheckedChange = settings::setShowNotificationPreview
                                )
                                if (showNotifPreview) {
                                    SettingRow(
                                        title = "Selected preview apps",
                                        subtitle = if (notifPreviewApps.isEmpty()) "All favorite apps" else "${notifPreviewApps.size} selected",
                                        onClick = { showNotifAppsDialog = true }
                                    )
                                }
                            }

                        }

                        SettingsCategory.GESTURES -> {
                            // 1. Gestures on empty Home space
                            SettingsSection("Home screen gestures") {
                                GestureTrigger.entries.filter { !it.isHomeButton }.forEach { trigger ->
                                    val binding = gestures[trigger] ?: GestureBinding(GestureActionType.NONE)
                                    SettingRow(
                                        title = trigger.label,
                                        subtitle = gestureBindingSummary(binding, allApps),
                                        onClick = { editingGesture = trigger }
                                    )
                                }
                            }
                            // 2. Gestures on the floating button
                            SettingsSection("Floating button gestures") {
                                GestureTrigger.entries.filter { it.isHomeButton }.forEach { trigger ->
                                    val binding = gestures[trigger] ?: GestureBinding(GestureActionType.NONE)
                                    SettingRow(
                                        title = trigger.label.removePrefix("Button ").replaceFirstChar { it.uppercase() },
                                        subtitle = gestureBindingSummary(binding, allApps),
                                        onClick = { editingGesture = trigger }
                                    )
                                }
                                SettingRow(
                                    title = "Button icon & style",
                                    subtitle = "${homeButtonIcon.label} · ${homeButtonStyle.label}",
                                    onClick = { onSelectCategory(SettingsCategory.LOOK) }
                                )
                                SettingRow(
                                    title = "QR scanner",
                                    subtitle = "Opened by the Scan barcode / QR action: " +
                                        com.quicklauncher.app.core.BarcodeScanner.labelFor(context, scannerTarget),
                                    onClick = { showScannerPicker = true }
                                )
                            }
                            // 3. How apps open and how Home comes back
                            SettingsSection("App animations") {
                                ChipRowSetting(
                                    title = "Opening an app",
                                    options = OpenAnimation.entries,
                                    selected = openAnimation,
                                    labelOf = { it.label },
                                    onSelect = settings::setOpenAnimation
                                )
                                ChipRowSetting(
                                    title = "Coming back to Home",
                                    options = CloseAnimation.entries,
                                    selected = closeAnimation,
                                    labelOf = { it.label },
                                    onSelect = settings::setCloseAnimation
                                )
                                Text(
                                    text = "System default keeps your phone's own animations. When an app closes, your phone still moves the app window its own way; the second choice sets how Vega's Home comes back.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                )
                            }
                        }

                        SettingsCategory.PERMISSIONS -> {
                            SettingsSection("Access & Services") {
                                PermissionRow(
                                    title = "Default home app",
                                    description = "Makes Vega Launcher open whenever you press the Home button.",
                                    granted = isDefaultHome,
                                    onClick = onRequestDefaultHome
                                )
                                PermissionRow(
                                    title = "Notification access",
                                    description = "Used strictly on-device for unread dots, inline notification previews, and music playback controls.",
                                    granted = notifAccessGranted,
                                    onClick = { SystemActions.openNotificationListenerSettings(context) }
                                )
                                PermissionRow(
                                    title = "Accessibility service (screen lock)",
                                    description = "Used only to lock the screen on double-tap without touching the power button. Never reads screen content.",
                                    granted = accessibilityEnabled,
                                    onClick = { SystemActions.openAccessibilitySettings(context) }
                                )
                                PermissionRow(
                                    title = "Location (optional weather)",
                                    description = "Coarse location for automatic local weather. You can also search your city manually.",
                                    granted = false,
                                    statusOverride = if (weatherUseGps) "Enabled" else "Optional",
                                    onClick = onRequestLocationPermission
                                )
                                PermissionRow(
                                    title = "Calendar (optional next event)",
                                    description = "Reads your upcoming event title and time to show under the clock.",
                                    granted = calendarGranted,
                                    onClick = onRequestCalendarPermission
                                )
                                PermissionRow(
                                    title = "Physical activity (daily steps)",
                                    description = "On-device step counter shown compactly under the clock.",
                                    granted = activityGranted,
                                    onClick = onRequestActivityPermission
                                )
                            }
                        }

                        SettingsCategory.BACKUP -> {
                            SettingsSection("App") {
                                val updateSubtitle = when (val u = updateState) {
                                    is UpdateState.Idle -> "Tap to check GitHub Releases for a newer version"
                                    is UpdateState.Checking -> "Checking for updates…"
                                    is UpdateState.UpToDate -> "Up to date (v${BuildConfig.VERSION_NAME})"
                                    is UpdateState.Available -> "v${u.release.version} available. Tap to download"
                                    is UpdateState.Downloading -> if (u.connecting) "Connecting…" else "Downloading v${u.release.version} (${(u.progress * 100).roundToInt()}%)"
                                    is UpdateState.Downloaded -> "v${u.release.version} downloaded. Tap to install"
                                    is UpdateState.Installing -> "Installing v${u.release.version}…"
                                    is UpdateState.Error -> u.message
                                }
                                SettingRow(
                                    title = "Check for updates",
                                    subtitle = updateSubtitle,
                                    onClick = {
                                        showUpdateDialog = true
                                        val cur = updateState
                                        if (cur is UpdateState.Idle || cur is UpdateState.UpToDate || (cur is UpdateState.Error && cur.release == null)) {
                                            appUpdater.checkForUpdate()
                                        }
                                    }
                                )
                                SwitchSetting(
                                    title = "Check for updates daily",
                                    subtitle = "Quietly once a day; a dot on Settings when a new version is ready",
                                    checked = autoUpdateCheck,
                                    onCheckedChange = settings::setAutoUpdateCheck
                                )
                                var frameWatchOn by remember { mutableStateOf(com.quicklauncher.app.core.FrameWatch.isOn(context)) }
                                val frameStats by com.quicklauncher.app.core.FrameWatch.stats.collectAsState()
                                SwitchSetting(
                                    title = "Performance check",
                                    subtitle = if (frameWatchOn) "Counting slow frames on each screen while you use Vega"
                                    else "Logs slow (stuttering) frames per screen, to find where Vega is not smooth",
                                    checked = frameWatchOn,
                                    onCheckedChange = { on ->
                                        frameWatchOn = on
                                        val w = with(com.quicklauncher.app.core.DeviceAuth) { context.findActivity() }?.window
                                        com.quicklauncher.app.core.FrameWatch.setOn(context, on, w)
                                    }
                                )
                                if (frameWatchOn) {
                                    SettingRow(
                                        title = "Slow frames · tap to reset",
                                        subtitle = if (frameStats.isEmpty()) {
                                            "Nothing counted yet. Use Vega as usual and come back later"
                                        } else {
                                            frameStats.entries.sortedByDescending { it.value.frames }.joinToString("\n") { (name, s) ->
                                                val pct = if (s.frames > 0) s.slow * 100.0 / s.frames else 0.0
                                                "$name: ${s.slow} slow of ${s.frames} (" +
                                                    String.format(java.util.Locale.getDefault(), "%.1f", pct) +
                                                    "%) · worst ${s.worstMs} ms"
                                            }
                                        },
                                        onClick = { com.quicklauncher.app.core.FrameWatch.reset() }
                                    )
                                }
                                SettingRow(
                                    title = "What's new",
                                    subtitle = "Changes in v${BuildConfig.VERSION_NAME}",
                                    onClick = { showWhatsNewSheet = true }
                                )
                                SettingRow(
                                    title = "Welcome guide",
                                    subtitle = "Replay onboarding tour & quick setup",
                                    onClick = {
                                        settings.setOnboardingDone(false)
                                        onBack()
                                    }
                                )
                            }
                            SettingsSection("Backup & restore") {
                                SettingRow(
                                    title = "Export settings backup (JSON)",
                                    subtitle = "Saves favorites, hidden apps, custom names, gestures & look",
                                    onClick = onExportBackup
                                )
                                SettingRow(
                                    title = "Restore settings backup (JSON)",
                                    subtitle = "Load a previously exported Vega Launcher JSON file",
                                    onClick = onImportBackup
                                )
                                val backupFolder = autoBackupUri?.let { u ->
                                    runCatching {
                                        android.provider.DocumentsContract.getTreeDocumentId(android.net.Uri.parse(u))
                                            .substringAfter(':').ifBlank { "Internal storage" }
                                    }.getOrNull() ?: "chosen folder"
                                }
                                SettingRow(
                                    title = "Weekly backup",
                                    subtitle = if (backupFolder == null) {
                                        "Off. Tap to choose a folder; Vega saves a copy there every week"
                                    } else {
                                        "Every week to $backupFolder" + if (lastAutoBackupMs > 0) {
                                            " · last " + java.text.SimpleDateFormat("d MMM", java.util.Locale.getDefault()).format(java.util.Date(lastAutoBackupMs))
                                        } else ""
                                    },
                                    onClick = { runCatching { backupFolderLauncher.launch(null) } }
                                )
                                if (backupFolder != null) {
                                    SettingRow(
                                        title = "Back up now",
                                        subtitle = "Keeps the newest 5 backups in the folder",
                                        onClick = { runBackupNow() }
                                    )
                                    SettingRow(
                                        title = "Turn off weekly backup",
                                        subtitle = "Backups already saved stay in the folder",
                                        onClick = {
                                            autoBackupUri?.let { u ->
                                                runCatching {
                                                    context.contentResolver.releasePersistableUriPermission(
                                                        android.net.Uri.parse(u),
                                                        android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                                                    )
                                                }
                                            }
                                            settings.setAutoBackupUri(null)
                                            com.quicklauncher.app.core.AutoBackup.schedule(context)
                                        }
                                    )
                                }
                            }
                            AboutFooter()
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
              }
            }
        }
    }
    }

    if (showColorPicker) {
        ColorPickerDialog(
            initialArgb = seedColor,
            onDismiss = { showColorPicker = false },
            onPick = { settings.setSeedColor(it) }
        )
    }

    if (showWhatsNewSheet) {
        WhatsNewSheet(onDismiss = { showWhatsNewSheet = false })
    }

    // Bottom-sliding in-app update sheet: Download → Downloaded (Install button) → Android's prompt
    if (showUpdateDialog) {
        val release: AppReleaseInfo? = updateState.release
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        fun mb(bytes: Long) = String.format(java.util.Locale.US, "%.1f", bytes / (1024f * 1024f))

        ModalBottomSheet(
            // Always closable: a download keeps going and the Settings row shows its progress
            onDismissRequest = { showUpdateDialog = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 22.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when (updateState) {
                                is UpdateState.Checking -> "Checking for updates…"
                                is UpdateState.UpToDate -> "You're up to date"
                                is UpdateState.Available -> "Update available"
                                is UpdateState.Downloading -> "Downloading update"
                                is UpdateState.Downloaded -> "Ready to install"
                                is UpdateState.Installing -> "Installing…"
                                is UpdateState.Error -> if (release != null) "Update v${release.version}" else "Update check"
                                UpdateState.Idle -> "Check for updates"
                            },
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (release != null) {
                            val sizeMb = if (release.apkSizeBytes > 0) " · ${mb(release.apkSizeBytes)} MB" else ""
                            Text(
                                text = "v${BuildConfig.VERSION_NAME} → v${release.version}$sizeMb",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    IconButton(onClick = { showUpdateDialog = false }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Two steps, so it is always clear what happens next
                val step = when (updateState) {
                    is UpdateState.Available, is UpdateState.Downloading -> 1
                    is UpdateState.Downloaded, is UpdateState.Installing -> 2
                    else -> 0
                }
                if (step > 0) UpdateSteps(step = step, downloading = updateState is UpdateState.Downloading)

                if (release != null && release.notes.isNotBlank() &&
                    (updateState is UpdateState.Available || updateState is UpdateState.Downloading || updateState is UpdateState.Downloaded)
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 260.dp)
                    ) {
                        FormattedChangelogNotes(
                            notes = release.notes,
                            modifier = Modifier
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp)
                        )
                    }
                }

                when (val u = updateState) {
                    is UpdateState.Checking -> {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        Text(
                            text = "Contacting GitHub Releases…",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    is UpdateState.UpToDate -> {
                        Text(
                            text = "Vega Launcher v${BuildConfig.VERSION_NAME} is the latest release.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        UpdateSheetButton(text = "Check again", onClick = { appUpdater.checkForUpdate() })
                    }
                    is UpdateState.Available -> {
                        UpdateSheetButton(
                            text = "Download v${u.release.version}",
                            icon = Icons.Rounded.Download,
                            onClick = { appUpdater.download(u.release) }
                        )
                    }
                    is UpdateState.Downloading -> {
                        val shown by androidx.compose.animation.core.animateFloatAsState(
                            targetValue = u.progress,
                            animationSpec = tween(durationMillis = 200),
                            label = "update_progress"
                        )
                        if (u.connecting || u.bytesTotal <= 0) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        } else {
                            LinearProgressIndicator(progress = { shown }, modifier = Modifier.fillMaxWidth())
                        }
                        // Seconds while connecting, megabytes and speed while downloading
                        var nowMs by remember { androidx.compose.runtime.mutableLongStateOf(android.os.SystemClock.elapsedRealtime()) }
                        LaunchedEffect(u.connecting) {
                            while (u.connecting) {
                                nowMs = android.os.SystemClock.elapsedRealtime()
                                kotlinx.coroutines.delay(500)
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = when {
                                    u.connecting -> "Connecting to GitHub… ${((nowMs - u.startedAtMs) / 1000L).coerceAtLeast(0L)}s"
                                    u.bytesTotal > 0 -> "${(u.progress * 100).roundToInt()}% · ${mb(u.bytesDone)} of ${mb(u.bytesTotal)} MB" +
                                        if (u.bytesPerSecond > 0) " · ${mb(u.bytesPerSecond)} MB/s" else ""
                                    else -> "${mb(u.bytesDone)} MB downloaded"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = { appUpdater.cancelDownload() }) { Text("Cancel") }
                        }
                    }
                    is UpdateState.Downloaded -> {
                        LinearProgressIndicator(progress = { 1f }, modifier = Modifier.fillMaxWidth())
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Download complete · ${mb(u.sizeBytes)} MB",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = u.note ?: "Tap Install, then confirm Update in Android's prompt. The launcher restarts by itself.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        UpdateSheetButton(
                            text = "Install v${u.release.version}",
                            onClick = { appUpdater.install(u.release) }
                        )
                    }
                    is UpdateState.Installing -> {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        Text(
                            text = "Confirm Update in Android's prompt. The launcher closes and reopens on the new version.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = { appUpdater.install(u.release) },
                            shape = CircleShape,
                            modifier = Modifier.fillMaxWidth().height(46.dp)
                        ) { Text("Prompt didn't appear? Open it again") }
                    }
                    is UpdateState.Error -> {
                        Text(
                            text = u.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                        val r = u.release
                        if (r != null) {
                            UpdateSheetButton(text = "Try again", onClick = { appUpdater.download(r) })
                        } else {
                            UpdateSheetButton(text = "Check again", onClick = { appUpdater.checkForUpdate() })
                        }
                    }
                    UpdateState.Idle -> {
                        Text(
                            text = "Current version: v${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        UpdateSheetButton(text = "Check now", onClick = { appUpdater.checkForUpdate() })
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }

    // Reorder favorites dialog
    if (showReorderFavorites) {
        val favKeys by settings.favorites.collectAsState()
        val byKey = remember(allApps) { allApps.associateBy { it.componentKey } }
        val foldersById = remember(folders) { folders.associateBy { it.id } }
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
                            val isFolder = HomeFolder.isFolderToken(key)
                            val folder = if (isFolder) foldersById[HomeFolder.folderIdFromToken(key)] else null
                            val label = if (isFolder) {
                                folder?.name ?: "Folder"
                            } else {
                                byKey[key]?.displayLabel ?: key
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isFolder && folder != null) {
                                    LazyFolderIcon(
                                        folder = folder,
                                        iconLoader = iconLoader,
                                        packPackage = iconPackPackage,
                                        size = 22.dp,
                                        monochromeTint = monochromeAppIcons,
                                        iconThemeStyle = iconThemeStyle,
                                        iconShape = iconShape
                                    )
                                    Spacer(Modifier.width(10.dp))
                                } else if (isFolder) {
                                    Icon(
                                        imageVector = Icons.Rounded.Folder,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                }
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

    // Searchable Hide / Unhide Apps from App Drawer dialog
    if (showHiddenAppsDialog) {
        var hideSearch by remember { mutableStateOf("") }
        val sortedApps = remember(allApps, hiddenApps, hideSearch) {
            val base = if (hideSearch.isBlank()) allApps else allApps.filter {
                it.displayLabel.contains(hideSearch, ignoreCase = true)
            }
            base.sortedByDescending { hiddenApps.contains(it.componentKey) }
        }
        AlertDialog(
            onDismissRequest = { showHiddenAppsDialog = false },
            title = { Text("Hide apps from drawer") },
            text = {
                Column(modifier = Modifier.heightIn(max = 420.dp)) {
                    OutlinedTextField(
                        value = hideSearch,
                        onValueChange = { hideSearch = it },
                        singleLine = true,
                        placeholder = { Text("Search installed apps…") },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(modifier = Modifier.heightIn(max = 310.dp)) {
                        items(sortedApps, key = { it.componentKey }) { app ->
                            val isHidden = hiddenApps.contains(app.componentKey)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { settings.setAppHidden(app.componentKey, !isHidden) }
                                    .padding(vertical = 4.dp, horizontal = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isHidden,
                                    onCheckedChange = { nowHidden -> settings.setAppHidden(app.componentKey, nowHidden) }
                                )
                                LazyAppIcon(
                                    app = app,
                                    iconLoader = iconLoader,
                                    packPackage = iconPackPackage,
                                    size = 24.dp,
                                    monochromeTint = monochromeAppIcons,
                                    iconThemeStyle = iconThemeStyle,
                                    iconShape = iconShape
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = app.displayLabel,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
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

    if (showScannerPicker) {
        // Every scanner found on this phone; the phone's default (Quick Settings tile) is marked
        val scannerOptions = remember { com.quicklauncher.app.core.BarcodeScanner.availableOptions(context) }
        AlertDialog(
            onDismissRequest = { showScannerPicker = false },
            title = { Text("QR scanner") },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 380.dp)) {
                    items(scannerOptions.size) { i ->
                        val opt = scannerOptions[i]
                        val isSel = opt.key == scannerTarget
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    settings.setScannerTarget(opt.key)
                                    showScannerPicker = false
                                }
                                .padding(horizontal = 8.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = opt.label,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            if (isSel) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showScannerPicker = false
                    com.quicklauncher.app.core.BarcodeScanner.scan(context, scannerTarget)
                }) { Text("Test") }
            },
            dismissButton = {
                TextButton(onClick = { showScannerPicker = false }) { Text("Close") }
            }
        )
    }

    if (showClockStylePicker) {
        ClockStylePickerDialog(
            current = clockStyle,
            clockFormatMode = clockFormatMode,
            onSelect = { chosen ->
                settings.setClockStyle(chosen)
                showClockStylePicker = false
            },
            onDismiss = { showClockStylePicker = false }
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
            title = {
                Column {
                    Text("Preview notifications", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = if (notifPreviewApps.isEmpty()) "Pick the apps whose messages show on Home"
                        else "${notifPreviewApps.size} selected",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            text = {
                Column {
                    // Compact search pill instead of a tall outlined field
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                                if (filterText.isEmpty()) {
                                    Text(
                                        text = "Filter apps…",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                BasicTextField(
                                    value = filterText,
                                    onValueChange = { filterText = it },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        color = MaterialTheme.colorScheme.onSurface
                                    ),
                                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    // Icon, name and a small checkbox on the right: about 44 dp a row
                    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 0.dp) {
                        LazyColumn(modifier = Modifier.heightIn(max = 380.dp)) {
                            items(filtered, key = { it.componentKey }) { app ->
                                val checked = notifPreviewApps.contains(app.packageName)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { settings.toggleNotificationPreviewApp(app.packageName) }
                                        .padding(horizontal = 4.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    LazyAppIcon(
                                        app = app,
                                        iconLoader = iconLoader,
                                        packPackage = iconPackPackage,
                                        size = 26.dp,
                                        monochromeTint = monochromeAppIcons,
                                        iconThemeStyle = iconThemeStyle,
                                        iconShape = iconShape
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text = app.displayLabel,
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Checkbox(
                                        checked = checked,
                                        onCheckedChange = { settings.toggleNotificationPreviewApp(app.packageName) }
                                    )
                                }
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

    // Gesture action dialog (plain action, launch app, or an app's shortcut)
    editingGesture?.let { trigger ->
        GestureActionDialog(
            trigger = trigger,
            allApps = allApps,
            onDismiss = { editingGesture = null },
            onSet = { binding -> settings.setGesture(trigger, binding) }
        )
    }

    if (showStatusThemePicker) {
        StatusIconPresetPickerDialog(
            title = "Status icon themes",
            items = StatusIconTheme.entries,
            selected = statusIconTheme,
            labelOf = { it.label },
            onSelect = { chosen ->
                settings.setStatusIconTheme(chosen)
                showStatusThemePicker = false
            },
            onDismiss = { showStatusThemePicker = false },
            preview = { theme -> StatusThemePreview(theme, weatherColorIcon) }
        )
    }
}

@Composable
private fun CategoryMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    showDivider: Boolean = true,
    badge: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val glass = rememberSheetGlass()
        Surface(
            shape = CircleShape,
            color = if (glass) Color.White.copy(alpha = 0.08f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
            border = if (glass) androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)) else null,
            modifier = Modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium)
                )
                if (badge) {
                    // A new version is ready
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.error)
                    )
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
        )
    }
    if (showDivider) {
        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
            modifier = Modifier.padding(start = 68.dp)
        )
    }
}

@Composable
private fun PermissionRow(
    title: String,
    description: String,
    granted: Boolean,
    statusOverride: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.width(10.dp))
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = if (granted) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            }
        ) {
            Text(
                text = statusOverride ?: if (granted) "Granted" else "Off",
                style = MaterialTheme.typography.labelSmall,
                color = if (granted) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
}

@Composable
private fun MenuGroup(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) = SettingsSection(title, content)

/**
 * A titled group of settings on a soft rounded card. Rows draw their own bottom divider, so the
 * card hides the last 1 dp: the final row's divider is clipped instead of showing at the edge.
 */
@Composable
private fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    val glass = rememberSheetGlass()
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = if (glass) Color.White.copy(alpha = 0.64f) else MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 8.dp)
        )
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = if (glass) Color.Transparent else MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier
                .fillMaxWidth()
                .then(if (glass) Modifier.glassPanel(RoundedCornerShape(22.dp)) else Modifier)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clipToBounds()
                    .layout { measurable, constraints ->
                        val placeable = measurable.measure(constraints)
                        val trim = 1.dp.roundToPx()
                        val h = (placeable.height - trim).coerceAtLeast(0)
                        layout(placeable.width, h) { placeable.place(0, 0) }
                    },
                content = content
            )
        }
    }
}

internal data class SizeEditorItem(
    val label: String,
    val value: Float,
    val onChange: (Float) -> Unit,
    val range: ClosedFloatingPointRange<Float>
)

/** One slider for several size settings: pick an item chip, then drag. Keeps the Look page short. */
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
internal fun CompactSizeEditor(items: List<SizeEditorItem>) {
    var selected by remember { mutableIntStateOf(0) }
    val item = items[selected.coerceIn(0, items.lastIndex)]
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
        Text(text = "Sizes", style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items.forEachIndexed { idx, entry ->
                FilterChip(
                    selected = idx == selected,
                    onClick = { selected = idx },
                    label = { Text("${entry.label} ${(entry.value * 100).roundToInt()}%", maxLines = 1) },
                    shape = CircleShape
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = item.label,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.width(92.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Slider(
                value = item.value,
                onValueChange = item.onChange,
                valueRange = item.range,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = { item.onChange(1f.coerceIn(item.range)) }) {
                Text("Reset")
            }
        }
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f))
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
private fun SizeSliderSetting(
    title: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = "${(value * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange
        )
    }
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
    // Chips when they fit on one line, otherwise a dropdown: never a sideways-scrolling row
    AdaptiveChoiceRow(title = title, options = options, selected = selected, labelOf = labelOf, onSelect = onSelect)
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
}

@Composable
internal fun FormattedChangelogNotes(
    notes: String,
    modifier: Modifier = Modifier
) {
    val lines = remember(notes) {
        notes.lines()
            .map { it.trimEnd() }
            .filter { it.isNotBlank() && !it.startsWith("> Note: Built with debug signing") }
    }
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        lines.forEach { raw ->
            val trimmed = raw.trimStart()
            when {
                trimmed.startsWith("### ") || trimmed.startsWith("## ") -> {
                    val heading = trimmed.removePrefix("### ").removePrefix("## ").replace("**", "").trim()
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = heading,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                trimmed.startsWith("- ") || trimmed.startsWith("* ") -> {
                    val body = trimmed.drop(2).trim()
                    val annotated = buildAnnotatedString {
                        val parts = body.split("**")
                        parts.forEachIndexed { idx, segment ->
                            if (idx % 2 == 1) {
                                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)) {
                                    append(segment)
                                }
                            } else {
                                append(segment)
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "•",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                        Text(
                            text = annotated,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                else -> {
                    val clean = trimmed.replace("**", "")
                    Text(
                        text = clean,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
internal fun ClockStylePickerDialog(
    current: ClockStyle,
    clockFormatMode: Int,
    onSelect: (ClockStyle) -> Unit,
    onDismiss: () -> Unit
) {
    val sampleNow = remember { System.currentTimeMillis() }
    val styles = remember { ClockStyle.entries }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Clock styles") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                styles.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { style ->
                            val selected = style == current
                            Surface(
                                onClick = { onSelect(style) },
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                },
                                border = if (selected) {
                                    BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                                } else {
                                    BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(68.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            AccentTheme { ClockHeader(
                                                nowMs = sampleNow,
                                                style = style,
                                                clockFormatMode = clockFormatMode,
                                                scale = 0.85f,
                                                textAlign = TextAlign.Center,
                                                onClockClick = {},
                                                onDateClick = {},
                                                compactPreview = true
                                            ) }
                                        }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = style.label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        if (pair.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun StatusPresetSettingRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    preview: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.width(12.dp))
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier
                .widthIn(min = 38.dp)
                .heightIn(min = 34.dp)
        ) {
            Box(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                preview()
            }
        }
        Spacer(Modifier.width(4.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
        )
    }
}

@Composable
private fun StatusBarOrderSetting(
    order: List<StatusItemType>,
    onMove: (Int, Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(
            text = "Status bar order",
            style = MaterialTheme.typography.bodyLarge
        )
        Text(
            text = "Tap arrows to arrange Weather, Battery, and Steps left-to-right",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            order.forEachIndexed { idx, item ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${idx + 1}. ${item.label}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { if (idx > 0) onMove(idx, idx - 1) },
                                enabled = idx > 0,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Move left",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            IconButton(
                                onClick = { if (idx < order.lastIndex) onMove(idx, idx + 1) },
                                enabled = idx < order.lastIndex,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = "Move right",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun <T> StatusIconPresetPickerDialog(
    title: String,
    items: List<T>,
    selected: T,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
    preview: @Composable (T) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { item ->
                            val isSelected = item == selected
                            Surface(
                                onClick = { onSelect(item) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                },
                                border = if (isSelected) {
                                    BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                                } else {
                                    BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp, horizontal = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier.height(30.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        preview(item)
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = labelOf(item),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        if (pair.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}




/** Bottom of Settings > About: GitHub mark (opens the project page), version and author. */
@Composable
private fun AboutFooter() {
    val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 18.dp, bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .clickable { runCatching { uriHandler.openUri(VEGA_GITHUB_URL) } }
                .semantics { contentDescription = "Open Vega Launcher on GitHub" },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = androidx.compose.ui.res.painterResource(com.quicklauncher.app.R.drawable.ic_github_mark),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Vega Launcher v${BuildConfig.VERSION_NAME}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Made by Abhi-DBZ · open source on GitHub",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private const val VEGA_GITHUB_URL = "https://github.com/Abhi-DBZ/Vega-Launcher"

/** Full-width pill button used by the update sheet. */
@Composable
private fun UpdateSheetButton(text: String, onClick: () -> Unit, icon: androidx.compose.ui.graphics.vector.ImageVector? = null) {
    Button(
        onClick = onClick,
        shape = CircleShape,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text = text, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
    }
}

/** "1 Download — 2 Install" with the current step filled and finished steps ticked. */
@Composable
private fun UpdateSteps(step: Int, downloading: Boolean) {
    val cs = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        listOf("Download", "Install").forEachIndexed { i, label ->
            val n = i + 1
            val done = n < step
            val current = n == step
            if (i > 0) {
                Box(
                    Modifier
                        .weight(1f)
                        .padding(horizontal = 10.dp)
                        .height(2.dp)
                        .background(if (step > 1) cs.primary else cs.outlineVariant, CircleShape)
                )
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(24.dp)
                    .background(if (done || current) cs.primary else cs.surfaceContainerHighest, CircleShape)
            ) {
                if (done) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = cs.onPrimary,
                        modifier = Modifier.size(15.dp)
                    )
                } else {
                    Text(
                        text = "$n",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (current) cs.onPrimary else cs.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (n == 1 && downloading) "Downloading" else label,
                style = MaterialTheme.typography.labelLarge,
                color = if (current) cs.onSurface else cs.onSurfaceVariant
            )
        }
    }
}

/** Weather, battery and steps icons of one status icon theme, for the theme pickers. */
@Composable
internal fun StatusThemePreview(theme: StatusIconTheme, weatherColorIcon: Boolean) {
    AccentTheme {
            val isMono = theme.isMonochrome || !weatherColorIcon
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                WeatherPresetIcon(
                    code = 2,
                    preset = theme.weather,
                    colorMode = !isMono,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(if (isModernStatusPreset(theme.weather.code)) 24.dp else 20.dp)
                )
                BatteryPresetIcon(
                    percent = 78,
                    isCharging = false,
                    preset = theme.battery,
                    tint = MaterialTheme.colorScheme.onSurface,
                    monochrome = isMono,
                    modifier = if (isModernStatusPreset(theme.battery.code)) Modifier.size(24.dp) else Modifier.size(width = 22.dp, height = 14.dp)
                )
                StepsPresetIcon(
                    preset = theme.steps,
                    tint = if (isMono) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(if (isModernStatusPreset(theme.steps.code)) 24.dp else 19.dp)
                )
            }
    }
}
