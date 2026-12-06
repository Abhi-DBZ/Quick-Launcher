package com.quicklauncher.app.ui

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.BatteryManager
import android.os.Build
import android.text.format.DateFormat
import android.view.HapticFeedbackConstants
import android.view.ViewGroup
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.quicklauncher.app.core.AppFilter
import com.quicklauncher.app.core.CalendarRepository
import com.quicklauncher.app.core.IconLoader
import com.quicklauncher.app.core.MediaControllerHelper
import com.quicklauncher.app.core.SystemActions
import com.quicklauncher.app.core.WeatherParser
import com.quicklauncher.app.core.WeatherRepository
import com.quicklauncher.app.data.AppEntry
import com.quicklauncher.app.data.BatteryDisplayMode
import com.quicklauncher.app.data.BatteryIconPreset
import com.quicklauncher.app.data.CalendarEventSummary
import com.quicklauncher.app.data.ClockStyle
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
import com.quicklauncher.app.data.MediaPlaybackState
import com.quicklauncher.app.data.NotificationPreview
import com.quicklauncher.app.data.SettingsStore
import com.quicklauncher.app.data.StatusIconTheme
import com.quicklauncher.app.data.StatusItemType
import com.quicklauncher.app.data.StepsIconPreset
import com.quicklauncher.app.data.WeatherIconPreset
import com.quicklauncher.app.data.WidgetEntry
import com.quicklauncher.app.data.WidgetPosition
import com.quicklauncher.app.service.NotificationStore
import com.quicklauncher.app.widget.AppWidgetHelper
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private sealed interface HomeListItem {
    data class AppItem(val app: AppEntry) : HomeListItem
    data class FolderItem(val folder: HomeFolder) : HomeListItem
}

private data class BatteryStatus(val percent: Int, val isCharging: Boolean)

