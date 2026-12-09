package com.quicklauncher.app

import android.Manifest
import android.app.ActivityOptions
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Intent
import android.graphics.Rect
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.quicklauncher.app.core.LaunchOrigin
import com.quicklauncher.app.core.SystemActions
import com.quicklauncher.app.data.AppEntry
import com.quicklauncher.app.data.CloseAnimation
import com.quicklauncher.app.data.GestureActionType
import com.quicklauncher.app.data.GestureTrigger
import com.quicklauncher.app.data.HomeFolder
import com.quicklauncher.app.data.OpenAnimation
import com.quicklauncher.app.service.NotificationStore
import com.quicklauncher.app.ui.AppActionSheet
import com.quicklauncher.app.ui.AppDrawerScreen
import com.quicklauncher.app.ui.FolderEditorDialog
import com.quicklauncher.app.ui.FolderPopupDialog
import com.quicklauncher.app.ui.HomeButtonCustomizeSheet
import com.quicklauncher.app.ui.HomeQuickMenuDialog
import com.quicklauncher.app.ui.HomeScreen
import com.quicklauncher.app.ui.OnboardingScreen
import com.quicklauncher.app.ui.QuickLauncherTheme
import com.quicklauncher.app.ui.SettingsCategory
import com.quicklauncher.app.ui.SettingsScreen
import com.quicklauncher.app.ui.homeReturnAnimation
import com.quicklauncher.app.ui.homeGlassBlur
import com.quicklauncher.app.ui.Glass
import com.quicklauncher.app.ui.WindowWallpaperBlur
import com.quicklauncher.app.ui.settingsBackdrop
import com.quicklauncher.app.ui.WidgetActionSheet
import com.quicklauncher.app.ui.WidgetPickerSheet
import com.quicklauncher.app.ui.rememberIsDarkTheme
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

private enum class LauncherScreen {
    HOME,
    DRAWER,
    SETTINGS
}

class MainActivity : ComponentActivity() {
    private var currentScreen by mutableStateOf(LauncherScreen.HOME)
    private var settingsCategory by mutableStateOf(SettingsCategory.MENU)
    private var browsingAlphabet by mutableStateOf(false)
    private var openSearchOnDrawer by mutableStateOf(false)
    private var openWeatherSettings by mutableStateOf(false)
    private var showAccessibilityPrompt by mutableStateOf(false)
    private var showSleepOverlay by mutableStateOf(false)
    private var showWidgetPicker by mutableStateOf(false)
    private var isDefaultHome by mutableStateOf(false)
    private var pendingWidgetId: Int = AppWidgetManager.INVALID_APPWIDGET_ID
    private var pendingWidgetHeightDp: Int = 180