@Composable
fun HomeScreen(
    settings: SettingsStore,
    favoriteApps: List<AppEntry>,
    visibleApps: List<AppEntry>,
    iconLoader: IconLoader,
    weatherRepository: WeatherRepository,
    calendarRepository: CalendarRepository,
    mediaHelper: MediaControllerHelper,
    widgetHelper: AppWidgetHelper,
    isDefaultHome: Boolean,
    browsingAlphabet: Boolean,
    onBrowsingAlphabetChange: (Boolean) -> Unit,
    onRequestDefaultHome: () -> Unit,
    onLaunchApp: (AppEntry) -> Unit,
    onAppPopup: (AppEntry, Float?) -> Unit,
    onOpenFolder: (HomeFolder, Float?) -> Unit,
    onEditFolder: (HomeFolder) -> Unit,
    onCustomizeFloatingButton: () -> Unit,
    onManageWidgets: () -> Unit,
    onWidgetLongPress: (WidgetEntry) -> Unit = {},
    onGesture: (GestureTrigger) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenWeatherSettings: () -> Unit,
    onRefreshWeather: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val viewConfig = LocalViewConfiguration.current
    val density = LocalDensity.current
    val coroutineScope = rememberCoroutineScope()

    val clockStyle by settings.clockStyle.collectAsState()
    val clockFormatMode by settings.clockFormatMode.collectAsState()
    val headerPosition by settings.headerPosition.collectAsState()
    val fontScale by settings.fontScale.collectAsState()
    val clockScale by settings.clockScale.collectAsState()
    val textAlign by settings.textAlign.collectAsState()
    val showIcons by settings.showHomeIcons.collectAsState()
    val showDrawerIcons by settings.showDrawerIcons.collectAsState()
    val monochromeAppIcons by settings.monochromeAppIcons.collectAsState()
    val iconThemeStyle by settings.iconThemeStyle.collectAsState()
    val iconShape by settings.iconShape.collectAsState()
    val iconSizeDp by settings.iconSizeDp.collectAsState()
    val iconPackPackage by settings.iconPackPackage.collectAsState()
    val showWeather by settings.showWeather.collectAsState()
    val weatherFahrenheit by settings.weatherUseFahrenheit.collectAsState()
    val weatherColorIcon by settings.weatherColorIcon.collectAsState()
    val showBatteryInfo by settings.showBatteryInfo.collectAsState()
    val showStepsInfo by settings.showStepsInfo.collectAsState()
    val statusOrder by settings.statusOrder.collectAsState()
    val batteryDisplayMode by settings.batteryDisplayMode.collectAsState()
    val statusIconTheme by settings.statusIconTheme.collectAsState()
    val weatherIconPreset = statusIconTheme.weather
    val batteryIconPreset = statusIconTheme.battery
    val stepsIconPreset = statusIconTheme.steps
    val showCalendar by settings.showCalendarEvent.collectAsState()
    val showMusic by settings.showMusicControls.collectAsState()
    val showBadges by settings.showNotificationBadges.collectAsState()
    val showNotifPreview by settings.showNotificationPreview.collectAsState()
    val selectedPreviewApps by settings.notificationPreviewApps.collectAsState()
    val widgets by settings.widgets.collectAsState()
    val widgetPos by settings.widgetPosition.collectAsState()
    val stackWidgets by settings.stackWidgets.collectAsState()
    val replaceClockWithWidget by settings.replaceClockWithWidget.collectAsState()
    val widgetFillScreen by settings.widgetFillScreen.collectAsState()
    val showHomeWave by settings.showHomeAlphabetWave.collectAsState()

    val topWidgets = remember(widgets, widgetPos) {
        widgets.filter { (it.position ?: widgetPos) == WidgetPosition.TOP_ABOVE_CLOCK }
    }
    val aboveFavWidgets = remember(widgets, widgetPos) {
        widgets.filter { (it.position ?: widgetPos) == WidgetPosition.ABOVE_FAVORITES }
    }
    val belowFavWidgets = remember(widgets, widgetPos) {
        widgets.filter { (it.position ?: widgetPos) == WidgetPosition.BELOW_FAVORITES }
    }
    val gestures by settings.gestures.collectAsState()
    val homeButtonStyle by settings.homeButtonStyle.collectAsState()
    val homeButtonIcon by settings.homeButtonIcon.collectAsState()
    val favoriteTokens by settings.favorites.collectAsState()
    val folders by settings.folders.collectAsState()
    val maxFavorites by settings.maxFavorites.collectAsState()

    val weatherData by weatherRepository.weather.collectAsState()
    val nextEvent by calendarRepository.nextEvent.collectAsState()
    val playback by mediaHelper.playback.collectAsState()
    val unreadCounts by NotificationStore.unreadPackages.collectAsState()
    val notifPreviews by NotificationStore.previews.collectAsState()

    val nowMs = rememberMinuteTicker()
    val batteryStatus = rememberBatteryStatus(enabled = showBatteryInfo)
    val todaySteps = rememberTodaySteps(settings = settings, enabled = showStepsInfo)

    // Interleave pinned apps and pinned HomeFolders in exact user-defined order
    val visibleByKey = remember(visibleApps) { visibleApps.associateBy { it.componentKey } }
    val foldersById = remember(folders) { folders.associateBy { it.id } }
    val homeItems = remember(favoriteTokens, visibleByKey, foldersById, maxFavorites) {
        val result = ArrayList<HomeListItem>()
        var appCount = 0
        for (token in favoriteTokens) {
            if (HomeFolder.isFolderToken(token)) {
                foldersById[HomeFolder.folderIdFromToken(token)]?.let {
                    result.add(HomeListItem.FolderItem(it))
                }
            } else if (appCount < maxFavorites) {
                visibleByKey[token]?.let {
                    result.add(HomeListItem.AppItem(it))
                    appCount++
                }
            }
        }
        result
    }

    // In-place alphabet browse mode triggered by scrubbing the right-edge wave on Home
    var waveActiveLetter by remember { mutableStateOf<Char?>(null) }
    var wavePointerY by remember { mutableFloatStateOf(-1f) }
    val alphaListState = rememberLazyListState()
    val sectionIndices = remember(visibleApps) { AppFilter.buildSectionIndices(visibleApps) }
    val availableLetters = remember(sectionIndices) {
        AppFilter.ALPHABET.filter { it in sectionIndices }.ifEmpty { AppFilter.ALPHABET }
    }

    var outerTopWindowY by remember { mutableFloatStateOf(0f) }
    var outerHeightPx by remember { mutableFloatStateOf(0f) }
    var measuredFavOffsetPx by remember { mutableFloatStateOf(0f) }
    var lockedWaveTopPx by remember { mutableFloatStateOf(-1f) }

    val horizontalAlignment = when (textAlign) {
        HomeTextAlign.LEFT -> Alignment.Start
        HomeTextAlign.CENTER -> Alignment.CenterHorizontally
        HomeTextAlign.RIGHT -> Alignment.End
    }
    val composeTextAlign = when (textAlign) {
        HomeTextAlign.LEFT -> TextAlign.Start
        HomeTextAlign.CENTER -> TextAlign.Center
        HomeTextAlign.RIGHT -> TextAlign.End
    }

    val previewByPackage = remember(notifPreviews, selectedPreviewApps, favoriteApps, showNotifPreview) {
        if (!showNotifPreview) emptyMap()
        else {
            val favPkgs = favoriteApps.map { it.packageName }.toSet()
            val allowed = if (selectedPreviewApps.isNotEmpty()) {
                selectedPreviewApps intersect favPkgs
            } else {
                favPkgs
            }
            notifPreviews
                .filter { allowed.contains(it.packageName) }
                .distinctBy { it.packageName }
                .associateBy { it.packageName }
        }
    }

    val swipeThresholdPx = with(LocalDensity.current) { 50.dp.toPx() }
    val touchSlop = viewConfig.touchSlop
    val scrollState = rememberScrollState()

    var rawDragX by remember { mutableFloatStateOf(0f) }
    var rawDragY by remember { mutableFloatStateOf(0f) }
    val animDragX by animateFloatAsState(
        targetValue = rawDragX,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium),
        label = "home_drag_x"
    )
    val animDragY by animateFloatAsState(
        targetValue = rawDragY,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium),
        label = "home_drag_y"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .onGloballyPositioned { coords ->
                if (coords.size.height > 0) {
                    outerTopWindowY = coords.positionInWindow().y
                    outerHeightPx = coords.size.height.toFloat()
                }
            }
            .pointerInput(swipeThresholdPx, touchSlop, widgets.isEmpty(), browsingAlphabet) {
                if (browsingAlphabet) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    var totalDx = 0f
                    var totalDy = 0f
                    var lastPos = down.position
                    var triggered = false

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) {
                            rawDragX = 0f
                            rawDragY = 0f
                            break
                        }
                        if (change.isConsumed) {
                            rawDragX = 0f
                            rawDragY = 0f
                            break
                        }
                        val delta = change.position - lastPos
                        lastPos = change.position
                        totalDx += delta.x
                        totalDy += delta.y

                        val absX = abs(totalDx)
                        val absY = abs(totalDy)
                        if (absX > touchSlop || absY > touchSlop) {
                            if (absX > absY * 1.15f) {
                                rawDragX = (totalDx * 0.28f).coerceIn(-56f, 56f)
                                rawDragY = 0f
                            } else if (widgets.isEmpty() || (totalDy < 0f && scrollState.value >= scrollState.maxValue) || (totalDy > 0f && scrollState.value == 0)) {
                                rawDragY = (totalDy * 0.35f).coerceIn(-68f, 68f)
                                rawDragX = 0f
                            }
                        }

                        if (!triggered && (absX > swipeThresholdPx || absY > swipeThresholdPx)) {
                            if (absX > absY * 1.15f) {
                                triggered = true
                                change.consume()
                                rawDragX = 0f
                                rawDragY = 0f
                                onGesture(if (totalDx < 0f) GestureTrigger.SWIPE_LEFT else GestureTrigger.SWIPE_RIGHT)
                            } else if (absY > absX * 1.15f) {
                                val atTop = widgets.isEmpty() || scrollState.value == 0
                                val atBottom = widgets.isEmpty() || scrollState.value >= scrollState.maxValue
                                if (totalDy < 0f && atBottom) {
                                    triggered = true
                                    change.consume()
                                    rawDragX = 0f
                                    rawDragY = 0f
                                    onGesture(GestureTrigger.SWIPE_UP)
                                } else if (totalDy > 0f && atTop) {
                                    triggered = true
                                    change.consume()
                                    rawDragX = 0f
                                    rawDragY = 0f
                                    onGesture(GestureTrigger.SWIPE_DOWN)
                                }
                            }
                        }
                    }
                }
            }
            .pointerInput(viewConfig, browsingAlphabet) {
                detectTapGestures(
                    onTap = {
                        if (browsingAlphabet) onBrowsingAlphabetChange(false)
                    },
                    onDoubleTap = {
                        if (!browsingAlphabet) {
                            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                            onGesture(GestureTrigger.DOUBLE_TAP)
                        }
                    },
                    onLongPress = {
                        if (!browsingAlphabet) {
                            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                            onGesture(GestureTrigger.LONG_PRESS)
                        }
                    }
                )
            }
    ) {
        // Main Home content OR in-place Alphabet Browse view
        val anyFillScreenWidget = widgets.isNotEmpty() && (widgetFillScreen || widgets.any { it.fillScreen })
        val innerHorizontalPad = Modifier.padding(
            start = 24.dp,
            end = if (showHomeWave) 48.dp else 24.dp
        )

        AnimatedContent(
            targetState = browsingAlphabet,
            transitionSpec = {
                fadeIn(tween(150)) togetherWith fadeOut(tween(130))
            },
            label = "home_or_alphabet",
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (browsingAlphabet || !anyFillScreenWidget) {
                        Modifier.padding(
                            start = 24.dp,
                            end = if (showHomeWave) 48.dp else 24.dp,
                            top = 18.dp,
                            bottom = 14.dp
                        )
                    } else {
                        Modifier.padding(top = 12.dp, bottom = 12.dp)
                    }
                )
                .graphicsLayer {
                    translationX = animDragX
                    translationY = animDragY
                    val dragFactor = (abs(animDragY) / 150f).coerceIn(0f, 0.25f)
                    alpha = 1f - dragFactor
                }
        ) { inAlphabetMode ->
            if (inAlphabetMode) {
                val isolatedHomeWave = waveActiveLetter != null
                val activeBucketApps = remember(visibleApps, waveActiveLetter) {
                    val letter = waveActiveLetter ?: return@remember emptyList()
                    visibleApps.filter { AppFilter.indexBucketFor(it.displayLabel) == letter }
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = { onBrowsingAlphabetChange(false) },
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.78f)
                        ) {
                            Text(
                                text = "← Favorites",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        LazyColumn(
                            state = alphaListState,
                            contentPadding = PaddingValues(top = 8.dp, bottom = 84.dp),
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { alpha = if (isolatedHomeWave) 0f else 1f }
                        ) {
                            itemsIndexed(
                                items = visibleApps,
                                key = { _, app -> app.componentKey }
                            ) { index, app ->
                                val bucket = AppFilter.indexBucketFor(app.displayLabel)
                                val prevBucket = if (index > 0) AppFilter.indexBucketFor(visibleApps[index - 1].displayLabel) else null
                                if (bucket != prevBucket) {
                                    val isActiveHeader = waveActiveLetter == bucket
                                    val headerScale by animateFloatAsState(
                                        targetValue = if (isActiveHeader) 1.2f else 1f,
                                        animationSpec = tween(110),
                                        label = "home_header_scale_$bucket"
                                    )
                                    Text(
                                        text = bucket.toString(),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = if (isActiveHeader) FontWeight.Bold else FontWeight.SemiBold
                                        ),
                                        color = if (isActiveHeader) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
                                        },
                                        modifier = Modifier
                                            .padding(
                                                start = 4.dp,
                                                top = if (index == 0) 0.dp else 12.dp,
                                                bottom = 2.dp
                                            )
                                            .graphicsLayer {
                                                scaleX = headerScale
                                                scaleY = headerScale
                                            }
                                    )
                                }
                                val unread = if (showBadges) (unreadCounts[app.packageName] ?: 0) else 0
                                VegaAppRow(
                                    app = app,
                                    unreadCount = unread,
                                    isHighlighted = waveActiveLetter == bucket,
                                    inlinePreview = null,
                                    showIcon = showDrawerIcons,
                                    iconLoader = iconLoader,
                                    iconPackPackage = iconPackPackage,
                                    monochromeTint = monochromeAppIcons,
                                    iconThemeStyle = iconThemeStyle,
                                    iconShape = iconShape,
                                    iconSizeDp = iconSizeDp,
                                    fontSizeSp = 20f * fontScale,
                                    horizontalAlignment = Alignment.Start,
                                    textAlign = TextAlign.Start,
                                    fullWidthClick = true,
                                    onClick = {
                                        onLaunchApp(app)
                                        onBrowsingAlphabetChange(false)
                                    },
                                    onPopup = { anchorY -> onAppPopup(app, anchorY) },
                                    onPreviewClick = {},
                                    onDismissNotification = {}
                                )
                            }
                        }

                        androidx.compose.animation.AnimatedVisibility(
                            visible = isolatedHomeWave,
                            enter = fadeIn(tween(90)),
                            exit = fadeOut(tween(110)),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            val letter = waveActiveLetter
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(start = 6.dp, end = 16.dp, bottom = 32.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    if (letter != null) {
                                        Text(
                                            text = letter.toString(),
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontSize = 22.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
                                        )
                                    }
                                    LazyColumn(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(max = 460.dp)
                                    ) {
                                        itemsIndexed(
                                            items = activeBucketApps,
                                            key = { _, app -> "home_wave_${app.componentKey}" }
                                        ) { _, app ->
                                            val unread = if (showBadges) (unreadCounts[app.packageName] ?: 0) else 0
                                            VegaAppRow(
                                                app = app,
                                                unreadCount = unread,
                                                isHighlighted = false,
                                                inlinePreview = null,
                                                showIcon = showDrawerIcons,
                                                iconLoader = iconLoader,
                                                iconPackPackage = iconPackPackage,
                                                monochromeTint = monochromeAppIcons,
                                                iconThemeStyle = iconThemeStyle,
                                                iconShape = iconShape,
                                                iconSizeDp = iconSizeDp,
                                                fontSizeSp = 20f * fontScale,
                                                horizontalAlignment = Alignment.Start,
                                                textAlign = TextAlign.Start,
                                                fullWidthClick = true,
                                                onClick = {},
                                                onPopup = {},
                                                onPreviewClick = {},
                                                onDismissNotification = {}
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                val contentModifier = if (widgets.isNotEmpty()) {
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                } else {
                    Modifier.fillMaxSize()
                }
                val slotHorizMod = if (anyFillScreenWidget) innerHorizontalPad else Modifier

                Column(
                    modifier = contentModifier,
                    horizontalAlignment = horizontalAlignment
                ) {
                    if (topWidgets.isNotEmpty()) {
                        WidgetArea(
                            widgets = topWidgets,
                            stackWidgets = stackWidgets,
                            globalFillScreen = widgetFillScreen,
                            showHomeWave = showHomeWave,
                            widgetHelper = widgetHelper,
                            onManageWidgets = onManageWidgets,
                            onWidgetLongPress = onWidgetLongPress
                        )
                        Spacer(Modifier.height(14.dp))
                    } else if (widgets.isEmpty() && headerPosition == HomeHeaderPosition.ABOVE_APPS) {
                        Spacer(Modifier.weight(0.56f))
                    }

                    // Clean Clock (unless replaced by widget) + Unified Status Strip + Calendar
                    Column(
                        modifier = Modifier.fillMaxWidth().then(slotHorizMod),
                        horizontalAlignment = horizontalAlignment
                    ) {
                        if (!(replaceClockWithWidget && widgets.isNotEmpty())) {
                            ClockHeader(
                                nowMs = nowMs,
                                style = clockStyle,
                                clockFormatMode = clockFormatMode,
                                scale = clockScale,
                                textAlign = composeTextAlign,
                                onClockClick = { SystemActions.openClockApp(context) },
                                onDateClick = { SystemActions.openCalendarApp(context) }
                            )
                        }

                        val showStatusStrip = showWeather ||
                            (showBatteryInfo && batteryStatus != null) ||
                            (showStepsInfo && todaySteps != null)

                        AnimatedVisibility(
                            visible = showStatusStrip,
                            enter = fadeIn(tween(160)) + expandVertically(tween(160)),
                            exit = fadeOut(tween(120)) + shrinkVertically(tween(120))
                        ) {
                            val muted = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.80f)
                            val dotSep = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.36f)
                            val stripFontSize = (13.5f * clockScale).sp
                            val iconScale = clockScale.coerceIn(0.75f, 1.75f)
                            val visibleTypes = statusOrder.filter { type ->
                                when (type) {
                                    StatusItemType.WEATHER -> showWeather
                                    StatusItemType.BATTERY -> showBatteryInfo && batteryStatus != null
                                    StatusItemType.STEPS -> showStepsInfo && todaySteps != null
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(top = (5f * iconScale).dp)
                            ) {
                                visibleTypes.forEachIndexed { idx, type ->
                                    if (idx > 0) {
                                        Text(
                                            text = "·",
                                            color = dotSep,
                                            fontSize = stripFontSize,
                                            modifier = Modifier.padding(horizontal = 1.dp)
                                        )
                                    }
                                    when (type) {
                                        StatusItemType.WEATHER -> {
                                            val tempText = weatherData?.let {
                                                WeatherParser.formatCompactTemperature(it.temperatureC, weatherFahrenheit)
                                            }
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .clickable {
                                                        if (tempText != null) onRefreshWeather() else onOpenWeatherSettings()
                                                    }
                                                    .padding(vertical = 1.dp, horizontal = 2.dp)
                                            ) {
                                                weatherData?.let { data ->
                                                    WeatherPresetIcon(
                                                        code = data.weatherCode,
                                                        preset = weatherIconPreset,
                                                        colorMode = weatherColorIcon && statusIconTheme != StatusIconTheme.MONOCHROME_INK,
                                                        tint = muted,
                                                        modifier = Modifier.size((16f * iconScale).dp)
                                                    )
                                                    Spacer(Modifier.width((3f * iconScale).dp))
                                                }
                                                Text(
                                                    text = tempText ?: "Set weather",
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        fontSize = stripFontSize,
                                                        fontWeight = FontWeight.Medium
                                                    ),
                                                    color = if (tempText != null) muted else muted.copy(alpha = 0.55f)
                                                )
                                            }
                                        }
                                        StatusItemType.BATTERY -> {
                                            batteryStatus?.let { bat ->
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    if (batteryDisplayMode == BatteryDisplayMode.ICON_AND_PERCENT) {
                                                        BatteryPresetIcon(
                                                            percent = bat.percent,
                                                            isCharging = bat.isCharging,
                                                            preset = batteryIconPreset,
                                                            tint = muted,
                                                            monochrome = statusIconTheme == StatusIconTheme.MONOCHROME_INK || !weatherColorIcon,
                                                            modifier = Modifier.size(
                                                                width = (18f * iconScale).dp,
                                                                height = (12f * iconScale).dp
                                                            )
                                                        )
                                                        Spacer(Modifier.width((3f * iconScale).dp))
                                                    }
                                                    Text(
                                                        text = "${bat.percent}%",
                                                        style = MaterialTheme.typography.bodyMedium.copy(
                                                            fontSize = stripFontSize,
                                                            fontWeight = FontWeight.Medium
                                                        ),
                                                        color = muted
                                                    )
                                                }
                                            }
                                        }
                                        StatusItemType.STEPS -> {
                                            todaySteps?.let { steps ->
                                                val stepsColor = if (statusIconTheme == StatusIconTheme.MONOCHROME_INK || !weatherColorIcon) {
                                                    muted
                                                } else {
                                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.9f)
                                                }
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    StepsPresetIcon(
                                                        preset = stepsIconPreset,
                                                        tint = stepsColor,
                                                        modifier = Modifier.size((14f * iconScale).dp)
                                                    )
                                                    Spacer(Modifier.width((3f * iconScale).dp))
                                                    Text(
                                                        text = NumberFormat.getIntegerInstance().format(steps),
                                                        style = MaterialTheme.typography.bodyMedium.copy(
                                                            fontSize = stripFontSize,
                                                            fontWeight = FontWeight.Medium
                                                        ),
                                                        color = muted
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(
                            visible = showCalendar && nextEvent != null,
                            enter = fadeIn(tween(160)) + expandVertically(tween(160)),
                            exit = fadeOut(tween(120)) + shrinkVertically(tween(120))
                        ) {
                            nextEvent?.let { ev ->
                                Column(horizontalAlignment = horizontalAlignment) {
                                    Spacer(Modifier.height(4.dp))
                                    CalendarLine(
                                        event = ev,
                                        clockFormatMode = clockFormatMode,
                                        textAlign = composeTextAlign,
                                        scale = fontScale,
                                        onClick = { SystemActions.openCalendarApp(context) }
                                    )
                                }
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = showMusic && playback != null,
                        enter = fadeIn(tween(180)) + expandVertically(tween(180)),
                        exit = fadeOut(tween(140)) + shrinkVertically(tween(140))
                    ) {
                        playback?.let { pb ->
                            Column(modifier = Modifier.fillMaxWidth().then(slotHorizMod)) {
                                Spacer(Modifier.height(14.dp))
                                MusicControlsLine(
                                    playback = pb,
                                    onPrevious = { mediaHelper.previous() },
                                    onPlayPause = { mediaHelper.playPause() },
                                    onNext = { mediaHelper.next() }
                                )
                            }
                        }
                    }

                    if (aboveFavWidgets.isNotEmpty()) {
                        Spacer(Modifier.height(14.dp))
                        WidgetArea(
                            widgets = aboveFavWidgets,
                            stackWidgets = stackWidgets,
                            globalFillScreen = widgetFillScreen,
                            showHomeWave = showHomeWave,
                            widgetHelper = widgetHelper,
                            onManageWidgets = onManageWidgets,
                            onWidgetLongPress = onWidgetLongPress
                        )
                    }

                    if (widgets.isEmpty() && headerPosition == HomeHeaderPosition.TOP) {
                        Spacer(Modifier.weight(1f))
                    } else {
                        Spacer(Modifier.height(18.dp))
                    }

                    // Favorite apps & folders list (anchored pop-up on long press or swipe right)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(slotHorizMod)
                            .onGloballyPositioned { coords ->
                                if (!browsingAlphabet && abs(rawDragY) < 1f && outerHeightPx > 0f) {
                                    val offset = (coords.positionInWindow().y - outerTopWindowY).coerceAtLeast(0f)
                                    if (abs(offset - measuredFavOffsetPx) > 2f) {
                                        measuredFavOffsetPx = offset
                                    }
                                }
                            }
                    ) {
                        if (homeItems.isEmpty()) {
                            Text(
                                text = "Swipe up to search or long press screen to customize",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
                                textAlign = composeTextAlign,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenSearch() }
                                    .padding(vertical = 12.dp)
                            )
                        } else {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = horizontalAlignment,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                homeItems.forEach { item ->
                                    when (item) {
                                        is HomeListItem.AppItem -> {
                                            val app = item.app
                                            val unreadCount = if (showBadges) (unreadCounts[app.packageName] ?: 0) else 0
                                            val inlinePreview = previewByPackage[app.packageName]
                                            VegaAppRow(
                                                app = app,
                                                unreadCount = unreadCount,
                                                inlinePreview = inlinePreview,
                                                nowMs = nowMs,
                                                showIcon = showIcons,
                                                iconLoader = iconLoader,
                                                iconPackPackage = iconPackPackage,
                                                monochromeTint = monochromeAppIcons,
                                                iconThemeStyle = iconThemeStyle,
                                                iconShape = iconShape,
                                                iconSizeDp = iconSizeDp,
                                                fontSizeSp = 23f * fontScale,
                                                horizontalAlignment = horizontalAlignment,
                                                textAlign = composeTextAlign,
                                                fullWidthClick = false,
                                                onClick = { onLaunchApp(app) },
                                                onPopup = { anchorY -> onAppPopup(app, anchorY) },
                                                onPreviewClick = { preview ->
                                                    if (!NotificationStore.openPreview(preview)) {
                                                        onLaunchApp(app)
                                                    }
                                                },
                                                onDismissNotification = { preview ->
                                                    NotificationStore.dismissNotification(preview.key)
                                                }
                                            )
                                        }
                                        is HomeListItem.FolderItem -> {
                                            val folder = item.folder
                                            val folderApps = folder.appKeys.mapNotNull { visibleByKey[it] }
                                            val unreadInFolder = if (showBadges) {
                                                folderApps.sumOf { unreadCounts[it.packageName] ?: 0 }
                                            } else 0
                                            HomeFolderRow(
                                                folder = folder,
                                                unreadCount = unreadInFolder,
                                                showIcon = showIcons,
                                                iconLoader = iconLoader,
                                                iconPackPackage = iconPackPackage,
                                                monochromeTint = monochromeAppIcons,
                                                iconThemeStyle = iconThemeStyle,
                                                iconShape = iconShape,
                                                iconSizeDp = iconSizeDp,
                                                fontSizeSp = 23f * fontScale,
                                                horizontalAlignment = horizontalAlignment,
                                                onClick = { anchorY -> onOpenFolder(folder, anchorY) },
                                                onLongPress = { onEditFolder(folder) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (belowFavWidgets.isNotEmpty()) {
                        Spacer(Modifier.height(14.dp))
                        WidgetArea(
                            widgets = belowFavWidgets,
                            stackWidgets = stackWidgets,
                            globalFillScreen = widgetFillScreen,
                            showHomeWave = showHomeWave,
                            widgetHelper = widgetHelper,
                            onManageWidgets = onManageWidgets,
                            onWidgetLongPress = onWidgetLongPress
                        )
                    }

                    if (!isDefaultHome) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(slotHorizMod)
                                .padding(top = 12.dp, bottom = 10.dp),
                            horizontalArrangement = Arrangement.Start,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = onRequestDefaultHome,
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                            ) {
                                Text(
                                    text = "Set as default home",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    if (widgets.isEmpty() && headerPosition == HomeHeaderPosition.ABOVE_APPS) {
                        Spacer(Modifier.weight(0.44f))
                    }
                    Spacer(Modifier.height(22.dp))
                }
            }
        }

        // Right-edge Alphabet Wave aligned to where the Home app list starts
        if (showHomeWave && visibleApps.isNotEmpty()) {
            val bottomReservePx = with(density) { 124.dp.toPx() }
            val minWaveHeightPx = with(density) { 210.dp.toPx() }
            val minTopPx = with(density) { 64.dp.toPx() }
            val fallbackTopPx = with(density) { 280.dp.toPx() }
            val maxTopPx = (outerHeightPx - bottomReservePx - minWaveHeightPx).coerceAtLeast(minTopPx)
            val computedTopPx = (if (measuredFavOffsetPx > 0f) measuredFavOffsetPx else fallbackTopPx)
                .coerceIn(minTopPx, maxTopPx)
            val activeTopPx = if (wavePointerY >= 0f && lockedWaveTopPx > 0f) lockedWaveTopPx else computedTopPx
            val waveTopDp = with(density) { activeTopPx.toDp() }

            AlphabetWave(
                letters = availableLetters,
                activeLetter = waveActiveLetter,
                pointerY = wavePointerY,
                minimalIdle = false,
                idleAlpha = if (browsingAlphabet) 0.78f else 0.62f,
                onScrub = { letter, y, isDrag ->
                    if (lockedWaveTopPx <= 0f) {
                        lockedWaveTopPx = computedTopPx
                    }
                    wavePointerY = y
                    if (!browsingAlphabet) {
                        onBrowsingAlphabetChange(true)
                    }
                    if (letter != waveActiveLetter) {
                        waveActiveLetter = letter
                        val tick = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                            HapticFeedbackConstants.TEXT_HANDLE_MOVE
                        } else {
                            HapticFeedbackConstants.CLOCK_TICK
                        }
                        view.performHapticFeedback(tick)
                        val targetIdx = sectionIndices[letter] ?: 0
                        coroutineScope.launch {
                            if (isDrag) {
                                alphaListState.scrollToItem(targetIdx)
                            } else {
                                alphaListState.animateScrollToItem(targetIdx)
                            }
                        }
                    }
                },
                onRelease = {
                    waveActiveLetter = null
                    wavePointerY = -1f
                    lockedWaveTopPx = -1f
                },
                modifier = Modifier.padding(top = waveTopDp, bottom = 120.dp)
            )
        }

        // Larger, raised themeable & gesture-customizable floating circle button at bottom-right
        HomeFloatingActionButton(
            style = homeButtonStyle,
            iconChoice = homeButtonIcon,
            forceSearchIcon = browsingAlphabet,
            tapBinding = gestures[GestureTrigger.BUTTON_TAP],
            doubleTapBinding = gestures[GestureTrigger.BUTTON_DOUBLE_TAP],
            swipeUpBinding = gestures[GestureTrigger.BUTTON_SWIPE_UP],
            swipeDownBinding = gestures[GestureTrigger.BUTTON_SWIPE_DOWN],
            visibleApps = visibleApps,
            iconLoader = iconLoader,
            iconPackPackage = iconPackPackage,
            monochromeAppIcons = monochromeAppIcons,
            iconThemeStyle = iconThemeStyle,
            iconShape = iconShape,
            onGesture = onGesture,
            onSearchOverride = if (browsingAlphabet) onOpenSearch else null,
            onLongPress = onCustomizeFloatingButton,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 24.dp, bottom = 52.dp)
        )
    }
}

private fun weatherIconForCode(code: Int): ImageVector = when (code) {
    0, 1 -> Icons.Rounded.WbSunny
    2, 3, 45, 48 -> Icons.Rounded.Cloud
    51, 53, 55, 56, 57 -> Icons.Rounded.Grain
    61, 63, 65, 66, 67, 80, 81, 82 -> Icons.Rounded.WaterDrop
    71, 73, 75, 77, 85, 86 -> Icons.Rounded.AcUnit
    95, 96, 99 -> Icons.Rounded.Thunderstorm
    else -> Icons.Rounded.Cloud
}

@Composable
internal fun ClockHeader(
    nowMs: Long,
    style: ClockStyle,
    clockFormatMode: Int,
    scale: Float,
    textAlign: TextAlign,
    onClockClick: () -> Unit,
    onDateClick: () -> Unit,
    compactPreview: Boolean = false
) {
    if (style == ClockStyle.HIDDEN) {
        if (compactPreview) {
            Text(
                text = "Clock hidden",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val context = LocalContext.current
    val is24h = when (clockFormatMode) {
        SettingsStore.CLOCK_FORMAT_12H -> false
        SettingsStore.CLOCK_FORMAT_24H -> true
        else -> DateFormat.is24HourFormat(context)
    }

    val date = remember(nowMs) { Date(nowMs) }
    val cal = remember(nowMs) { java.util.Calendar.getInstance().apply { time = date } }
    val hour24 = cal.get(java.util.Calendar.HOUR_OF_DAY)
    val hour12 = cal.get(java.util.Calendar.HOUR).let { if (it == 0) 12 else it }
    val minute = cal.get(java.util.Calendar.MINUTE)
    val hourNum = if (is24h) hour24 else hour12
    val hourPadded = String.format(Locale.US, "%02d", hourNum)
    val hourPlain = hourNum.toString()
    val minStr = String.format(Locale.US, "%02d", minute)
    val amPm = if (is24h) "" else SimpleDateFormat(" a", Locale.getDefault()).format(date)
    val timeText = "${if (is24h) hourPadded else hourPlain}:$minStr$amPm"
    val dateText = SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(date)
    val shortDate = SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(date)
    val upperDate = SimpleDateFormat("EEE · dd MMM", Locale.getDefault()).format(date).uppercase(Locale.getDefault())
    val dayOnly = SimpleDateFormat("EEEE", Locale.getDefault()).format(date)

    val s = if (compactPreview) scale * 0.62f else scale
    val primary = MaterialTheme.colorScheme.primary
    val onBg = MaterialTheme.colorScheme.onBackground
    val muted = onBg.copy(alpha = 0.76f)
    val clickClockMod = if (compactPreview) Modifier else Modifier.clip(RoundedCornerShape(10.dp)).clickable(onClick = onClockClick)
    val clickDateMod = if (compactPreview) Modifier else Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onDateClick)

    when (style) {
        ClockStyle.DIGITAL -> {
            Text(
                text = timeText,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = (46f * s).sp, fontWeight = FontWeight.Light, letterSpacing = (-1).sp
                ),
                color = onBg, textAlign = textAlign, modifier = clickClockMod
            )
            Spacer(Modifier.height(2.dp))
            Text(text = dateText, style = MaterialTheme.typography.bodyLarge.copy(fontSize = (15.5f * s).sp), color = muted, textAlign = textAlign, modifier = clickDateMod)
        }
        ClockStyle.STACKED -> {
            val stacked = buildAnnotatedString {
                withStyle(SpanStyle(color = primary)) { append(hourPadded.take(1)) }
                withStyle(SpanStyle(color = onBg)) { append(hourPadded.drop(1)) }
                append("\n")
                withStyle(SpanStyle(color = onBg)) { append(minStr.take(1)) }
                withStyle(SpanStyle(color = primary)) { append(minStr.drop(1)) }
            }
            Text(
                text = stacked,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = (52f * s).sp, lineHeight = (50f * s).sp, fontWeight = FontWeight.Normal, letterSpacing = 2.sp
                ),
                textAlign = textAlign, modifier = clickClockMod
            )
            Spacer(Modifier.height(4.dp))
            Text(text = shortDate, style = MaterialTheme.typography.bodyMedium.copy(fontSize = (14.5f * s).sp, fontWeight = FontWeight.Medium), color = muted, textAlign = textAlign, modifier = clickDateMod)
        }
        ClockStyle.MINIMAL -> {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = timeText, style = MaterialTheme.typography.headlineMedium.copy(fontSize = (26f * s).sp), color = onBg, modifier = Modifier.alignByBaseline().then(clickClockMod))
                Text(text = shortDate, style = MaterialTheme.typography.bodyMedium.copy(fontSize = (14f * s).sp), color = muted, modifier = Modifier.alignByBaseline().then(clickDateMod))
            }
        }
        ClockStyle.IOS_LOCKSCREEN -> {
            Text(text = dateText, style = MaterialTheme.typography.bodyMedium.copy(fontSize = (15f * s).sp, fontWeight = FontWeight.Medium), color = muted, textAlign = textAlign, modifier = clickDateMod)
            Text(
                text = "$hourPlain:$minStr",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = (54f * s).sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-1.5).sp
                ),
                color = onBg, textAlign = textAlign, modifier = clickClockMod
            )
        }
        ClockStyle.COLOROS_AQUA -> {
            val styled = buildAnnotatedString {
                withStyle(SpanStyle(color = onBg, fontWeight = FontWeight.SemiBold)) { append(hourPadded) }
                withStyle(SpanStyle(color = primary, fontWeight = FontWeight.Bold)) { append(":") }
                withStyle(SpanStyle(color = primary, fontWeight = FontWeight.Medium)) { append(minStr) }
                if (amPm.isNotEmpty()) withStyle(SpanStyle(color = muted, fontSize = (18f * s).sp)) { append(amPm) }
            }
            Text(text = styled, style = MaterialTheme.typography.displayLarge.copy(fontSize = (46f * s).sp), textAlign = textAlign, modifier = clickClockMod)
            Spacer(Modifier.height(2.dp))
            Text(text = dateText, style = MaterialTheme.typography.bodyMedium.copy(fontSize = (14.5f * s).sp), color = muted, textAlign = textAlign, modifier = clickDateMod)
        }
        ClockStyle.EDITORIAL_SERIF -> {
            Text(
                text = timeText,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = FontFamily.Serif, fontSize = (48f * s).sp, fontWeight = FontWeight.Normal, letterSpacing = (-0.5).sp
                ),
                color = onBg, textAlign = textAlign, modifier = clickClockMod
            )
            Text(text = dateText, style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Serif, fontSize = (15f * s).sp), color = muted, textAlign = textAlign, modifier = clickDateMod)
        }
        ClockStyle.NOTHING_DOT -> {
            Text(
                text = "$hourPadded:$minStr",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = FontFamily.Monospace, fontSize = (44f * s).sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp
                ),
                color = onBg, textAlign = textAlign, modifier = clickClockMod
            )
            Spacer(Modifier.height(3.dp))
            Text(text = upperDate, style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace, fontSize = (12.5f * s).sp, letterSpacing = 1.8.sp), color = primary, textAlign = textAlign, modifier = clickDateMod)
        }
        ClockStyle.BOLD_BLOCK -> {
            val bold = buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.Black, color = onBg)) { append(hourPadded) }
                withStyle(SpanStyle(fontWeight = FontWeight.ExtraLight, color = muted)) { append(":$minStr") }
            }
            Text(text = bold, style = MaterialTheme.typography.displayLarge.copy(fontSize = (50f * s).sp, letterSpacing = (-1).sp), textAlign = textAlign, modifier = clickClockMod)
            Text(text = dateText, style = MaterialTheme.typography.bodyMedium.copy(fontSize = (14.5f * s).sp), color = muted, textAlign = textAlign, modifier = clickDateMod)
        }
        ClockStyle.OUTLINE_GLOW -> {
            Text(
                text = "$hourPadded:$minStr$amPm",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = (46f * s).sp, fontWeight = FontWeight.Thin, letterSpacing = 1.sp
                ),
                color = onBg.copy(alpha = 0.72f), textAlign = textAlign, modifier = clickClockMod
            )
            Text(text = shortDate, style = MaterialTheme.typography.bodySmall.copy(fontSize = (13.5f * s).sp), color = primary.copy(alpha = 0.85f), textAlign = textAlign, modifier = clickDateMod)
        }
        ClockStyle.VERTICAL_RULE -> {
            Column(horizontalAlignment = when (textAlign) { TextAlign.Center -> Alignment.CenterHorizontally; TextAlign.End -> Alignment.End; else -> Alignment.Start }) {
                Text(text = hourPadded, style = MaterialTheme.typography.displayMedium.copy(fontSize = (40f * s).sp, fontWeight = FontWeight.Bold), color = onBg, modifier = clickClockMod)
                Box(modifier = Modifier.width(34.dp).height(2.dp).background(primary, CircleShape))
                Text(text = minStr, style = MaterialTheme.typography.displayMedium.copy(fontSize = (40f * s).sp, fontWeight = FontWeight.Light), color = primary, modifier = clickClockMod)
                Spacer(Modifier.height(3.dp))
                Text(text = shortDate, style = MaterialTheme.typography.labelMedium.copy(fontSize = (13f * s).sp), color = muted, modifier = clickDateMod)
            }
        }
        ClockStyle.SIDE_BY_SIDE -> {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = clickClockMod) {
                Text(text = "$hourPlain:$minStr", style = MaterialTheme.typography.displayMedium.copy(fontSize = (42f * s).sp, fontWeight = FontWeight.Medium), color = onBg)
                Spacer(Modifier.width(12.dp))
                Box(modifier = Modifier.width(2.5.dp).height((34f * s).dp).background(primary, CircleShape))
                Spacer(Modifier.width(12.dp))
                Column(modifier = clickDateMod) {
                    Text(text = dayOnly.uppercase(Locale.getDefault()), style = MaterialTheme.typography.labelMedium.copy(fontSize = (12f * s).sp, fontWeight = FontWeight.Bold), color = primary)
                    Text(text = SimpleDateFormat("MMM d", Locale.getDefault()).format(date), style = MaterialTheme.typography.bodyMedium.copy(fontSize = (14f * s).sp), color = muted)
                }
            }
        }
        ClockStyle.CAPSULE_PILL -> {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f)),
                modifier = clickClockMod
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = (16f * s).dp, vertical = (8f * s).dp)) {
                    Text(text = timeText, style = MaterialTheme.typography.headlineSmall.copy(fontSize = (24f * s).sp, fontWeight = FontWeight.SemiBold), color = onBg)
                    Spacer(Modifier.width(10.dp))
                    Text(text = shortDate, style = MaterialTheme.typography.bodySmall.copy(fontSize = (13f * s).sp), color = muted)
                }
            }
        }
        ClockStyle.ACCENT_HOURS -> {
            val txt = buildAnnotatedString {
                withStyle(SpanStyle(color = primary, fontWeight = FontWeight.SemiBold)) { append(hourPlain) }
                withStyle(SpanStyle(color = muted)) { append(":") }
                withStyle(SpanStyle(color = onBg, fontWeight = FontWeight.Light)) { append(minStr) }
                if (amPm.isNotEmpty()) withStyle(SpanStyle(color = muted, fontSize = (17f * s).sp)) { append(amPm) }
            }
            Text(text = txt, style = MaterialTheme.typography.displayLarge.copy(fontSize = (46f * s).sp), textAlign = textAlign, modifier = clickClockMod)
            Text(text = dateText, style = MaterialTheme.typography.bodyMedium.copy(fontSize = (14.5f * s).sp), color = muted, textAlign = textAlign, modifier = clickDateMod)
        }
        ClockStyle.ACCENT_MINUTES -> {
            val txt = buildAnnotatedString {
                withStyle(SpanStyle(color = onBg, fontWeight = FontWeight.Light)) { append(hourPlain) }
                withStyle(SpanStyle(color = muted)) { append(":") }
                withStyle(SpanStyle(color = primary, fontWeight = FontWeight.SemiBold)) { append(minStr) }
                if (amPm.isNotEmpty()) withStyle(SpanStyle(color = muted, fontSize = (17f * s).sp)) { append(amPm) }
            }
            Text(text = txt, style = MaterialTheme.typography.displayLarge.copy(fontSize = (46f * s).sp), textAlign = textAlign, modifier = clickClockMod)
            Text(text = dateText, style = MaterialTheme.typography.bodyMedium.copy(fontSize = (14.5f * s).sp), color = muted, textAlign = textAlign, modifier = clickDateMod)
        }
        ClockStyle.MONO_TERMINAL -> {
            Text(text = "$hourPadded:$minStr", style = MaterialTheme.typography.displayMedium.copy(fontFamily = FontFamily.Monospace, fontSize = (42f * s).sp, fontWeight = FontWeight.Medium), color = onBg, textAlign = textAlign, modifier = clickClockMod)
            Text(text = "> $upperDate", style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace, fontSize = (12.5f * s).sp), color = primary.copy(alpha = 0.88f), textAlign = textAlign, modifier = clickDateMod)
        }
        ClockStyle.WORLD_TICKER -> {
            Text(
                text = "${dayOnly.uppercase(Locale.getDefault())}  ·  $timeText  ·  ${SimpleDateFormat("MMM d", Locale.getDefault()).format(date).uppercase(Locale.getDefault())}",
                style = MaterialTheme.typography.labelLarge.copy(fontSize = (14f * s).sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp),
                color = onBg, textAlign = textAlign, modifier = clickClockMod
            )
        }
        ClockStyle.BIG_HOUR_TINY_MIN -> {
            Row(verticalAlignment = Alignment.Top, modifier = clickClockMod) {
                Text(text = hourPadded, style = MaterialTheme.typography.displayLarge.copy(fontSize = (58f * s).sp, fontWeight = FontWeight.Light), color = onBg)
                Column(modifier = Modifier.padding(start = 6.dp, top = (8f * s).dp)) {
                    Text(text = ":$minStr", style = MaterialTheme.typography.headlineSmall.copy(fontSize = (22f * s).sp, fontWeight = FontWeight.SemiBold), color = primary)
                    if (amPm.isNotEmpty()) Text(text = amPm.trim(), style = MaterialTheme.typography.labelSmall.copy(fontSize = (11f * s).sp), color = muted)
                }
            }
            Text(text = dateText, style = MaterialTheme.typography.bodyMedium.copy(fontSize = (14.5f * s).sp), color = muted, textAlign = textAlign, modifier = clickDateMod)
        }
        ClockStyle.SOFT_HALO -> {
            Box(contentAlignment = Alignment.CenterStart, modifier = clickClockMod) {
                Box(
                    modifier = Modifier
                        .size(width = (120f * s).dp, height = (48f * s).dp)
                        .background(
                            Brush.radialGradient(listOf(primary.copy(alpha = 0.28f), Color.Transparent)),
                            CircleShape
                        )
                )
                Column {
                    Text(text = timeText, style = MaterialTheme.typography.displayLarge.copy(fontSize = (46f * s).sp, fontWeight = FontWeight.Normal), color = onBg, textAlign = textAlign)
                    Text(text = dateText, style = MaterialTheme.typography.bodyMedium.copy(fontSize = (14.5f * s).sp), color = muted, textAlign = textAlign, modifier = clickDateMod)
                }
            }
        }
        ClockStyle.FRAMED_CARD -> {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.32f),
                border = BorderStroke(1.dp, onBg.copy(alpha = 0.20f)),
                modifier = clickClockMod
            ) {
                Column(modifier = Modifier.padding(horizontal = (16f * s).dp, vertical = (10f * s).dp)) {
                    Text(text = timeText, style = MaterialTheme.typography.displaySmall.copy(fontSize = (36f * s).sp, fontWeight = FontWeight.Light), color = onBg)
                    Text(text = dateText, style = MaterialTheme.typography.bodySmall.copy(fontSize = (13.5f * s).sp), color = primary, modifier = clickDateMod)
                }
            }
        }
        ClockStyle.TWO_TONE_BAR -> {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = clickClockMod) {
                Box(modifier = Modifier.width(4.dp).height((52f * s).dp).background(primary, CircleShape))
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(text = timeText, style = MaterialTheme.typography.displayMedium.copy(fontSize = (40f * s).sp, fontWeight = FontWeight.Medium), color = onBg)
                    Text(text = dateText, style = MaterialTheme.typography.bodyMedium.copy(fontSize = (14f * s).sp), color = muted, modifier = clickDateMod)
                }
            }
        }
        ClockStyle.WORD_CLOCK -> {
            val phrase = remember(hourNum, minute) { formatWordClockTime(hourNum, minute) }
            Text(
                text = phrase,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = FontFamily.Serif, fontSize = (28f * s).sp, lineHeight = (33f * s).sp, fontWeight = FontWeight.Normal
                ),
                color = onBg, textAlign = textAlign, modifier = clickClockMod
            )
            Spacer(Modifier.height(3.dp))
            Text(text = shortDate, style = MaterialTheme.typography.bodyMedium.copy(fontSize = (14f * s).sp), color = primary, textAlign = textAlign, modifier = clickDateMod)
        }
        ClockStyle.BINARY_DOTS -> {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = clickClockMod) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (bit in 3 downTo 0) {
                            val on = ((hour24 shr bit) and 1) == 1
                            Box(modifier = Modifier.size((7f * s).dp).clip(CircleShape).background(if (on) primary else onBg.copy(alpha = 0.22f)))
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (bit in 5 downTo 0) {
                            val on = ((minute shr bit) and 1) == 1
                            Box(modifier = Modifier.size((6f * s).dp).clip(CircleShape).background(if (on) onBg else onBg.copy(alpha = 0.20f)))
                        }
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(text = "$hourPadded:$minStr", style = MaterialTheme.typography.headlineMedium.copy(fontSize = (28f * s).sp, fontWeight = FontWeight.Medium), color = onBg)
                    Text(text = shortDate, style = MaterialTheme.typography.bodySmall.copy(fontSize = (13f * s).sp), color = muted, modifier = clickDateMod)
                }
            }
        }
        ClockStyle.ANALOG_MINIMAL -> {
            AnalogClockCanvas(
                hour = hour12,
                minute = minute,
                accentColor = primary,
                dialColor = onBg,
                modifier = Modifier.size((84f * s).dp).then(clickClockMod)
            )
            Spacer(Modifier.height(4.dp))
            Text(text = dateText, style = MaterialTheme.typography.bodyMedium.copy(fontSize = (14.5f * s).sp), color = muted, textAlign = textAlign, modifier = clickDateMod)
        }
        ClockStyle.ANALOG_HYBRID -> {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = clickClockMod) {
                AnalogClockCanvas(
                    hour = hour12,
                    minute = minute,
                    accentColor = primary,
                    dialColor = onBg,
                    modifier = Modifier.size((54f * s).dp)
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(text = timeText, style = MaterialTheme.typography.headlineMedium.copy(fontSize = (30f * s).sp, fontWeight = FontWeight.Medium), color = onBg)
                    Text(text = shortDate, style = MaterialTheme.typography.bodySmall.copy(fontSize = (13.5f * s).sp), color = muted, modifier = clickDateMod)
                }
            }
        }
        ClockStyle.SWISS_RAIL -> {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = clickClockMod) {
                Box(modifier = Modifier.size((9f * s).dp).clip(CircleShape).background(Color(0xFFE53935)))
                Spacer(Modifier.width(10.dp))
                Text(text = "$hourPadded:$minStr", style = MaterialTheme.typography.displayMedium.copy(fontSize = (42f * s).sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp), color = onBg)
            }
            Text(text = upperDate, style = MaterialTheme.typography.labelMedium.copy(fontSize = (12.5f * s).sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.4.sp), color = muted, textAlign = textAlign, modifier = clickDateMod)
        }
        ClockStyle.RETRO_QUARTZ -> {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.55f),
                modifier = clickClockMod
            ) {
                Column(modifier = Modifier.padding(horizontal = (14f * s).dp, vertical = (7f * s).dp)) {
                    Text(text = "$hourPadded:$minStr$amPm", style = MaterialTheme.typography.headlineLarge.copy(fontFamily = FontFamily.Monospace, fontSize = (34f * s).sp, fontWeight = FontWeight.Bold), color = primary)
                    Text(text = upperDate, style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, fontSize = (11.5f * s).sp), color = muted, modifier = clickDateMod)
                }
            }
        }
        ClockStyle.DAY_HERO -> {
            Text(text = dayOnly, style = MaterialTheme.typography.displaySmall.copy(fontSize = (36f * s).sp, fontWeight = FontWeight.Bold), color = primary, textAlign = textAlign, modifier = clickDateMod)
            Text(text = "$timeText · ${SimpleDateFormat("MMM d", Locale.getDefault()).format(date)}", style = MaterialTheme.typography.titleMedium.copy(fontSize = (18f * s).sp, fontWeight = FontWeight.Normal), color = onBg, textAlign = textAlign, modifier = clickClockMod)
        }
        ClockStyle.ZEN_STRIP -> {
            Text(text = "$timeText · $shortDate", style = MaterialTheme.typography.titleLarge.copy(fontSize = (20f * s).sp, fontWeight = FontWeight.Light), color = onBg, textAlign = textAlign, modifier = clickClockMod)
        }
        ClockStyle.DUO_BUBBLE -> {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = clickClockMod) {
                Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.82f)) {
                    Text(text = hourPadded, style = MaterialTheme.typography.headlineLarge.copy(fontSize = (34f * s).sp, fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(horizontal = (12f * s).dp, vertical = (6f * s).dp))
                }
                Text(text = ":", style = MaterialTheme.typography.headlineLarge.copy(fontSize = (30f * s).sp, fontWeight = FontWeight.Bold), color = primary)
                Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f)) {
                    Text(text = minStr, style = MaterialTheme.typography.headlineLarge.copy(fontSize = (34f * s).sp, fontWeight = FontWeight.Bold), color = onBg, modifier = Modifier.padding(horizontal = (12f * s).dp, vertical = (6f * s).dp))
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(text = dateText, style = MaterialTheme.typography.bodySmall.copy(fontSize = (13.5f * s).sp), color = muted, textAlign = textAlign, modifier = clickDateMod)
        }
        ClockStyle.HIDDEN -> Unit
    }
}

@Composable
private fun AnalogClockCanvas(
    hour: Int,
    minute: Int,
    accentColor: Color,
    dialColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension * 0.45f
        drawCircle(color = dialColor.copy(alpha = 0.14f), radius = r, center = c)
        drawCircle(color = dialColor.copy(alpha = 0.55f), radius = r, center = c, style = Stroke(width = size.minDimension * 0.032f))

        for (i in 0 until 12) {
            val angle = Math.toRadians((i * 30 - 90).toDouble())
            val inner = if (i % 3 == 0) r * 0.78f else r * 0.86f
            val outer = r * 0.94f
            drawLine(
                color = dialColor.copy(alpha = if (i % 3 == 0) 0.78f else 0.35f),
                start = Offset(c.x + (inner * cos(angle)).toFloat(), c.y + (inner * sin(angle)).toFloat()),
                end = Offset(c.x + (outer * cos(angle)).toFloat(), c.y + (outer * sin(angle)).toFloat()),
                strokeWidth = size.minDimension * if (i % 3 == 0) 0.032f else 0.018f,
                cap = StrokeCap.Round
            )
        }

        val hAngle = Math.toRadians((((hour % 12) + minute / 60f) * 30f - 90f).toDouble())
        val mAngle = Math.toRadians((minute * 6f - 90f).toDouble())
        drawLine(
            color = dialColor,
            start = c,
            end = Offset(c.x + (r * 0.52f * cos(hAngle)).toFloat(), c.y + (r * 0.52f * sin(hAngle)).toFloat()),
            strokeWidth = size.minDimension * 0.055f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = accentColor,
            start = c,
            end = Offset(c.x + (r * 0.74f * cos(mAngle)).toFloat(), c.y + (r * 0.74f * sin(mAngle)).toFloat()),
            strokeWidth = size.minDimension * 0.038f,
            cap = StrokeCap.Round
        )
        drawCircle(color = accentColor, radius = size.minDimension * 0.05f, center = c)
    }
}