    private val homeRoleLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        isDefaultHome = SystemActions.isDefaultHome(this)
    }

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            MainScope().launch {
                launcherApp.weatherRepository.refreshNow()
            }
        }
    }

    private val calendarPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        MainScope().launch {
            launcherApp.calendarRepository.refresh(granted && launcherApp.settings.showCalendarEvent.value)
        }
    }

    private val activityRecognitionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            launcherApp.settings.setShowStepsInfo(false)
        }
    }

    private val exportBackupLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@registerForActivityResult
        val ok = runCatching {
            contentResolver.openOutputStream(uri)?.use { out ->
                out.write(launcherApp.settings.exportToJson().toByteArray(Charsets.UTF_8))
            }
            true
        }.getOrDefault(false)
        Toast.makeText(
            this,
            if (ok) "Backup exported" else "Failed to export backup",
            Toast.LENGTH_SHORT
        ).show()
    }

    private val importBackupLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@registerForActivityResult
        val ok = runCatching {
            val text = contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                ?: return@runCatching false
            launcherApp.settings.importFromJson(text)
        }.getOrDefault(false)
        Toast.makeText(
            this,
            if (ok) "Backup restored" else "Invalid backup file",
            Toast.LENGTH_SHORT
        ).show()
    }

    private val widgetBindLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val id = result.data?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, pendingWidgetId)
            ?: pendingWidgetId
        if (result.resultCode == RESULT_OK && id != AppWidgetManager.INVALID_APPWIDGET_ID) {
            finishWidgetSetup(id)
        } else if (id != AppWidgetManager.INVALID_APPWIDGET_ID) {
            launcherApp.widgetHelper.deleteWidgetId(id)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestHighestRefreshRate()
        isDefaultHome = SystemActions.isDefaultHome(this)
        launcherApp.appRepository.launchOptionsProvider = ::buildLaunchOptions

        // Optional slow-frame log (Settings > About > Performance check); idle unless switched on
        com.quicklauncher.app.core.FrameWatch.attachIfOn(this, window)
        setContent {
            val app = launcherApp
            val settings = app.settings
            val hideStatusBar by settings.hideStatusBar.collectAsState()
            val autoRotate by settings.autoRotate.collectAsState()

            LaunchedEffect(autoRotate) {
                // Locked to portrait the system never offers its "rotate" button over the launcher
                requestedOrientation = if (autoRotate) {
                    android.content.pm.ActivityInfo.SCREEN_ORIENTATION_FULL_USER
                } else {
                    android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                }
            }

            LaunchedEffect(hideStatusBar, currentScreen) {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                if (hideStatusBar && currentScreen == LauncherScreen.HOME) {
                    controller.hide(WindowInsetsCompat.Type.statusBars())
                } else {
                    controller.show(WindowInsetsCompat.Type.statusBars())
                }
            }

            QuickLauncherTheme(settings = settings) {
                // "Monochrome menus": the whole launcher in greys except the clock and status icons
                com.quicklauncher.app.ui.MenuTheme {
                VegaLauncherRoot(
                    app = app,
                    screen = currentScreen,
                    settingsCategory = settingsCategory,
                    onSelectSettingsCategory = { settingsCategory = it },
                    browsingAlphabet = browsingAlphabet,
                    onBrowsingAlphabetChange = { browsingAlphabet = it },
                    openSearchOnDrawer = openSearchOnDrawer,
                    openWeatherSettings = openWeatherSettings,
                    isDefaultHome = isDefaultHome,
                    showAccessibilityPrompt = showAccessibilityPrompt,
                    onDismissAccessibilityPrompt = { showAccessibilityPrompt = false },
                    showSleepOverlay = showSleepOverlay,
                    onDismissSleepOverlay = { showSleepOverlay = false },
                    showWidgetPicker = showWidgetPicker,
                    onDismissWidgetPicker = { showWidgetPicker = false },
                    onSelectWidgetProvider = { info ->
                        showWidgetPicker = false
                        bindSelectedWidgetProvider(info)
                    },
                    onNavigate = { target, searchFocus, weatherDialog ->
                        openSearchOnDrawer = searchFocus
                        openWeatherSettings = weatherDialog
                        settingsCategory = if (weatherDialog) SettingsCategory.FEATURES else SettingsCategory.MENU
                        if (target != LauncherScreen.HOME) browsingAlphabet = false
                        currentScreen = target
                    },
                    onRequestDefaultHome = {
                        homeRoleLauncher.launch(SystemActions.buildDefaultHomeIntent(this))
                    },
                    onRequestLocationPermission = {
                        locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                    },
                    onRequestCalendarPermission = {
                        calendarPermissionLauncher.launch(Manifest.permission.READ_CALENDAR)
                    },
                    onRequestActivityPermission = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            activityRecognitionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                        }
                    },
                    onAddWidget = { startAddWidget() },
                    onRemoveWidget = { id ->
                        settings.removeWidget(id)
                        app.widgetHelper.deleteWidgetId(id)
                    },
                    onExportBackup = {
                        exportBackupLauncher.launch("vega-launcher-backup.json")
                    },
                    onImportBackup = {
                        importBackupLauncher.launch(arrayOf("application/json", "*/*"))
                    },
                    onNeedAccessibilityForLock = {
                        showAccessibilityPrompt = true
                    },
                    onSleepScreen = {
                        showSleepOverlay = true
                    },
                    onRefreshDefaultStatus = {
                        isDefaultHome = SystemActions.isDefaultHome(this)
                    }
                )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.hasCategory(Intent.CATEGORY_HOME)) {
            openSearchOnDrawer = false
            openWeatherSettings = false
            settingsCategory = SettingsCategory.MENU
            browsingAlphabet = false
            showSleepOverlay = false
            showWidgetPicker = false
            currentScreen = LauncherScreen.HOME
        }
    }

    override fun onRestart() {
        super.onRestart()
        LaunchOrigin.onReturnedHome(glow = launcherApp.settings.closeAnimation.value == CloseAnimation.BACK_TO_APP)
    }

    override fun onDestroy() {
        com.quicklauncher.app.core.FrameWatch.detach()
        launcherApp.appRepository.launchOptionsProvider = null
        super.onDestroy()
    }

    /**
     * Ask for the display's fastest refresh rate (120 Hz on most flagships) at the current
     * resolution, so scrolling and animations in Vega run as smoothly as the screen allows.
     * The system can still lower it, for example in battery saver.
     */
    @Suppress("DEPRECATION")
    private fun currentDisplay(): android.view.Display? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) display else windowManager.defaultDisplay

    private fun requestHighestRefreshRate() {
        runCatching {
            val disp = currentDisplay() ?: return
            val current = disp.mode
            val best = disp.supportedModes
                .filter { it.physicalWidth == current.physicalWidth && it.physicalHeight == current.physicalHeight }
                .maxByOrNull { it.refreshRate } ?: return
            if (best.modeId != window.attributes.preferredDisplayModeId) {
                window.attributes = window.attributes.apply { preferredDisplayModeId = best.modeId }
            }
        }
    }

    /** Opening animation for an app Vega starts: where it opens from and the ActivityOptions. */
    private fun buildLaunchOptions(): Pair<Rect?, Bundle?> {
        val origin = LaunchOrigin.takeLaunchBounds()
        val style = launcherApp.settings.openAnimation.value
        if (style == OpenAnimation.SYSTEM) return null to null
        val decor = window.decorView
        val half = (40 * resources.displayMetrics.density).toInt()
        val r = origin ?: Rect(decor.width / 2 - half, decor.height / 2 - half, decor.width / 2 + half, decor.height / 2 + half)
        val onScreen = IntArray(2).also { decor.getLocationOnScreen(it) }
        val screenBounds = Rect(r).apply { offset(onScreen[0], onScreen[1]) }
        val options = runCatching {
            when (style) {
                OpenAnimation.GROW -> ActivityOptions.makeScaleUpAnimation(decor, r.left, r.top, r.width(), r.height())
                OpenAnimation.REVEAL -> ActivityOptions.makeClipRevealAnimation(decor, r.left, r.top, r.width(), r.height())
                OpenAnimation.ZOOM -> ActivityOptions.makeCustomAnimation(this, R.anim.vega_open_zoom, R.anim.vega_hold)
                OpenAnimation.SLIDE_UP -> ActivityOptions.makeCustomAnimation(this, R.anim.vega_open_slide_up, R.anim.vega_hold)
                OpenAnimation.SLIDE_SIDE -> ActivityOptions.makeCustomAnimation(this, R.anim.vega_open_slide_side, R.anim.vega_exit_side)
                OpenAnimation.FADE -> ActivityOptions.makeCustomAnimation(this, R.anim.vega_open_fade, R.anim.vega_hold)
                OpenAnimation.SYSTEM -> null
            }?.toBundle()
        }.getOrNull()
        return screenBounds to options
    }

    override fun onStart() {
        super.onStart()
        com.quicklauncher.app.core.AppUpdater.isForeground = true
        launcherApp.widgetHelper.startListening()
    }

    override fun onResume() {
        super.onResume()
        // Android's install prompt closed without installing: let the update sheet offer Install again
        launcherApp.appUpdater.onAppResumed()
        // Once a day, quietly: a newer version puts a dot on Settings
        launcherApp.appUpdater.maybeDailyCheck(launcherApp.settings.autoUpdateCheck.value)
    }

    override fun onStop() {
        launcherApp.settings.flushSteps()
        com.quicklauncher.app.core.AppUpdater.isForeground = false
        launcherApp.widgetHelper.stopListening()
        super.onStop()
    }

    @Suppress("OVERRIDE_DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQ_CONFIGURE_WIDGET) {
            val id = data?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, pendingWidgetId)
                ?: pendingWidgetId
            if (resultCode == RESULT_OK && id != AppWidgetManager.INVALID_APPWIDGET_ID) {
                launcherApp.settings.addWidget(id, pendingWidgetHeightDp)
                currentScreen = LauncherScreen.HOME
            } else if (id != AppWidgetManager.INVALID_APPWIDGET_ID) {
                launcherApp.widgetHelper.deleteWidgetId(id)
            }
        }
    }

    private fun startAddWidget() {
        showWidgetPicker = true
    }

    private fun bindSelectedWidgetProvider(info: AppWidgetProviderInfo) {
        val helper = launcherApp.widgetHelper
        val id = runCatching { helper.allocateWidgetId() }.getOrElse {
            Toast.makeText(this, "Unable to allocate widget slot", Toast.LENGTH_SHORT).show()
            return
        }
        pendingWidgetId = id
        pendingWidgetHeightDp = helper.estimateDefaultHeightDp(info)
        val bindIntent = helper.createBindIntentIfNeeded(id, info)
        if (bindIntent != null) {
            runCatching { widgetBindLauncher.launch(bindIntent) }.onFailure {
                helper.deleteWidgetId(id)
                Toast.makeText(this, "Widget permission unavailable", Toast.LENGTH_SHORT).show()
            }
        } else {
            finishWidgetSetup(id)
        }
    }

    private fun finishWidgetSetup(appWidgetId: Int) {
        val helper = launcherApp.widgetHelper
        val info = helper.getAppWidgetInfo(appWidgetId)
        if (info != null && helper.startConfigureIfNeeded(this, appWidgetId, info, REQ_CONFIGURE_WIDGET)) {
            pendingWidgetId = appWidgetId
            return
        }
        launcherApp.settings.addWidget(appWidgetId, pendingWidgetHeightDp)
        currentScreen = LauncherScreen.HOME
    }

    companion object {
        private const val REQ_CONFIGURE_WIDGET = 4102
    }
}