private fun formatWordClockTime(hour: Int, minute: Int): String {
    val ones = arrayOf(
        "twelve", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine",
        "ten", "eleven", "twelve", "thirteen", "fourteen", "fifteen", "sixteen", "seventeen",
        "eighteen", "nineteen"
    )
    val tens = arrayOf("", "", "twenty", "thirty", "forty", "fifty")
    val hWord = ones[hour % 12]
    return when {
        minute == 0 -> "$hWord o'clock"
        minute < 10 -> "$hWord oh ${ones[minute]}"
        minute < 20 -> "$hWord ${ones[minute]}"
        else -> {
            val t = tens[minute / 10]
            val o = minute % 10
            if (o == 0) "$hWord $t" else "$hWord $t ${ones[o]}"
        }
    }
}

@Composable
private fun CalendarLine(
    event: CalendarEventSummary,
    clockFormatMode: Int,
    textAlign: TextAlign,
    scale: Float,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val is24h = when (clockFormatMode) {
        SettingsStore.CLOCK_FORMAT_12H -> false
        SettingsStore.CLOCK_FORMAT_24H -> true
        else -> DateFormat.is24HourFormat(context)
    }
    val timeLabel = if (event.allDay) {
        "All day"
    } else {
        val fmt = SimpleDateFormat(if (is24h) "HH:mm" else "h:mm a", Locale.getDefault())
        fmt.format(Date(event.startTimeMs))
    }

    Text(
        text = "Next · $timeLabel · ${event.title}",
        style = MaterialTheme.typography.bodySmall.copy(fontSize = (13.5f * scale).sp),
        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.74f),
        textAlign = textAlign,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp)
    )
}

@Composable
private fun MusicControlsLine(
    playback: MediaPlaybackState,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.MusicNote,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = playback.title,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (playback.artist.isNotBlank()) {
                    Text(
                        text = playback.artist,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(onClick = onPrevious, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = onPlayPause, modifier = Modifier.size(34.dp)) {
                Icon(
                    if (playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (playback.isPlaying) "Pause" else "Play",
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(onClick = onNext, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Rounded.SkipNext, contentDescription = "Next", modifier = Modifier.size(18.dp))
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun VegaAppRow(
    app: AppEntry,
    unreadCount: Int,
    isHighlighted: Boolean = false,
    inlinePreview: NotificationPreview?,
    nowMs: Long = System.currentTimeMillis(),
    showIcon: Boolean,
    iconLoader: IconLoader,
    iconPackPackage: String,
    monochromeTint: Boolean = false,
    iconThemeStyle: IconThemeStyle = IconThemeStyle.ORIGINAL,
    iconShape: IconShape = IconShape.DEFAULT,
    iconSizeDp: Int = 28,
    fontSizeSp: Float,
    horizontalAlignment: Alignment.Horizontal,
    textAlign: TextAlign,
    fullWidthClick: Boolean = false,
    onClick: () -> Unit,
    onPopup: (Float?) -> Unit,
    onPreviewClick: (NotificationPreview) -> Unit,
    onDismissNotification: (NotificationPreview) -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    var rowCenterY by remember { mutableFloatStateOf(-1f) }
    val pressScale by animateFloatAsState(
        targetValue = when {
            pressed -> 0.965f
            isHighlighted -> 1.03f
            else -> 1f
        },
        animationSpec = tween(durationMillis = 100),
        label = "row_press_scale"
    )
    var swipeOffsetX by remember { mutableFloatStateOf(0f) }
    val animOffsetX by animateFloatAsState(
        targetValue = swipeOffsetX,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
        label = "row_swipe_x"
    )
    val swipeTriggerPx = with(LocalDensity.current) { 38.dp.toPx() }

    val boxAlignment = when (horizontalAlignment) {
        Alignment.CenterHorizontally -> Alignment.Center
        Alignment.End -> Alignment.CenterEnd
        else -> Alignment.CenterStart
    }
    val arrangement = when (horizontalAlignment) {
        Alignment.CenterHorizontally -> Arrangement.Center
        Alignment.End -> Arrangement.End
        else -> Arrangement.Start
    }

    var expandedNotif by remember(inlinePreview?.key) { mutableStateOf(false) }
    var replyText by remember(inlinePreview?.key) { mutableStateOf("") }
    val chevronRotation by animateFloatAsState(
        targetValue = if (expandedNotif) 90f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "notif_chevron_rot"
    )

    val rowWidthModifier = if (fullWidthClick || inlinePreview != null) {
        Modifier.fillMaxWidth()
    } else {
        Modifier
            .wrapContentWidth()
            .widthIn(min = 112.dp)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { coords ->
                rowCenterY = coords.boundsInWindow().center.y
            }
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
                translationX = animOffsetX
            },
        contentAlignment = boxAlignment
    ) {
        Column(
            modifier = rowWidthModifier
                // Only intercept right-swipes on the interactive app row itself so blank wallpaper passes through
                .pointerInput(app.componentKey, touchSlop) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        var totalDx = 0f
                        var totalDy = 0f
                        var lastPos = down.position
                        var claimingRightSwipe = false
                        var triggered = false

                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) {
                                swipeOffsetX = 0f
                                break
                            }
                            val delta = change.position - lastPos
                            lastPos = change.position
                            totalDx += delta.x
                            totalDy += delta.y

                            if (!claimingRightSwipe) {
                                if (totalDx < -touchSlop || abs(totalDy) > touchSlop * 1.15f) {
                                    swipeOffsetX = 0f
                                    break
                                }
                                if (totalDx > touchSlop && totalDx > abs(totalDy) * 1.25f) {
                                    claimingRightSwipe = true
                                }
                            }

                            if (claimingRightSwipe) {
                                change.consume()
                                swipeOffsetX = (totalDx * 0.6f).coerceIn(0f, swipeTriggerPx * 1.4f)
                                if (!triggered && swipeOffsetX >= swipeTriggerPx) {
                                    triggered = true
                                    swipeOffsetX = 0f
                                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                    onPopup(rowCenterY.takeIf { it >= 0f })
                                    break
                                }
                            }
                        }
                    }
                },
            horizontalAlignment = horizontalAlignment
        ) {
            if (inlinePreview == null) {
                Row(
                    modifier = Modifier
                        .then(if (fullWidthClick) Modifier.fillMaxWidth() else Modifier.wrapContentWidth())
                        .clip(RoundedCornerShape(10.dp))
                        .combinedClickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = onClick,
                            onLongClick = {
                                view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                onPopup(rowCenterY.takeIf { it >= 0f })
                            }
                        )
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = arrangement
                ) {
                    if (showIcon) {
                        LazyAppIcon(
                            app = app,
                            iconLoader = iconLoader,
                            packPackage = iconPackPackage,
                            size = iconSizeDp.dp,
                            monochromeTint = monochromeTint,
                            iconThemeStyle = iconThemeStyle,
                            iconShape = iconShape
                        )
                        Spacer(Modifier.width(14.dp))
                    }
                    Text(
                        text = app.displayLabel,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = fontSizeSp.sp,
                            fontWeight = FontWeight.Normal
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = textAlign,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (unreadCount > 0) {
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }
                    if (animOffsetX > 6f) {
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            } else {
                // Integrated app + notification block (no separate detached box; matches messaging-in-app aesthetic)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .combinedClickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = { onPreviewClick(inlinePreview) },
                            onLongClick = {
                                view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                onPopup(rowCenterY.takeIf { it >= 0f })
                            }
                        )
                        .padding(vertical = 7.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    if (showIcon) {
                        Box(modifier = Modifier.padding(top = 2.dp)) {
                            LazyAppIcon(
                                app = app,
                                iconLoader = iconLoader,
                                packPackage = iconPackPackage,
                                size = iconSizeDp.dp,
                                monochromeTint = monochromeTint,
                                iconThemeStyle = iconThemeStyle,
                                iconShape = iconShape
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = app.displayLabel,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontSize = fontSizeSp.sp,
                                    fontWeight = FontWeight.Normal
                                ),
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = " · ${formatNotifRelativeTime(inlinePreview.timestampMs, nowMs)}",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = (fontSizeSp * 0.62f).sp
                                ),
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.62f),
                                maxLines = 1
                            )
                            Spacer(Modifier.weight(1f))
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                        onDismissNotification(inlinePreview)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Dismiss notification",
                                    tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.56f),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Spacer(Modifier.width(2.dp))
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                        expandedNotif = !expandedNotif
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = if (expandedNotif) "Collapse notification" else "Expand notification",
                                    tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f),
                                    modifier = Modifier
                                        .size(18.dp)
                                        .graphicsLayer { rotationZ = chevronRotation }
                                )
                            }
                        }

                        if (inlinePreview.title.isNotBlank()) {
                            Text(
                                text = inlinePreview.title,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = (14.5f * (fontSizeSp / 23f).coerceIn(0.85f, 1.25f)).sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.90f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.clickable {
                                    expandedNotif = !expandedNotif
                                }
                            )
                        }

                        if (inlinePreview.text.isNotBlank()) {
                            Text(
                                text = inlinePreview.text,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = (13.5f * (fontSizeSp / 23f).coerceIn(0.85f, 1.25f)).sp,
                                    lineHeight = 18.sp
                                ),
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.76f),
                                maxLines = if (expandedNotif) 8 else 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .padding(top = 1.dp)
                                    .clickable { expandedNotif = !expandedNotif }
                            )
                        }

                        AnimatedVisibility(
                            visible = expandedNotif,
                            enter = fadeIn(tween(170)) + expandVertically(
                                spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow)
                            ),
                            exit = fadeOut(tween(130)) + shrinkVertically(tween(150))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (inlinePreview.canReply) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.78f),
                                        contentColor = MaterialTheme.colorScheme.onSurface,
                                        border = BorderStroke(
                                            0.5.dp,
                                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(modifier = Modifier.weight(1f)) {
                                                if (replyText.isEmpty()) {
                                                    Text(
                                                        text = "Reply directly…",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
                                                    )
                                                }
                                                BasicTextField(
                                                    value = replyText,
                                                    onValueChange = { replyText = it },
                                                    singleLine = true,
                                                    textStyle = MaterialTheme.typography.bodySmall.copy(
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    ),
                                                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                                    keyboardActions = KeyboardActions(
                                                        onSend = {
                                                            if (replyText.isNotBlank()) {
                                                                val sent = NotificationStore.sendInlineReply(
                                                                    context,
                                                                    inlinePreview.key,
                                                                    replyText.trim()
                                                                )
                                                                if (sent) {
                                                                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                                                    replyText = ""
                                                                    expandedNotif = false
                                                                }
                                                            }
                                                        }
                                                    ),
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    if (replyText.isNotBlank()) {
                                                        val sent = NotificationStore.sendInlineReply(
                                                            context,
                                                            inlinePreview.key,
                                                            replyText.trim()
                                                        )
                                                        if (sent) {
                                                            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                                            replyText = ""
                                                            expandedNotif = false
                                                        }
                                                    }
                                                },
                                                enabled = replyText.isNotBlank(),
                                                modifier = Modifier.size(30.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                                    contentDescription = "Send reply",
                                                    tint = if (replyText.isNotBlank()) {
                                                        MaterialTheme.colorScheme.primary
                                                    } else {
                                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                                    },
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        onClick = { onPreviewClick(inlinePreview) },
                                        shape = RoundedCornerShape(999.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    ) {
                                        Text(
                                            text = "Open",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                        )
                                    }
                                    Surface(
                                        onClick = { onDismissNotification(inlinePreview) },
                                        shape = RoundedCornerShape(999.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.80f),
                                        contentColor = MaterialTheme.colorScheme.onSurface
                                    ) {
                                        Text(
                                            text = "Dismiss",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatNotifRelativeTime(timestampMs: Long, nowMs: Long): String {
    val diffSec = ((nowMs - timestampMs) / 1000L).coerceAtLeast(0L)
    return when {
        diffSec < 60L -> "now"
        diffSec < 3600L -> "${diffSec / 60L}m"
        diffSec < 86_400L -> "${diffSec / 3600L}h"
        else -> "${diffSec / 86_400L}d"
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeFolderRow(
    folder: HomeFolder,
    unreadCount: Int,
    showIcon: Boolean,
    iconLoader: IconLoader,
    iconPackPackage: String,
    monochromeTint: Boolean,
    iconThemeStyle: IconThemeStyle,
    iconShape: IconShape,
    iconSizeDp: Int,
    fontSizeSp: Float,
    horizontalAlignment: Alignment.Horizontal,
    onClick: (Float?) -> Unit,
    onLongPress: () -> Unit
) {
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    var rowCenterY by remember { mutableFloatStateOf(-1f) }
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.965f else 1f,
        animationSpec = tween(durationMillis = 100),
        label = "folder_row_scale"
    )
    val boxAlignment = when (horizontalAlignment) {
        Alignment.CenterHorizontally -> Alignment.Center
        Alignment.End -> Alignment.CenterEnd
        else -> Alignment.CenterStart
    }
    val arrangement = when (horizontalAlignment) {
        Alignment.CenterHorizontally -> Arrangement.Center
        Alignment.End -> Arrangement.End
        else -> Arrangement.Start
    }
    val glyphVec = folderGlyphVector(folder.iconGlyph)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { coords ->
                rowCenterY = coords.boundsInWindow().center.y
            }
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            },
        contentAlignment = boxAlignment
    ) {
        Row(
            modifier = Modifier
                .wrapContentWidth()
                .widthIn(min = 112.dp)
                .clip(RoundedCornerShape(10.dp))
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = { onClick(rowCenterY.takeIf { it >= 0f }) },
                    onLongClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                        onLongPress()
                    }
                )
                .padding(vertical = 8.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = arrangement
        ) {
            if (showIcon) {
                LazyFolderIcon(
                    folder = folder,
                    iconLoader = iconLoader,
                    packPackage = iconPackPackage,
                    size = iconSizeDp.dp,
                    monochromeTint = monochromeTint,
                    iconThemeStyle = iconThemeStyle,
                    iconShape = iconShape
                )
                Spacer(Modifier.width(14.dp))
            } else {
                Icon(
                    imageVector = glyphVec,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(10.dp))
            }

            Text(
                text = folder.name,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = fontSizeSp.sp,
                    fontWeight = FontWeight.Normal
                ),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            val totalItems = folder.appKeys.size + folder.shortcuts.size
            if (totalItems > 0) {
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "$totalItems",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f)
                )
            }
            if (unreadCount > 0) {
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                )
            }
        }
    }
}