@Composable
private fun VegaLauncherRoot(
    app: QuickLauncherApp,
    screen: LauncherScreen,
    settingsCategory: SettingsCategory,
    onSelectSettingsCategory: (SettingsCategory) -> Unit,
    browsingAlphabet: Boolean,
    onBrowsingAlphabetChange: (Boolean) -> Unit,
    openSearchOnDrawer: Boolean,
    openWeatherSettings: Boolean,
    isDefaultHome: Boolean,
    showAccessibilityPrompt: Boolean,
    onDismissAccessibilityPrompt: () -> Unit,
    showSleepOverlay: Boolean,
    onDismissSleepOverlay: () -> Unit,
    showWidgetPicker: Boolean,
    onDismissWidgetPicker: () -> Unit,
    onSelectWidgetProvider: (AppWidgetProviderInfo) -> Unit,
    onNavigate: (LauncherScreen, Boolean, Boolean) -> Unit,
    onRequestDefaultHome: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    onRequestCalendarPermission: () -> Unit,
    onRequestActivityPermission: () -> Unit,
    onAddWidget: () -> Unit,
    onRemoveWidget: (Int) -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onNeedAccessibilityForLock: () -> Unit,
    onSleepScreen: () -> Unit,
    onRefreshDefaultStatus: () -> Unit
) {
    val settings = app.settings
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    val closeAnimation by settings.closeAnimation.collectAsState()
    // Each Settings page is counted on its own, so a slow page shows up by name
    LaunchedEffect(screen, settingsCategory) {
        com.quicklauncher.app.core.FrameWatch.screen = when (screen) {
            LauncherScreen.HOME -> "Home"
            LauncherScreen.DRAWER -> "App drawer"
            LauncherScreen.SETTINGS ->
                if (settingsCategory == SettingsCategory.MENU) "Settings" else "Settings › ${settingsCategory.title}"
        }
    }

    val onboardingDone by settings.onboardingDone.collectAsState()
    val allApps by app.appRepository.allApps.collectAsState()
    val visibleApps by app.appRepository.visibleApps.collectAsState()
    val favoriteApps by app.appRepository.favoriteApps.collectAsState()
    val favorites by settings.favorites.collectAsState()
    val hiddenApps by settings.hiddenApps.collectAsState()
    val iconPackPackage by settings.iconPackPackage.collectAsState()
    val iconShape by settings.iconShape.collectAsState()
    val monochromeAppIcons by settings.monochromeAppIcons.collectAsState()
    val iconThemeStyle by settings.iconThemeStyle.collectAsState()
    val folders by settings.folders.collectAsState()
    val unreadPackages by NotificationStore.unreadPackages.collectAsState()
    val showWallpaper by settings.showWallpaper.collectAsState()
    val scrimAlpha by settings.wallpaperScrimAlpha.collectAsState()
    val gestures by settings.gestures.collectAsState()
    val showCalendar by settings.showCalendarEvent.collectAsState()
    val showMusic by settings.showMusicControls.collectAsState()
    val widgets by settings.widgets.collectAsState()
    val widgetPos by settings.widgetPosition.collectAsState()
    val replaceClockWithWidget by settings.replaceClockWithWidget.collectAsState()
    val customAppIcons by settings.customAppIcons.collectAsState()

    val isDark = rememberIsDarkTheme(settings)
    var selectedAppForSheet by remember { mutableStateOf<Pair<AppEntry, Float?>?>(null) }
    var showHomeQuickMenu by remember { mutableStateOf(false) }
    var showButtonCustomize by remember { mutableStateOf(false) }
    var showClockStatusSheet by remember { mutableStateOf(false) }
    var openedFolderId by remember { mutableStateOf<String?>(null) }
    var openedFolderAnchorY by remember { mutableStateOf<Float?>(null) }
    var editingFolderId by remember { mutableStateOf<String?>(null) }
    var editingWidgetId by remember { mutableStateOf<Int?>(null) }
    var creatingFolder by remember { mutableStateOf(false) }
    var drawerSlideHorizontal by remember { mutableStateOf(false) }

    val openedFolder = remember(openedFolderId, folders) {
        openedFolderId?.let { id -> folders.firstOrNull { it.id == id } }
    }
    val editingFolder = remember(editingFolderId, folders) {
        editingFolderId?.let { id -> folders.firstOrNull { it.id == id } }
    }
    val editingWidget = remember(editingWidgetId, widgets) {
        editingWidgetId?.let { id -> widgets.firstOrNull { it.appWidgetId == id } }
    }

    val hasAnyOverlay = selectedAppForSheet != null ||
        showHomeQuickMenu ||
        showButtonCustomize ||
        openedFolder != null ||
        editingFolder != null ||
        editingWidget != null ||
        showWidgetPicker ||
        creatingFolder

    // Proper Compose BackHandler stack for Predictive Back & gesture navigation
    BackHandler(enabled = onboardingDone && showWidgetPicker) {
        onDismissWidgetPicker()
    }
    BackHandler(enabled = onboardingDone && editingWidget != null) {
        editingWidgetId = null
    }
    BackHandler(enabled = onboardingDone && editingFolder != null) {
        editingFolderId = null
    }
    BackHandler(enabled = onboardingDone && creatingFolder) {
        creatingFolder = false
    }
    BackHandler(enabled = onboardingDone && openedFolder != null && editingFolder == null) {
        openedFolderId = null
        openedFolderAnchorY = null
    }
    BackHandler(enabled = onboardingDone && showButtonCustomize) {
        showButtonCustomize = false
    }
    BackHandler(enabled = onboardingDone && showHomeQuickMenu) {
        showHomeQuickMenu = false
    }
    BackHandler(enabled = onboardingDone && selectedAppForSheet != null) {
        selectedAppForSheet = null
    }
    BackHandler(enabled = onboardingDone && showSleepOverlay) {
        onDismissSleepOverlay()
    }
    BackHandler(enabled = onboardingDone && !hasAnyOverlay && !showSleepOverlay && screen == LauncherScreen.SETTINGS) {
        if (settingsCategory != SettingsCategory.MENU) {
            onSelectSettingsCategory(SettingsCategory.MENU)
        } else {
            onNavigate(LauncherScreen.HOME, false, false)
        }
    }
    BackHandler(enabled = onboardingDone && !hasAnyOverlay && !showSleepOverlay && screen == LauncherScreen.DRAWER) {
        onNavigate(LauncherScreen.HOME, false, false)
    }
    BackHandler(enabled = onboardingDone && !hasAnyOverlay && !showSleepOverlay && screen == LauncherScreen.HOME && browsingAlphabet) {
        onBrowsingAlphabetChange(false)
    }
    BackHandler(enabled = onboardingDone && !hasAnyOverlay && !showSleepOverlay && screen == LauncherScreen.HOME && !browsingAlphabet && isDefaultHome) {
        // Stay on Home screen when set as default launcher
    }

    DisposableEffect(lifecycleOwner, showCalendar, showMusic) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                onRefreshDefaultStatus()
                scope.launch {
                    app.calendarRepository.refresh(showCalendar)
                    app.mediaHelper.refresh(showMusic)
                }
                // Keep the hourly forecast fresh for the rain line
                if (settings.showWeather.value && settings.rainAlert.value) {
                    scope.launch { app.weatherRepository.refreshForecast(maxAgeMs = 30L * 60 * 1000) }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        if (settings.showWeather.value && app.weatherRepository.weather.value == null) {
            app.weatherRepository.refreshNow()
        }
    }

    val context = androidx.compose.ui.platform.LocalContext.current
    fun handleGesture(trigger: GestureTrigger) {
        val binding = gestures[trigger] ?: return
        when (binding.action) {
            GestureActionType.APP_DRAWER -> {
                drawerSlideHorizontal = trigger == GestureTrigger.SWIPE_LEFT || trigger == GestureTrigger.SWIPE_RIGHT
                onNavigate(LauncherScreen.DRAWER, false, false)
            }
            GestureActionType.SEARCH -> {
                drawerSlideHorizontal = false
                onNavigate(LauncherScreen.DRAWER, true, false)
            }
            GestureActionType.SETTINGS -> {
                drawerSlideHorizontal = false
                onNavigate(LauncherScreen.SETTINGS, false, false)
            }
            GestureActionType.HOME_MENU -> showHomeQuickMenu = true
            GestureActionType.NOTIFICATIONS -> SystemActions.expandNotifications(app)
            GestureActionType.LOCK_SCREEN -> {
                if (!SystemActions.lockScreen()) {
                    onNeedAccessibilityForLock()
                }
            }
            GestureActionType.BLACKOUT_SLEEP -> onSleepScreen()
            GestureActionType.LAUNCH_APP -> {
                val target = app.appRepository.findByComponentKey(binding.appKey)
                if (target != null) {
                    app.appRepository.launchApp(target)
                }
            }
            GestureActionType.APP_SHORTCUT -> {
                val sc = com.quicklauncher.app.ui.ShortcutBindingCodec.decode(binding.appKey)
                if (sc == null || !app.appRepository.launchShortcut(sc)) {
                    android.widget.Toast.makeText(app, "Shortcut unavailable — pick it again in Gestures", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
            GestureActionType.SCAN_BARCODE -> com.quicklauncher.app.core.BarcodeScanner.scan(context, settings.scannerTarget.value)
            GestureActionType.NONE -> Unit
        }
    }

    val scanResult by com.quicklauncher.app.core.BarcodeScanner.result.collectAsState()
    scanResult?.let { text ->
        val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current
        AlertDialog(
            onDismissRequest = { com.quicklauncher.app.core.BarcodeScanner.clearResult() },
            title = { Text("Scanned code") },
            text = {
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 12,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    clipboard.setText(androidx.compose.ui.text.AnnotatedString(text))
                    com.quicklauncher.app.core.BarcodeScanner.clearResult()
                }) { Text("Copy") }
            },
            dismissButton = {
                TextButton(onClick = {
                    com.quicklauncher.app.core.BarcodeScanner.openUri(
                        context,
                        "https://www.google.com/search?q=" + android.net.Uri.encode(text)
                    )
                    com.quicklauncher.app.core.BarcodeScanner.clearResult()
                }) { Text("Search web") }
            }
        )
    }

    if (!onboardingDone) {
        OnboardingScreen(
            settings = settings,
            allApps = allApps,
            isDefaultHome = isDefaultHome,
            onRequestDefaultHome = onRequestDefaultHome,
            onFinish = {
                // A fresh install has nothing "new" to announce
                settings.lastSeenVersionCode = BuildConfig.VERSION_CODE
                settings.setOnboardingDone(true)
            }
        )
        return
    }

    // "What's new" card: once per update, after onboarding
    var showWhatsNew by remember { mutableStateOf(settings.lastSeenVersionCode < BuildConfig.VERSION_CODE) }
    if (showWhatsNew) {
        com.quicklauncher.app.ui.WhatsNewSheet(onDismiss = {
            settings.lastSeenVersionCode = BuildConfig.VERSION_CODE
            showWhatsNew = false
        })
    }

    // Glass style: Settings shows the wallpaper, blurred and darkened, behind frosted cards
    val glassUi by settings.sheetGlass.collectAsState()
    val glassSettings = screen == LauncherScreen.SETTINGS && glassUi && showWallpaper
    WindowWallpaperBlur(glassSettings)
    val backdropColor = when {
        glassSettings -> Glass.settingsBackdrop
        screen == LauncherScreen.SETTINGS -> MaterialTheme.colorScheme.background
        !showWallpaper -> MaterialTheme.colorScheme.background
        // The drawer keeps the same wallpaper tint as Home and its A-Z list.
        else -> {
            val base = if (isDark) Color.Black else Color.White
            base.copy(alpha = scrimAlpha)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backdropColor)
    ) {
        AnimatedContent(
            targetState = screen,
            // Glass sheets: Home blurs behind them (no-op with Solid sheets or before Android 12)
            modifier = Modifier.homeReturnAnimation(closeAnimation).homeGlassBlur(),
            transitionSpec = {
                when {
                    targetState == LauncherScreen.DRAWER && initialState == LauncherScreen.HOME && drawerSlideHorizontal -> {
                        (slideInHorizontally(tween(220, easing = FastOutSlowInEasing)) { it } +
                            fadeIn(tween(170))) togetherWith
                            (slideOutHorizontally(tween(220, easing = FastOutSlowInEasing)) { -it / 4 } +
                                fadeOut(tween(150)))
                    }
                    targetState == LauncherScreen.HOME && initialState == LauncherScreen.DRAWER && drawerSlideHorizontal -> {
                        (slideInHorizontally(tween(210, easing = FastOutSlowInEasing)) { -it / 4 } +
                            fadeIn(tween(160))) togetherWith
                            (slideOutHorizontally(tween(220, easing = FastOutSlowInEasing)) { it } +
                                fadeOut(tween(170)))
                    }
                    targetState == LauncherScreen.DRAWER && initialState == LauncherScreen.HOME -> {
                        (slideInVertically(tween(170, easing = FastOutSlowInEasing)) { it / 5 } +
                            fadeIn(tween(160))) togetherWith fadeOut(tween(120))
                    }
                    targetState == LauncherScreen.HOME && initialState == LauncherScreen.DRAWER -> {
                        fadeIn(tween(150)) togetherWith
                            (slideOutVertically(tween(160, easing = FastOutSlowInEasing)) { it / 5 } +
                                fadeOut(tween(140)))
                    }
                    targetState == LauncherScreen.SETTINGS -> {
                        (slideInHorizontally(tween(170, easing = FastOutSlowInEasing)) { it / 5 } +
                            fadeIn(tween(160))) togetherWith fadeOut(tween(110))
                    }
                    initialState == LauncherScreen.SETTINGS -> {
                        fadeIn(tween(150)) togetherWith
                            (slideOutHorizontally(tween(160, easing = FastOutSlowInEasing)) { it / 5 } +
                                fadeOut(tween(130)))
                    }
                    else -> fadeIn(tween(140)) togetherWith fadeOut(tween(120))
                }
            },
            label = "screen_transition"
        ) { target ->
            when (target) {
                LauncherScreen.HOME -> HomeScreen(
                    settings = settings,
                    favoriteApps = favoriteApps,
                    visibleApps = visibleApps,
                    iconLoader = app.iconLoader,
                    weatherRepository = app.weatherRepository,
                    calendarRepository = app.calendarRepository,
                    mediaHelper = app.mediaHelper,
                    widgetHelper = app.widgetHelper,
                    isDefaultHome = isDefaultHome,
                    browsingAlphabet = browsingAlphabet,
                    onBrowsingAlphabetChange = onBrowsingAlphabetChange,
                    onRequestDefaultHome = onRequestDefaultHome,
                    selectedAppKey = selectedAppForSheet?.first?.componentKey,
                    onLaunchApp = { entry -> app.appRepository.launchApp(entry) },
                    onAppPopup = { entry, anchorY -> selectedAppForSheet = entry to anchorY },
                    onOpenFolder = { folder, anchorY ->
                        openedFolderId = folder.id
                        openedFolderAnchorY = anchorY
                    },
                    onEditFolder = { folder -> editingFolderId = folder.id },
                    onCustomizeFloatingButton = { showButtonCustomize = true },
                    onCustomizeClockStatus = { showClockStatusSheet = true },
                    onManageWidgets = {
                        drawerSlideHorizontal = false
                        onNavigate(LauncherScreen.SETTINGS, false, false)
                        onSelectSettingsCategory(SettingsCategory.FEATURES)
                    },
                    onWidgetLongPress = { entry -> editingWidgetId = entry.appWidgetId },
                    onGesture = { handleGesture(it) },
                    onOpenSearch = {
                        drawerSlideHorizontal = false
                        onNavigate(LauncherScreen.DRAWER, true, false)
                    },
                    onOpenWeatherSettings = {
                        drawerSlideHorizontal = false
                        onNavigate(LauncherScreen.SETTINGS, false, true)
                    },
                    onRefreshWeather = { scope.launch { app.weatherRepository.refreshNow() } }
                )

                LauncherScreen.DRAWER -> AppDrawerScreen(
                    settings = settings,
                    visibleApps = visibleApps,
                    iconLoader = app.iconLoader,
                    focusSearchOnOpen = openSearchOnDrawer,
                    onLaunchApp = { entry ->
                        app.appRepository.launchApp(entry)
                        onNavigate(LauncherScreen.HOME, false, false)
                    },
                    onAppLongPress = { entry, anchorY -> selectedAppForSheet = entry to anchorY },
                    onWebSearch = { q ->
                        SystemActions.openWebSearch(app, q)
                        onNavigate(LauncherScreen.HOME, false, false)
                    },
                    onOpenVegaSettings = { category ->
                        onNavigate(LauncherScreen.SETTINGS, false, false)
                        onSelectSettingsCategory(category)
                    },
                    onClose = { onNavigate(LauncherScreen.HOME, false, false) },
                    onSwipeBackHome = {
                        drawerSlideHorizontal = true
                        onNavigate(LauncherScreen.HOME, false, false)
                    }
                )

                LauncherScreen.SETTINGS -> com.quicklauncher.app.ui.MenuTheme { SettingsScreen(
                    settings = settings,
                    category = settingsCategory,
                    onSelectCategory = onSelectSettingsCategory,
                    allApps = allApps,
                    favoriteApps = favoriteApps,
                    iconLoader = app.iconLoader,
                    weatherRepository = app.weatherRepository,
                    calendarRepository = app.calendarRepository,
                    widgetHelper = app.widgetHelper,
                    appUpdater = app.appUpdater,
                    isDefaultHome = isDefaultHome,
                    openWeatherDialogInitially = openWeatherSettings,
                    onRequestDefaultHome = onRequestDefaultHome,
                    onRequestLocationPermission = onRequestLocationPermission,
                    onRequestCalendarPermission = onRequestCalendarPermission,
                    onRequestActivityPermission = onRequestActivityPermission,
                    onAddWidget = onAddWidget,
                    onRemoveWidget = onRemoveWidget,
                    onCreateFolder = { creatingFolder = true },
                    onEditFolder = { folder -> editingFolderId = folder.id },
                    onExportBackup = onExportBackup,
                    onImportBackup = onImportBackup,
                    onBack = { onNavigate(LauncherScreen.HOME, false, false) }
                ) }
            }
        }
    }

    selectedAppForSheet?.let { (entry, anchorY) ->
        val favIdx = favorites.indexOf(entry.componentKey)
        val isFav = favIdx >= 0
        com.quicklauncher.app.ui.MenuTheme { AppActionSheet(
            app = entry,
            isFavorite = isFav,
            isHidden = hiddenApps.contains(entry.componentKey),
            anchorWindowY = anchorY,
            folders = folders,
            iconLoader = app.iconLoader,
            iconPackPackage = iconPackPackage,
            iconShape = iconShape,
            monochromeTint = monochromeAppIcons,
            iconThemeStyle = iconThemeStyle,
            currentCustomIconSpec = customAppIcons[entry.componentKey].orEmpty(),
            appRepository = app.appRepository,
            canMoveUp = isFav && favIdx > 0,
            canMoveDown = isFav && favIdx in 0 until (favorites.lastIndex),
            onMoveUp = { settings.moveFavoriteByKey(entry.componentKey, -1) },
            onMoveDown = { settings.moveFavoriteByKey(entry.componentKey, 1) },
            onDismiss = { selectedAppForSheet = null },
            onToggleFavorite = { settings.toggleFavorite(entry.componentKey) },
            onToggleHidden = { settings.setAppHidden(entry.componentKey, !hiddenApps.contains(entry.componentKey)) },
            onRename = { custom -> settings.renameApp(entry.componentKey, custom) },
            onSetCustomIcon = { spec -> settings.setCustomAppIcon(entry.componentKey, spec) },
            onLaunchShortcut = { shortcut ->
                app.appRepository.launchShortcut(shortcut)
                onNavigate(LauncherScreen.HOME, false, false)
            },
            onAddToFolder = { folder -> settings.addAppToFolder(folder.id, entry.componentKey) },
            onCreateFolderWithApp = { title ->
                settings.createFolder(title, listOf(entry.componentKey), pinToHome = true)
            },
            onAppInfo = { app.appRepository.openAppInfo(entry) },
            onUninstall = { app.appRepository.uninstallApp(entry) }
        ) }
    }

    if (showHomeQuickMenu) {
        com.quicklauncher.app.ui.MenuTheme { HomeQuickMenuDialog(
            onDismiss = { showHomeQuickMenu = false },
            onOpenSettings = {
                drawerSlideHorizontal = false
                onSelectSettingsCategory(SettingsCategory.MENU)
                onNavigate(LauncherScreen.SETTINGS, false, false)
            },
            onOpenLook = {
                drawerSlideHorizontal = false
                onNavigate(LauncherScreen.SETTINGS, false, false)
                onSelectSettingsCategory(SettingsCategory.LOOK)
            },
            onOpenFeatures = {
                drawerSlideHorizontal = false
                onNavigate(LauncherScreen.SETTINGS, false, false)
                onSelectSettingsCategory(SettingsCategory.FEATURES)
            },
            onAddWidget = onAddWidget,
            onCreateFolder = { creatingFolder = true }
        ) }
    }

    if (showButtonCustomize) {
        com.quicklauncher.app.ui.MenuTheme { HomeButtonCustomizeSheet(
            settings = settings,
            allApps = allApps,
            onDismiss = { showButtonCustomize = false },
            onOpenGestureSettings = {
                drawerSlideHorizontal = false
                onNavigate(LauncherScreen.SETTINGS, false, false)
                onSelectSettingsCategory(SettingsCategory.GESTURES)
            },
            onOpenLauncherSettings = {
                drawerSlideHorizontal = false
                onNavigate(LauncherScreen.SETTINGS, false, false)
                onSelectSettingsCategory(SettingsCategory.MENU)
            }
        ) }
    }

    if (showClockStatusSheet) {
        com.quicklauncher.app.ui.MenuTheme { com.quicklauncher.app.ui.ClockStatusSheet(
            settings = settings,
            onDismiss = { showClockStatusSheet = false },
            onOpenAllSettings = {
                drawerSlideHorizontal = false
                onNavigate(LauncherScreen.SETTINGS, false, false)
                onSelectSettingsCategory(SettingsCategory.FEATURES)
            },
            onRequestCalendarPermission = onRequestCalendarPermission
        ) }
    }

    openedFolder?.let { folder ->
        com.quicklauncher.app.ui.MenuTheme { FolderPopupDialog(
            folder = folder,
            allApps = allApps,
            anchorWindowY = openedFolderAnchorY,
            iconLoader = app.iconLoader,
            iconPackPackage = iconPackPackage,
            iconShape = iconShape,
            monochromeTint = monochromeAppIcons,
            iconThemeStyle = iconThemeStyle,
            unreadPackages = unreadPackages,
            onDismiss = {
                openedFolderId = null
                openedFolderAnchorY = null
            },
            onLaunchApp = { entry -> app.appRepository.launchApp(entry) },
            onLaunchShortcut = { shortcut -> app.appRepository.launchShortcut(shortcut) },
            onUpdateFolder = { updated -> settings.updateFolder(updated) },
            onEditFolder = { editingFolderId = folder.id }
        ) }
    }

    if (creatingFolder || editingFolder != null) {
        val current = editingFolder
        com.quicklauncher.app.ui.MenuTheme { FolderEditorDialog(
            initialFolder = current,
            allApps = allApps,
            appRepository = app.appRepository,
            iconLoader = app.iconLoader,
            iconPackPackage = iconPackPackage,
            iconShape = iconShape,
            monochromeTint = monochromeAppIcons,
            iconThemeStyle = iconThemeStyle,
            onDismiss = {
                creatingFolder = false
                editingFolderId = null
            },
            onSave = { name, appKeys, shortcuts, useGrid, gridColumns, hideLabels, iconGlyph, iconPackDrawable ->
                if (current == null) {
                    val created = settings.createFolder(name, appKeys, pinToHome = true)
                    settings.updateFolder(
                        created.copy(
                            shortcuts = shortcuts,
                            useGrid = useGrid,
                            gridColumns = gridColumns,
                            hideLabels = hideLabels,
                            iconGlyph = iconGlyph,
                            iconPackDrawable = iconPackDrawable
                        )
                    )
                } else {
                    settings.updateFolder(
                        current.copy(
                            name = name,
                            appKeys = appKeys,
                            shortcuts = shortcuts,
                            useGrid = useGrid,
                            gridColumns = gridColumns,
                            hideLabels = hideLabels,
                            iconGlyph = iconGlyph,
                            iconPackDrawable = iconPackDrawable
                        )
                    )
                }
                creatingFolder = false
                editingFolderId = null
            },
            onDelete = current?.let { f ->
                {
                    settings.deleteFolder(f.id)
                    if (openedFolderId == f.id) {
                        openedFolderId = null
                        openedFolderAnchorY = null
                    }
                    editingFolderId = null
                }
            }
        ) }
    }

    editingWidget?.let { widget ->
        val widgetIdx = widgets.indexOfFirst { it.appWidgetId == widget.appWidgetId }
        val widgetTitle = app.widgetHelper.getAppWidgetInfo(widget.appWidgetId)
            ?.loadLabel(app.packageManager)
            ?: "Home Widget"
        WidgetActionSheet(
            widget = widget,
            widgetTitle = widgetTitle,
            totalWidgets = widgets.size,
            widgetIndex = widgetIdx,
            currentPosition = widget.position ?: widgetPos,
            replaceClockWithWidget = replaceClockWithWidget,
            onSetPosition = { pos -> settings.setWidgetEntryPosition(widget.appWidgetId, pos) },
            onToggleReplaceClock = settings::setReplaceClockWithWidget,
            onToggleFillScreen = { fill -> settings.setWidgetEntryFillScreen(widget.appWidgetId, fill) },
            onResize = { newHeight -> settings.resizeWidget(widget.appWidgetId, newHeight) },
            onMove = { delta -> settings.moveWidget(widget.appWidgetId, delta) },
            onAddAnother = onAddWidget,
            onRemove = {
                onRemoveWidget(widget.appWidgetId)
                editingWidgetId = null
            },
            onDismiss = { editingWidgetId = null }
        )
    }

    if (showWidgetPicker) {
        WidgetPickerSheet(
            widgetHelper = app.widgetHelper,
            onSelectProvider = onSelectWidgetProvider,
            onDismiss = onDismissWidgetPicker
        )
    }

    if (showAccessibilityPrompt) {
        AlertDialog(
            onDismissRequest = onDismissAccessibilityPrompt,
            title = { Text("Enable double-tap to lock") },
            text = {
                Text(
                    "Android uses an optional Accessibility Service to lock the screen without pressing the power button. Vega Launcher never reads screen content or collects data."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onDismissAccessibilityPrompt()
                    SystemActions.openAccessibilitySettings(app)
                }) {
                    Text("Open settings")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    onDismissAccessibilityPrompt()
                    onSleepScreen()
                }) {
                    Text("Use blackout")
                }
            }
        )
    }

    if (showSleepOverlay) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onDoubleTap = { onDismissSleepOverlay() }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Double tap to wake",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.18f)
            )
        }
    }
}