@Composable
private fun WidgetArea(
    widgets: List<WidgetEntry>,
    stackWidgets: Boolean,
    globalFillScreen: Boolean = false,
    showHomeWave: Boolean = false,
    widgetHelper: AppWidgetHelper,
    onManageWidgets: () -> Unit,
    onWidgetLongPress: (WidgetEntry) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (stackWidgets && widgets.size > 1) {
            val pagerState = rememberPagerState(pageCount = { widgets.size })
            val maxHeight = widgets.maxOf { it.heightDp }
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(maxHeight.dp)
            ) { page ->
                val entry = widgets[page]
                SingleWidgetCard(
                    entry = entry,
                    fillScreen = globalFillScreen || entry.fillScreen,
                    showHomeWave = showHomeWave,
                    widgetHelper = widgetHelper,
                    onLongPress = { onWidgetLongPress(entry) }
                )
            }
            Spacer(Modifier.height(6.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(widgets.size) { index ->
                    val selected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .size(if (selected) 7.dp else 5.dp)
                            .clip(CircleShape)
                            .background(
                                MaterialTheme.colorScheme.onBackground.copy(
                                    alpha = if (selected) 0.78f else 0.28f
                                )
                            )
                    )
                }
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Rounded.Widgets,
                    contentDescription = "Manage widgets",
                    tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.42f),
                    modifier = Modifier
                        .size(14.dp)
                        .clickable(onClick = onManageWidgets)
                )
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                widgets.forEach { entry ->
                    SingleWidgetCard(
                        entry = entry,
                        fillScreen = globalFillScreen || entry.fillScreen,
                        showHomeWave = showHomeWave,
                        widgetHelper = widgetHelper,
                        onLongPress = { onWidgetLongPress(entry) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SingleWidgetCard(
    entry: WidgetEntry,
    fillScreen: Boolean,
    showHomeWave: Boolean,
    widgetHelper: AppWidgetHelper,
    onLongPress: () -> Unit
) {
    val horizPad = if (fillScreen) {
        Modifier
    } else {
        Modifier.padding(start = 0.dp, end = 0.dp)
    }
    AndroidView(
        factory = { _ ->
            widgetHelper.createInteractiveContainer(entry.appWidgetId, onLongPress)
        },
        update = { container ->
            widgetHelper.findHostView(container)?.let { hostView ->
                val sideMargins = if (fillScreen) 8 else if (showHomeWave) 72 else 48
                val widthDp = container.resources.configuration.screenWidthDp - sideMargins
                widgetHelper.updateWidgetSize(hostView, widthDp.coerceAtLeast(200), entry.heightDp)
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .then(horizPad)
            .height(entry.heightDp.dp)
            .clip(RoundedCornerShape(if (fillScreen) 6.dp else 16.dp))
    )
}

@Composable
internal fun BatteryPresetIcon(
    percent: Int,
    isCharging: Boolean,
    preset: BatteryIconPreset,
    tint: Color,
    monochrome: Boolean = false,
    modifier: Modifier = Modifier
) {
    val isPureMono = monochrome || preset == BatteryIconPreset.ECO_LEAF
    val fillColor = when {
        isPureMono -> tint.copy(alpha = 0.92f)
        isCharging -> Color(0xFF34C759)
        percent <= 20 -> Color(0xFFFF453A)
        percent <= 35 -> Color(0xFFFF9F0A)
        else -> tint.copy(alpha = 0.92f)
    }
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val ratio = (percent.coerceIn(4, 100) / 100f)

        fun drawBatteryOutlineCapsule(swFrac: Float = 0.12f, filledInner: Boolean = true, barCount: Int = 0) {
            val capW = w * 0.10f
            val bodyW = w - capW - w * 0.05f
            val strokeW = (h * swFrac).coerceAtLeast(1.2f)
            val radius = h * 0.30f
            drawRoundRect(
                color = tint.copy(alpha = if (isPureMono) 0.85f else 0.58f),
                topLeft = Offset(strokeW * 0.5f, strokeW * 0.5f),
                size = Size((bodyW - strokeW).coerceAtLeast(2f), (h - strokeW).coerceAtLeast(2f)),
                cornerRadius = CornerRadius(radius, radius),
                style = Stroke(width = strokeW)
            )
            val capH = h * 0.44f
            drawRoundRect(
                color = tint.copy(alpha = if (isPureMono) 0.85f else 0.58f),
                topLeft = Offset(bodyW + w * 0.04f, (h - capH) / 2f),
                size = Size(capW, capH),
                cornerRadius = CornerRadius(capW * 0.6f, capW * 0.6f)
            )
            val pad = strokeW * 1.6f
            val innerMaxW = (bodyW - pad * 2f).coerceAtLeast(0f)
            val innerH = (h - pad * 2f).coerceAtLeast(1f)
            if (barCount > 0) {
                val activeBars = ((percent + 24) / 25).coerceIn(1, barCount)
                val gap = (innerMaxW * 0.08f).coerceAtLeast(1f)
                val segW = ((innerMaxW - gap * (barCount - 1)) / barCount).coerceAtLeast(1f)
                repeat(barCount) { idx ->
                    drawRoundRect(
                        color = if (idx < activeBars) fillColor else tint.copy(alpha = 0.22f),
                        topLeft = Offset(pad + idx * (segW + gap), pad),
                        size = Size(segW, innerH),
                        cornerRadius = CornerRadius(segW * 0.3f, segW * 0.3f)
                    )
                }
            } else if (filledInner) {
                val fillW = innerMaxW * ratio
                if (fillW > 0f) {
                    drawRoundRect(
                        color = fillColor,
                        topLeft = Offset(pad, pad),
                        size = Size(fillW, innerH),
                        cornerRadius = CornerRadius(radius * 0.6f, radius * 0.6f)
                    )
                }
            }
        }

        when (preset) {
            // Soft iOS: rounded filled capsule
            BatteryIconPreset.CAPSULE -> drawBatteryOutlineCapsule(swFrac = 0.12f, filledInner = true)
            // Aurora Glow: glowing halo + crisp ring gauge
            BatteryIconPreset.RING -> {
                val d = minOf(w, h)
                val topLeft = Offset((w - d) / 2f + 1.5f, (h - d) / 2f + 1.5f)
                val arcSize = Size((d - 3f).coerceAtLeast(2f), (d - 3f).coerceAtLeast(2f))
                val sw = (d * 0.18f).coerceAtLeast(1.6f)
                drawCircle(
                    brush = Brush.radialGradient(listOf(fillColor.copy(alpha = 0.28f), Color.Transparent), center = Offset(w * 0.5f, h * 0.5f), radius = d * 0.72f),
                    radius = d * 0.70f,
                    center = Offset(w * 0.5f, h * 0.5f)
                )
                drawArc(
                    color = tint.copy(alpha = 0.24f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = sw, cap = StrokeCap.Round)
                )
                drawArc(
                    color = fillColor,
                    startAngle = -90f,
                    sweepAngle = 360f * ratio,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = sw, cap = StrokeCap.Round)
                )
            }
            // Vivid Flat: saturated pill battery with crisp internal lightning accent
            BatteryIconPreset.BOLT -> {
                drawBatteryOutlineCapsule(swFrac = 0.11f, filledInner = true)
            }
            // Crisp Outline: uniform hairline battery matching hairline weather & footprints
            BatteryIconPreset.VERTICAL -> {
                val capW = w * 0.10f
                val bodyW = w - capW - w * 0.05f
                val sw = (h * 0.11f).coerceAtLeast(1.2f)
                val r = h * 0.28f
                drawRoundRect(
                    color = tint.copy(alpha = 0.90f),
                    topLeft = Offset(sw * 0.5f, sw * 0.5f),
                    size = Size((bodyW - sw).coerceAtLeast(2f), (h - sw).coerceAtLeast(2f)),
                    cornerRadius = CornerRadius(r, r),
                    style = Stroke(width = sw)
                )
                val capH = h * 0.42f
                drawRoundRect(
                    color = tint.copy(alpha = 0.90f),
                    topLeft = Offset(bodyW + w * 0.04f, (h - capH) / 2f),
                    size = Size(capW, capH),
                    cornerRadius = CornerRadius(capW * 0.5f, capW * 0.5f),
                    style = Stroke(width = sw * 0.85f)
                )
                val pad = sw * 2.0f
                val divX = pad + (bodyW - pad * 2f).coerceAtLeast(1f) * ratio
                drawLine(
                    color = tint.copy(alpha = 0.90f),
                    start = Offset(divX, pad),
                    end = Offset(divX, h - pad),
                    strokeWidth = sw * 0.95f,
                    cap = StrokeCap.Round
                )
            }
            // Duotone Glass: translucent pill track + smooth inner fill
            BatteryIconPreset.PILL_DOT -> {
                drawRoundRect(
                    color = tint.copy(alpha = 0.22f),
                    topLeft = Offset(0f, h * 0.12f),
                    size = Size(w * 0.90f, h * 0.76f),
                    cornerRadius = CornerRadius(h * 0.38f, h * 0.38f)
                )
                drawRoundRect(
                    color = fillColor,
                    topLeft = Offset(w * 0.05f, h * 0.24f),
                    size = Size((w * 0.80f * ratio).coerceAtLeast(h * 0.3f), h * 0.52f),
                    cornerRadius = CornerRadius(h * 0.26f, h * 0.26f)
                )
            }
            // Solid Bold: solid frame with 4 solid vertical cells inside
            BatteryIconPreset.BARS -> drawBatteryOutlineCapsule(swFrac = 0.14f, filledInner = false, barCount = 4)
            // Ring Dial: open 250° battery gauge
            BatteryIconPreset.GAUGE_ARC -> {
                val d = minOf(w, h)
                val sw = (d * 0.18f).coerceAtLeast(1.6f)
                val topLeft = Offset((w - d) / 2f + 1.5f, (h - d) / 2f + 1.5f)
                val arcSize = Size((d - 3f).coerceAtLeast(2f), (d - 3f).coerceAtLeast(2f))
                drawArc(
                    color = tint.copy(alpha = 0.24f),
                    startAngle = 145f,
                    sweepAngle = 250f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = sw, cap = StrokeCap.Round)
                )
                drawArc(
                    color = fillColor,
                    startAngle = 145f,
                    sweepAngle = 250f * ratio,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = sw, cap = StrokeCap.Round)
                )
            }
            // Micro Tiles: battery cell centered inside soft square/circle tile
            BatteryIconPreset.SHIELD -> {
                drawRoundRect(
                    color = tint.copy(alpha = 0.16f),
                    topLeft = Offset(0f, 0f),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(h * 0.32f, h * 0.32f)
                )
                val padX = w * 0.16f
                val padY = h * 0.26f
                drawRoundRect(
                    color = tint.copy(alpha = 0.38f),
                    topLeft = Offset(padX, padY),
                    size = Size(w - padX * 2f, h - padY * 2f),
                    cornerRadius = CornerRadius(h * 0.18f, h * 0.18f),
                    style = Stroke(width = 1.2f)
                )
                drawRoundRect(
                    color = fillColor,
                    topLeft = Offset(padX + 2f, padY + 2f),
                    size = Size(((w - padX * 2f - 4f) * ratio).coerceAtLeast(2f), (h - padY * 2f - 4f).coerceAtLeast(2f)),
                    cornerRadius = CornerRadius(h * 0.12f, h * 0.12f)
                )
            }
            // Geo Crisp: sleek vertical cell battery
            BatteryIconPreset.PULSE -> {
                val cellW = (h * 0.72f).coerceAtLeast(4f)
                val left = (w - cellW) / 2f
                val tipH = h * 0.13f
                val tipW = cellW * 0.46f
                drawRoundRect(
                    color = tint.copy(alpha = 0.65f),
                    topLeft = Offset((w - tipW) / 2f, 0f),
                    size = Size(tipW, tipH),
                    cornerRadius = CornerRadius(1.5f, 1.5f)
                )
                val sw = 1.2f
                val bodyTop = tipH + 1f
                val bodyH = (h - bodyTop - sw * 0.5f).coerceAtLeast(2f)
                drawRoundRect(
                    color = tint.copy(alpha = 0.65f),
                    topLeft = Offset(left, bodyTop),
                    size = Size(cellW, bodyH),
                    cornerRadius = CornerRadius(cellW * 0.22f, cellW * 0.22f),
                    style = Stroke(width = sw)
                )
                val pad = sw * 1.5f
                val fillH = (bodyH - pad * 2f).coerceAtLeast(1f) * ratio
                drawRoundRect(
                    color = fillColor,
                    topLeft = Offset(left + pad, bodyTop + bodyH - pad - fillH),
                    size = Size((cellW - pad * 2f).coerceAtLeast(1f), fillH),
                    cornerRadius = CornerRadius(cellW * 0.12f, cellW * 0.12f)
                )
            }
            // Monochrome Ink: 100% pure single-ink capsule battery (zero green/yellow/red color!)
            BatteryIconPreset.ECO_LEAF -> drawBatteryOutlineCapsule(swFrac = 0.13f, filledInner = true)
        }
    }
}

@Composable
internal fun StepsPresetIcon(
    preset: StepsIconPreset,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        fun drawDualSoles(outlined: Boolean = false, bold: Boolean = false, mono: Boolean = false) {
            val cMain = if (mono) tint.copy(alpha = 0.92f) else tint
            val cSec = if (mono) tint.copy(alpha = 0.85f) else tint.copy(alpha = 0.86f)
            if (outlined) {
                val sw = (w * 0.11f).coerceAtLeast(1.2f)
                drawOval(color = cMain, topLeft = Offset(w * 0.14f, h * 0.10f), size = Size(w * 0.28f, h * 0.44f), style = Stroke(width = sw))
                drawOval(color = cSec, topLeft = Offset(w * 0.18f, h * 0.61f), size = Size(w * 0.20f, h * 0.22f), style = Stroke(width = sw))
                drawOval(color = cMain, topLeft = Offset(w * 0.56f, h * 0.22f), size = Size(w * 0.28f, h * 0.44f), style = Stroke(width = sw))
                drawOval(color = cSec, topLeft = Offset(w * 0.59f, h * 0.72f), size = Size(w * 0.20f, h * 0.22f), style = Stroke(width = sw))
            } else {
                val wMul = if (bold) 1.08f else 1f
                drawOval(color = cMain, topLeft = Offset(w * 0.13f, h * 0.08f), size = Size(w * 0.28f * wMul, h * 0.45f))
                drawOval(color = cSec, topLeft = Offset(w * 0.17f, h * 0.60f), size = Size(w * 0.22f * wMul, h * 0.24f))
                drawOval(color = cMain.copy(alpha = 0.94f), topLeft = Offset(w * 0.55f, h * 0.21f), size = Size(w * 0.28f * wMul, h * 0.45f))
                drawOval(color = cSec, topLeft = Offset(w * 0.58f, h * 0.71f), size = Size(w * 0.22f * wMul, h * 0.23f))
            }
        }

        when (preset) {
            // Soft iOS: rounded soft dual soles
            StepsIconPreset.SOLES -> drawDualSoles(outlined = false)
            // Aurora Glow: glowing halo + circular step ring
            StepsIconPreset.RING -> {
                val sw = (w * 0.17f).coerceAtLeast(1.8f)
                drawCircle(
                    brush = Brush.radialGradient(listOf(tint.copy(alpha = 0.28f), Color.Transparent), center = Offset(w * 0.5f, h * 0.5f), radius = w * 0.72f),
                    radius = w * 0.70f,
                    center = Offset(w * 0.5f, h * 0.5f)
                )
                drawArc(
                    color = tint.copy(alpha = 0.24f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(sw / 2f + 1f, sw / 2f + 1f),
                    size = Size((w - sw - 2f).coerceAtLeast(2f), (h - sw - 2f).coerceAtLeast(2f)),
                    style = Stroke(width = sw, cap = StrokeCap.Round)
                )
                drawArc(
                    color = tint,
                    startAngle = -90f,
                    sweepAngle = 250f,
                    useCenter = false,
                    topLeft = Offset(sw / 2f + 1f, sw / 2f + 1f),
                    size = Size((w - sw - 2f).coerceAtLeast(2f), (h - sw - 2f).coerceAtLeast(2f)),
                    style = Stroke(width = sw, cap = StrokeCap.Round)
                )
            }
            // Vivid Flat: crisp ColorOS runner glyph
            StepsIconPreset.RUNNER -> {
                drawCircle(color = tint, radius = w * 0.11f, center = Offset(w * 0.64f, h * 0.18f))
                val sw = (w * 0.12f).coerceAtLeast(1.5f)
                drawLine(tint, Offset(w * 0.58f, h * 0.34f), Offset(w * 0.42f, h * 0.60f), strokeWidth = sw, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.34f, h * 0.44f), Offset(w * 0.76f, h * 0.42f), strokeWidth = sw * 0.85f, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.42f, h * 0.60f), Offset(w * 0.22f, h * 0.86f), strokeWidth = sw * 0.85f, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.42f, h * 0.60f), Offset(w * 0.72f, h * 0.86f), strokeWidth = sw * 0.85f, cap = StrokeCap.Round)
            }
            // Crisp Outline: hairline outlined dual footprints matching hairline weather & battery
            StepsIconPreset.PULSE -> drawDualSoles(outlined = true)
            // Duotone Glass: translucent circle + crisp mini footsteps
            StepsIconPreset.BADGE -> {
                drawCircle(color = tint.copy(alpha = 0.20f), radius = w * 0.48f, center = Offset(w * 0.5f, h * 0.5f))
                drawOval(color = tint, topLeft = Offset(w * 0.26f, h * 0.24f), size = Size(w * 0.19f, h * 0.33f))
                drawOval(color = tint, topLeft = Offset(w * 0.53f, h * 0.34f), size = Size(w * 0.19f, h * 0.33f))
            }
            // Solid Bold: heavy solid footsteps matching bold weather & bold battery
            StepsIconPreset.FLAME -> drawDualSoles(outlined = false, bold = true)
            // Ring Dial: 250° open dial gauge matching open arc battery gauge
            StepsIconPreset.CHEVRON -> {
                val sw = (w * 0.17f).coerceAtLeast(1.6f)
                drawArc(
                    color = tint.copy(alpha = 0.24f),
                    startAngle = 145f,
                    sweepAngle = 250f,
                    useCenter = false,
                    topLeft = Offset(sw / 2f + 1f, sw / 2f + 1f),
                    size = Size((w - sw - 2f).coerceAtLeast(2f), (h - sw - 2f).coerceAtLeast(2f)),
                    style = Stroke(width = sw, cap = StrokeCap.Round)
                )
                drawArc(
                    color = tint,
                    startAngle = 145f,
                    sweepAngle = 175f,
                    useCenter = false,
                    topLeft = Offset(sw / 2f + 1f, sw / 2f + 1f),
                    size = Size((w - sw - 2f).coerceAtLeast(2f), (h - sw - 2f).coerceAtLeast(2f)),
                    style = Stroke(width = sw, cap = StrokeCap.Round)
                )
                drawCircle(color = tint, radius = w * 0.10f, center = Offset(w * 0.5f, h * 0.54f))
            }
            // Micro Tiles: rounded square tile badge with centered dual soles
            StepsIconPreset.DOTS -> {
                drawRoundRect(
                    color = tint.copy(alpha = 0.16f),
                    topLeft = Offset(0f, 0f),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(w * 0.32f, w * 0.32f)
                )
                drawOval(color = tint, topLeft = Offset(w * 0.25f, h * 0.23f), size = Size(w * 0.19f, h * 0.34f))
                drawOval(color = tint, topLeft = Offset(w * 0.54f, h * 0.35f), size = Size(w * 0.19f, h * 0.34f))
            }
            // Geo Crisp: geometric vertical pace bars matching vertical cell battery
            StepsIconPreset.TRAIL -> {
                val sw = (w * 0.14f).coerceAtLeast(1.5f)
                listOf(0.42f, 0.78f, 0.58f, 0.90f).forEachIndexed { idx, ratio ->
                    val x = w * (0.20f + idx * 0.20f)
                    drawLine(
                        color = tint.copy(alpha = if (idx % 2 == 0) 0.72f else 1f),
                        start = Offset(x, h * 0.88f),
                        end = Offset(x, h * (1f - ratio)),
                        strokeWidth = sw,
                        cap = StrokeCap.Round
                    )
                }
            }
            // Monochrome Ink: uniform pure monochrome dual soles matching monochrome weather & battery
            StepsIconPreset.FOOTPRINT -> drawDualSoles(outlined = true, mono = true)
        }
    }
}

@Composable
internal fun WeatherPresetIcon(
    code: Int,
    preset: WeatherIconPreset,
    colorMode: Boolean,
    tint: Color,
    modifier: Modifier = Modifier
) {
    val isClear = code in 0..1
    val isPartly = code == 2
    val isRain = code in listOf(51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82)
    val isSnow = code in listOf(71, 73, 75, 77, 85, 86)
    val isStorm = code in listOf(95, 96, 99)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val useColor = colorMode && preset != WeatherIconPreset.MONO_INK
        val sunCore = if (useColor) Color(0xFFFFCA28) else tint
        val sunWarm = if (useColor) Color(0xFFFF8F00) else tint.copy(alpha = 0.82f)
        val cloudTop = if (useColor) Color(0xFFF5FAFF) else tint.copy(alpha = 0.94f)
        val cloudBot = if (useColor) Color(0xFFCFD8DC) else tint.copy(alpha = 0.72f)
        val rainCol = if (useColor) Color(0xFF38BDF8) else tint.copy(alpha = 0.88f)
        val boltCol = if (useColor) Color(0xFFFFD54F) else tint
        val snowCol = if (useColor) Color(0xFFA5F3FC) else tint

        if (preset == WeatherIconPreset.BADGE) {
            drawRoundRect(
                color = tint.copy(alpha = 0.16f),
                topLeft = Offset(0f, 0f),
                size = Size(w, h),
                cornerRadius = CornerRadius(w * 0.32f, w * 0.32f)
            )
        } else if (preset == WeatherIconPreset.DUOTONE) {
            drawCircle(
                color = (if (isClear) sunCore else rainCol).copy(alpha = 0.20f),
                radius = w * 0.48f,
                center = Offset(w * 0.5f, h * 0.5f)
            )
        }

        val scale = if (preset == WeatherIconPreset.BADGE || preset == WeatherIconPreset.DUOTONE) 0.76f else 1f
        val offX = w * (1f - scale) / 2f
        val offY = h * (1f - scale) / 2f
        fun px(x: Float) = offX + w * x * scale
        fun py(y: Float) = offY + h * y * scale

        fun drawCloud(cx: Float, cy: Float, cScale: Float = 1f) {
            val cw = w * cScale * scale
            val ch = h * cScale * scale
            val strokeOnly = preset == WeatherIconPreset.THIN_LINE || preset == WeatherIconPreset.MONO_INK
            val flatSolid = preset == WeatherIconPreset.FLAT || preset == WeatherIconPreset.SOLID || preset == WeatherIconPreset.CRISP
            val alphaMul = if (preset == WeatherIconPreset.DUOTONE) 0.86f else 1f
            val brush = Brush.verticalGradient(listOf(cloudTop.copy(alpha = cloudTop.alpha * alphaMul), cloudBot.copy(alpha = cloudBot.alpha * alphaMul)))

            if (strokeOnly) {
                val sw = (w * 0.10f).coerceAtLeast(1.3f)
                drawRoundRect(
                    color = cloudTop,
                    topLeft = Offset(px(cx) - cw * 0.34f, py(cy) - ch * 0.04f),
                    size = Size(cw * 0.66f, ch * 0.30f),
                    cornerRadius = CornerRadius(cw * 0.16f, cw * 0.16f),
                    style = Stroke(width = sw)
                )
                drawCircle(color = cloudTop, radius = cw * 0.18f, center = Offset(px(cx) + cw * 0.02f, py(cy) - ch * 0.09f), style = Stroke(width = sw))
            } else if (flatSolid) {
                val cColor = if (preset == WeatherIconPreset.CRISP) cloudBot else cloudTop
                drawCircle(color = cColor, radius = cw * 0.21f, center = Offset(px(cx) - cw * 0.17f, py(cy) + ch * 0.04f))
                drawCircle(color = cColor, radius = cw * 0.25f, center = Offset(px(cx) + cw * 0.03f, py(cy) - ch * 0.04f))
                drawRoundRect(color = cColor, topLeft = Offset(px(cx) - cw * 0.35f, py(cy)), size = Size(cw * 0.62f, ch * 0.25f), cornerRadius = CornerRadius(cw * 0.14f, cw * 0.14f))
            } else {
                drawCircle(brush = brush, radius = cw * 0.22f, center = Offset(px(cx) - cw * 0.18f, py(cy) + ch * 0.04f))
                drawCircle(brush = brush, radius = cw * 0.26f, center = Offset(px(cx) + cw * 0.03f, py(cy) - ch * 0.04f))
                drawRoundRect(brush = brush, topLeft = Offset(px(cx) - cw * 0.36f, py(cy)), size = Size(cw * 0.62f, ch * 0.26f), cornerRadius = CornerRadius(cw * 0.14f, cw * 0.14f))
            }
        }

        fun drawSun(cx: Float, cy: Float, rFrac: Float) {
            val c = Offset(px(cx), py(cy))
            val r = w * rFrac * scale
            if (preset == WeatherIconPreset.GLOW || preset == WeatherIconPreset.LAYERED) {
                drawCircle(
                    brush = Brush.radialGradient(listOf(sunCore.copy(alpha = 0.34f), Color.Transparent), center = c, radius = r * 1.55f),
                    radius = r * 1.50f,
                    center = c
                )
            }
            if (preset == WeatherIconPreset.THIN_LINE || preset == WeatherIconPreset.MONO_INK) {
                drawCircle(color = sunCore, radius = r * 0.82f, center = c, style = Stroke(width = (w * 0.10f).coerceAtLeast(1.3f)))
            } else if (preset == WeatherIconPreset.ORB) {
                drawCircle(
                    color = sunCore.copy(alpha = 0.26f),
                    radius = r * 1.38f,
                    center = c,
                    style = Stroke(width = (w * 0.09f).coerceAtLeast(1.2f))
                )
                drawCircle(
                    brush = Brush.radialGradient(listOf(sunCore, sunWarm), center = Offset(c.x - r * 0.2f, c.y - r * 0.2f), radius = r * 1.2f),
                    radius = r * 0.92f,
                    center = c
                )
            } else if (preset == WeatherIconPreset.FLAT || preset == WeatherIconPreset.SOLID) {
                drawCircle(color = sunCore, radius = r, center = c)
            } else {
                drawCircle(
                    brush = Brush.radialGradient(listOf(sunCore, sunWarm), center = Offset(c.x - r * 0.18f, c.y - r * 0.18f), radius = r * 1.15f),
                    radius = r,
                    center = c
                )
            }
            if (preset == WeatherIconPreset.CRISP && isClear) {
                repeat(8) { i ->
                    val ang = Math.toRadians((i * 45).toDouble())
                    val r1 = r * 1.15f
                    val r2 = r * 1.48f
                    drawLine(
                        color = sunCore,
                        start = Offset(c.x + (r1 * cos(ang)).toFloat(), c.y + (r1 * sin(ang)).toFloat()),
                        end = Offset(c.x + (r2 * cos(ang)).toFloat(), c.y + (r2 * sin(ang)).toFloat()),
                        strokeWidth = (w * 0.08f).coerceAtLeast(1.2f),
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        when {
            isClear -> drawSun(0.50f, 0.50f, 0.30f)
            isPartly -> {
                drawSun(0.65f, 0.33f, 0.22f)
                drawCloud(0.54f, 0.54f, 0.90f)
            }
            isRain -> {
                drawCloud(0.56f, 0.38f, 0.90f)
                listOf(0.32f, 0.50f, 0.68f).forEach { rx ->
                    drawLine(
                        color = rainCol,
                        start = Offset(px(rx), py(0.70f)),
                        end = Offset(px(rx - 0.07f), py(0.90f)),
                        strokeWidth = (w * 0.09f).coerceAtLeast(1.2f),
                        cap = StrokeCap.Round
                    )
                }
            }
            isSnow -> {
                drawCloud(0.56f, 0.38f, 0.90f)
                listOf(0.32f, 0.50f, 0.68f).forEach { rx ->
                    drawCircle(color = snowCol, radius = w * 0.065f * scale, center = Offset(px(rx), py(0.80f)))
                }
            }
            isStorm -> {
                drawCloud(0.56f, 0.36f, 0.90f)
                val bolt = Path().apply {
                    moveTo(px(0.55f), py(0.52f))
                    lineTo(px(0.41f), py(0.72f))
                    lineTo(px(0.52f), py(0.72f))
                    lineTo(px(0.45f), py(0.94f))
                    lineTo(px(0.65f), py(0.66f))
                    lineTo(px(0.52f), py(0.66f))
                    close()
                }
                drawPath(bolt, color = boltCol)
            }
            else -> drawCloud(0.56f, 0.50f, 0.96f)
        }
    }
}

@Composable
private fun rememberBatteryStatus(enabled: Boolean): BatteryStatus? {
    val context = LocalContext.current
    var status by remember(enabled) { mutableStateOf<BatteryStatus?>(null) }

    DisposableEffect(context, enabled) {
        if (!enabled) {
            status = null
            return@DisposableEffect onDispose {}
        }
        fun parse(intent: Intent?): BatteryStatus? {
            if (intent == null) return null
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
            if (level < 0 || scale <= 0) return null
            val st = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            val charging = st == BatteryManager.BATTERY_STATUS_CHARGING || st == BatteryManager.BATTERY_STATUS_FULL
            return BatteryStatus(((level * 100f) / scale).roundToInt().coerceIn(0, 100), charging)
        }
        val sticky = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        status = parse(sticky)
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) {
                parse(intent)?.let { status = it }
            }
        }
        context.registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        onDispose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }
    return status
}

@Composable
private fun rememberTodaySteps(settings: SettingsStore, enabled: Boolean): Int? {
    val context = LocalContext.current
    var steps by remember(enabled) { mutableStateOf<Int?>(null) }

    DisposableEffect(context, enabled) {
        if (!enabled) {
            steps = null
            return@DisposableEffect onDispose {}
        }
        val granted = Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
            steps = null
            return@DisposableEffect onDispose {}
        }
        val sm = context.getSystemService(SensorManager::class.java)
        val sensor = sm?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        if (sensor == null) {
            steps = null
            return@DisposableEffect onDispose {}
        }
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                val total = event?.values?.firstOrNull()?.toInt() ?: return
                val today = dateFormat.format(Date())
                val baseline = settings.getOrUpdateStepBaseline(today, total)
                steps = (total - baseline).coerceAtLeast(0)
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        sm.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        onDispose {
            runCatching { sm.unregisterListener(listener) }
        }
    }
    return steps
}

@Composable
private fun rememberMinuteTicker(): Long {
    val context = LocalContext.current
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) {
                nowMs = System.currentTimeMillis()
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        context.registerReceiver(receiver, filter)
        onDispose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }
    return nowMs
}

@Composable
private fun HomeFloatingActionButton(
    style: HomeButtonStyle,
    iconChoice: HomeButtonIcon,
    forceSearchIcon: Boolean = false,
    tapBinding: GestureBinding?,
    doubleTapBinding: GestureBinding?,
    swipeUpBinding: GestureBinding?,
    swipeDownBinding: GestureBinding?,
    visibleApps: List<AppEntry>,
    iconLoader: IconLoader,
    iconPackPackage: String,
    monochromeAppIcons: Boolean,
    iconThemeStyle: IconThemeStyle = IconThemeStyle.ORIGINAL,
    iconShape: IconShape,
    onGesture: (GestureTrigger) -> Unit,
    onSearchOverride: (() -> Unit)? = null,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    val swipeThresholdPx = with(LocalDensity.current) { 26.dp.toPx() }
    var dragY by remember { mutableFloatStateOf(0f) }
    var pressed by remember { mutableStateOf(false) }

    val animDragY by animateFloatAsState(
        targetValue = dragY,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow),
        label = "home_fab_drag_y"
    )
    val animScale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "home_fab_scale"
    )

    val containerColor = when (style) {
        HomeButtonStyle.ACCENT_FILLED -> MaterialTheme.colorScheme.primary
        HomeButtonStyle.TONAL -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.94f)
        HomeButtonStyle.SURFACE_GLASS -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.80f)
        HomeButtonStyle.OUTLINED -> MaterialTheme.colorScheme.background.copy(alpha = 0.28f)
        HomeButtonStyle.ICON_ONLY -> Color.Transparent
    }
    val contentColor = when (style) {
        HomeButtonStyle.ACCENT_FILLED -> MaterialTheme.colorScheme.onPrimary
        HomeButtonStyle.TONAL -> MaterialTheme.colorScheme.onPrimaryContainer
        HomeButtonStyle.SURFACE_GLASS,
        HomeButtonStyle.OUTLINED,
        HomeButtonStyle.ICON_ONLY -> MaterialTheme.colorScheme.primary
    }
    val borderStroke = when (style) {
        HomeButtonStyle.SURFACE_GLASS -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
        HomeButtonStyle.OUTLINED -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.78f))
        else -> null
    }
    val elevation = when (style) {
        HomeButtonStyle.ACCENT_FILLED -> 6.dp
        HomeButtonStyle.TONAL -> 4.dp
        HomeButtonStyle.SURFACE_GLASS -> 2.dp
        HomeButtonStyle.OUTLINED,
        HomeButtonStyle.ICON_ONLY -> 0.dp
    }

    val hasTap = onSearchOverride != null || (tapBinding != null && tapBinding.action != GestureActionType.NONE)
    val hasDoubleTap = doubleTapBinding != null && doubleTapBinding.action != GestureActionType.NONE

    Surface(
        shape = CircleShape,
        color = containerColor,
        border = borderStroke,
        shadowElevation = elevation,
        tonalElevation = if (style == HomeButtonStyle.SURFACE_GLASS || style == HomeButtonStyle.TONAL) 4.dp else 0.dp,
        modifier = modifier
            .offset { IntOffset(0, animDragY.roundToInt()) }
            .graphicsLayer {
                scaleX = animScale
                scaleY = animScale
            }
            .pointerInput(swipeThresholdPx, swipeUpBinding, swipeDownBinding) {
                var accumDy = 0f
                var dragTriggered = false
                detectVerticalDragGestures(
                    onDragStart = {
                        accumDy = 0f
                        dragTriggered = false
                        pressed = false
                    },
                    onDragEnd = {
                        dragY = 0f
                        accumDy = 0f
                    },
                    onDragCancel = {
                        dragY = 0f
                        accumDy = 0f
                    },
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        accumDy += dragAmount
                        dragY = (accumDy * 0.38f).coerceIn(-36f, 36f)
                        if (!dragTriggered && abs(accumDy) >= swipeThresholdPx) {
                            dragTriggered = true
                            val trigger = if (accumDy < 0f) {
                                GestureTrigger.BUTTON_SWIPE_UP
                            } else {
                                GestureTrigger.BUTTON_SWIPE_DOWN
                            }
                            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                            onGesture(trigger)
                        }
                    }
                )
            }
            .pointerInput(hasTap, hasDoubleTap, onSearchOverride) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        try {
                            awaitRelease()
                        } finally {
                            pressed = false
                        }
                    },
                    onLongPress = {
                        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                        onLongPress()
                    },
                    onDoubleTap = if (hasDoubleTap) {
                        {
                            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                            onGesture(GestureTrigger.BUTTON_DOUBLE_TAP)
                        }
                    } else null,
                    onTap = if (hasTap) {
                        {
                            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                            if (onSearchOverride != null) {
                                onSearchOverride()
                            } else {
                                onGesture(GestureTrigger.BUTTON_TAP)
                            }
                        }
                    } else null
                )
            }
    ) {
        Box(
            modifier = Modifier.size(58.dp),
            contentAlignment = Alignment.Center
        ) {
            val matchedLaunchApp = if (
                !forceSearchIcon &&
                iconChoice == HomeButtonIcon.MATCH_ACTION &&
                tapBinding?.action == GestureActionType.LAUNCH_APP
            ) {
                visibleApps.firstOrNull { it.componentKey == tapBinding.appKey }
            } else null

            when {
                forceSearchIcon -> {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search apps",
                        tint = contentColor,
                        modifier = Modifier.size(26.dp)
                    )
                }
                matchedLaunchApp != null -> {
                    LazyAppIcon(
                        app = matchedLaunchApp,
                        iconLoader = iconLoader,
                        packPackage = iconPackPackage,
                        size = 28.dp,
                        monochromeTint = monochromeAppIcons,
                        iconThemeStyle = iconThemeStyle,
                        iconShape = iconShape
                    )
                }
                iconChoice == HomeButtonIcon.VEGA_STAR -> {
                    VegaStarGlyph(
                        tint = contentColor,
                        modifier = Modifier.size(30.dp)
                    )
                }
                else -> {
                    val vector = when (iconChoice) {
                        HomeButtonIcon.SEARCH -> Icons.Rounded.Search
                        HomeButtonIcon.APPS -> Icons.Rounded.Apps
                        HomeButtonIcon.SPARKLE -> Icons.Rounded.AutoAwesome
                        HomeButtonIcon.BOLT -> Icons.Rounded.Bolt
                        HomeButtonIcon.COMPASS -> Icons.Rounded.Explore
                        HomeButtonIcon.ADD -> Icons.Rounded.Add
                        HomeButtonIcon.VEGA_STAR -> Icons.Rounded.AutoAwesome
                        HomeButtonIcon.MATCH_ACTION -> when (tapBinding?.action) {
                            GestureActionType.APP_DRAWER -> Icons.Rounded.Apps
                            GestureActionType.SETTINGS -> Icons.Rounded.Settings
                            GestureActionType.NOTIFICATIONS -> Icons.Rounded.Notifications
                            GestureActionType.LOCK_SCREEN -> Icons.Rounded.Lock
                            GestureActionType.BLACKOUT_SLEEP -> Icons.Rounded.AutoAwesome
                            GestureActionType.LAUNCH_APP -> Icons.Rounded.Bolt
                            else -> Icons.Rounded.Search
                        }
                    }
                    Icon(
                        imageVector = vector,
                        contentDescription = "Quick action button",
                        tint = contentColor,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    }
}

@Composable
internal fun VegaStarGlyph(
    tint: Color,
    modifier: Modifier = Modifier
) {
    // Exact geometry from ic_launcher_foreground.xml (108x108 viewport, cropped tightly to artwork bounds)
    Canvas(modifier = modifier) {
        fun x(v: Float) = ((v - 18.5f) / 70f) * size.width
        fun y(v: Float) = ((v - 19f) / 70f) * size.height

        // Top slipstream bar: M22,40 L54,40 L50,44 L25,44 Z
        drawPath(
            Path().apply {
                moveTo(x(22f), y(40f))
                lineTo(x(54f), y(40f))
                lineTo(x(50f), y(44f))
                lineTo(x(25f), y(44f))
                close()
            },
            color = tint.copy(alpha = 0.55f)
        )
        // Center slipstream bar: M19,52 L56,52 L53,56 L22,56 Z
        drawPath(
            Path().apply {
                moveTo(x(19f), y(52f))
                lineTo(x(56f), y(52f))
                lineTo(x(53f), y(56f))
                lineTo(x(22f), y(56f))
                close()
            },
            color = tint.copy(alpha = 0.85f)
        )
        // Bottom slipstream bar: M27,64 L51,64 L48,68 L30,68 Z
        drawPath(
            Path().apply {
                moveTo(x(27f), y(64f))
                lineTo(x(51f), y(64f))
                lineTo(x(48f), y(68f))
                lineTo(x(30f), y(68f))
                close()
            },
            color = tint.copy(alpha = 0.45f)
        )
        // 4-point Vega Velocity Star: M68,26 C69,43 72,49 88,54 C72,59 69,65 68,82 C67,65 64,59 48,54 C64,49 67,43 68,26 Z
        drawPath(
            Path().apply {
                moveTo(x(68f), y(26f))
                cubicTo(x(69f), y(43f), x(72f), y(49f), x(88f), y(54f))
                cubicTo(x(72f), y(59f), x(69f), y(65f), x(68f), y(82f))
                cubicTo(x(67f), y(65f), x(64f), y(59f), x(48f), y(54f))
                cubicTo(x(64f), y(49f), x(67f), y(43f), x(68f), y(26f))
                close()
            },
            color = tint
        )
    }
}

