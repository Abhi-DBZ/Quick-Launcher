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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.DirectionsWalk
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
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
import androidx.compose.ui.text.font.FontWeight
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
import com.quicklauncher.app.data.MediaPlaybackState
import com.quicklauncher.app.data.NotificationPreview
import com.quicklauncher.app.data.SettingsStore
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
import kotlin.math.roundToInt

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
    onOpenFolder: (HomeFolder) -> Unit,
    onEditFolder: (HomeFolder) -> Unit,
    onCustomizeFloatingButton: () -> Unit,
    onManageWidgets: () -> Unit,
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
    val textSize by settings.textSize.collectAsState()
    val textAlign by settings.textAlign.collectAsState()
    val showIcons by settings.showHomeIcons.collectAsState()
    val showDrawerIcons by settings.showDrawerIcons.collectAsState()
    val monochromeAppIcons by settings.monochromeAppIcons.collectAsState()
    val iconShape by settings.iconShape.collectAsState()
    val iconSizeDp by settings.iconSizeDp.collectAsState()
    val iconPackPackage by settings.iconPackPackage.collectAsState()
    val showWeather by settings.showWeather.collectAsState()
    val weatherFahrenheit by settings.weatherUseFahrenheit.collectAsState()
    val weatherColorIcon by settings.weatherColorIcon.collectAsState()
    val showBatteryInfo by settings.showBatteryInfo.collectAsState()
    val showStepsInfo by settings.showStepsInfo.collectAsState()
    val showCalendar by settings.showCalendarEvent.collectAsState()
    val showMusic by settings.showMusicControls.collectAsState()
    val showBadges by settings.showNotificationBadges.collectAsState()
    val showNotifPreview by settings.showNotificationPreview.collectAsState()
    val selectedPreviewApps by settings.notificationPreviewApps.collectAsState()
    val widgets by settings.widgets.collectAsState()
    val widgetPos by settings.widgetPosition.collectAsState()
    val stackWidgets by settings.stackWidgets.collectAsState()
    val showHomeWave by settings.showHomeAlphabetWave.collectAsState()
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
            val allowed = if (selectedPreviewApps.isNotEmpty()) {
                selectedPreviewApps
            } else {
                favoriteApps.map { it.packageName }.toSet()
            }
            notifPreviews
                .filter { allowed.contains(it.packageName) }
                .distinctBy { it.packageName }
                .associateBy { it.packageName }
        }
    }

    val standalonePreview = remember(notifPreviews, previewByPackage, favoriteApps, showNotifPreview, selectedPreviewApps) {
        if (!showNotifPreview) null
        else {
            val favPkgs = favoriteApps.map { it.packageName }.toSet()
            if (selectedPreviewApps.isNotEmpty()) {
                notifPreviews.firstOrNull { selectedPreviewApps.contains(it.packageName) && !favPkgs.contains(it.packageName) }
            } else {
                if (previewByPackage.isEmpty()) notifPreviews.firstOrNull() else null
            }
        }
    }

    val swipeThresholdPx = with(LocalDensity.current) { 54.dp.toPx() }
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
            .pointerInput(swipeThresholdPx, widgets.isEmpty(), browsingAlphabet) {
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
                        if (absX > 24f || absY > 24f) {
                            if (absX > absY) {
                                rawDragX = (totalDx * 0.28f).coerceIn(-48f, 48f)
                                rawDragY = 0f
                            } else if (widgets.isEmpty() || (totalDy < 0f && scrollState.value >= scrollState.maxValue) || (totalDy > 0f && scrollState.value == 0)) {
                                rawDragY = (totalDy * 0.35f).coerceIn(-68f, 68f)
                                rawDragX = 0f
                            }
                        }

                        if (!triggered && (absX > swipeThresholdPx || absY > swipeThresholdPx)) {
                            if (absX > absY * 1.25f) {
                                triggered = true
                                change.consume()
                                rawDragX = 0f
                                rawDragY = 0f
                                onGesture(if (totalDx < 0f) GestureTrigger.SWIPE_LEFT else GestureTrigger.SWIPE_RIGHT)
                            } else if (absY > absX * 1.25f) {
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
                        if (!browsingAlphabet) onGesture(GestureTrigger.DOUBLE_TAP)
                    },
                    onLongPress = {
                        if (!browsingAlphabet) onGesture(GestureTrigger.LONG_PRESS)
                    }
                )
            }
    ) {
        // Main Home content OR in-place Alphabet Browse view
        AnimatedContent(
            targetState = browsingAlphabet,
            transitionSpec = {
                fadeIn(tween(150)) togetherWith fadeOut(tween(130))
            },
            label = "home_or_alphabet",
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = 24.dp,
                    end = if (showHomeWave) 48.dp else 24.dp,
                    top = 20.dp,
                    bottom = 16.dp
                )
                .graphicsLayer {
                    translationX = animDragX
                    translationY = animDragY
                    val dragFactor = (abs(animDragY) / 150f).coerceIn(0f, 0.25f)
                    alpha = 1f - dragFactor
                }
        ) { inAlphabetMode ->
            if (inAlphabetMode) {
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

                    LazyColumn(
                        state = alphaListState,
                        contentPadding = PaddingValues(top = 8.dp, bottom = 84.dp),
                        modifier = Modifier.fillMaxSize()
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
                                iconShape = iconShape,
                                iconSizeDp = iconSizeDp,
                                fontSizeSp = 20f * textSize.multiplier,
                                horizontalAlignment = Alignment.Start,
                                textAlign = TextAlign.Start,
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
                }
            } else {
                val contentModifier = if (widgets.isNotEmpty()) {
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                } else {
                    Modifier.fillMaxSize()
                }

                Column(
                    modifier = contentModifier,
                    horizontalAlignment = horizontalAlignment
                ) {
                    if (widgets.isNotEmpty() && widgetPos == WidgetPosition.TOP_ABOVE_CLOCK) {
                        WidgetArea(
                            widgets = widgets,
                            stackWidgets = stackWidgets,
                            widgetHelper = widgetHelper,
                            onManageWidgets = onManageWidgets
                        )
                        Spacer(Modifier.height(18.dp))
                    } else if (widgets.isEmpty() && headerPosition == HomeHeaderPosition.ABOVE_APPS) {
                        Spacer(Modifier.weight(1f))
                    }

                    // Clean Clock + Battery/Steps + Color/Mono Weather + Calendar (no top gear icon)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = horizontalAlignment
                    ) {
                        ClockHeader(
                            nowMs = nowMs,
                            style = clockStyle,
                            clockFormatMode = clockFormatMode,
                            scale = textSize.multiplier,
                            textAlign = composeTextAlign,
                            onClockClick = { SystemActions.openClockApp(context) },
                            onDateClick = { SystemActions.openCalendarApp(context) }
                        )

                        AnimatedVisibility(
                            visible = (showBatteryInfo && batteryStatus != null) || (showStepsInfo && todaySteps != null),
                            enter = fadeIn(tween(150)) + expandVertically(tween(150)),
                            exit = fadeOut(tween(110)) + shrinkVertically(tween(110))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.padding(top = 5.dp)
                            ) {
                                batteryStatus?.let { bat ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (bat.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                                            contentDescription = null,
                                            tint = if (bat.isCharging) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(Modifier.width(3.dp))
                                        Text(
                                            text = "${bat.percent}%",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontSize = (13.5f * textSize.multiplier).sp
                                            ),
                                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.74f)
                                        )
                                    }
                                }
                                todaySteps?.let { steps ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.DirectionsWalk,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(Modifier.width(3.dp))
                                        Text(
                                            text = "${NumberFormat.getIntegerInstance().format(steps)} steps",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontSize = (13.5f * textSize.multiplier).sp
                                            ),
                                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.74f)
                                        )
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(
                            visible = showWeather,
                            enter = fadeIn(tween(160)) + expandVertically(tween(160)),
                            exit = fadeOut(tween(120)) + shrinkVertically(tween(120))
                        ) {
                            Column(horizontalAlignment = horizontalAlignment) {
                                Spacer(Modifier.height(5.dp))
                                val weatherLine = weatherData?.let {
                                    WeatherParser.formatWeatherLine(it, weatherFahrenheit)
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            if (weatherLine != null) onRefreshWeather() else onOpenWeatherSettings()
                                        }
                                        .padding(vertical = 2.dp, horizontal = 2.dp)
                                ) {
                                    weatherData?.let { data ->
                                        if (weatherColorIcon) {
                                            ColorWeatherIcon(
                                                code = data.weatherCode,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        } else {
                                            Icon(
                                                imageVector = weatherIconForCode(data.weatherCode),
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.78f),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Spacer(Modifier.width(6.dp))
                                    }
                                    Text(
                                        text = weatherLine ?: "Tap to set weather city",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = (14.5f * textSize.multiplier).sp
                                        ),
                                        color = MaterialTheme.colorScheme.onBackground.copy(
                                            alpha = if (weatherLine != null) 0.78f else 0.48f
                                        ),
                                        textAlign = composeTextAlign
                                    )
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
                                        scale = textSize.multiplier,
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
                            Column {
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

                    if (widgets.isNotEmpty() && widgetPos == WidgetPosition.ABOVE_FAVORITES) {
                        Spacer(Modifier.height(16.dp))
                        WidgetArea(
                            widgets = widgets,
                            stackWidgets = stackWidgets,
                            widgetHelper = widgetHelper,
                            onManageWidgets = onManageWidgets
                        )
                    }

                    if (widgets.isEmpty() && headerPosition == HomeHeaderPosition.TOP) {
                        Spacer(Modifier.weight(1f))
                    } else {
                        Spacer(Modifier.height(22.dp))
                    }

                    // Favorite apps & folders list (anchored pop-up on long press or swipe right)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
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
                                                showIcon = showIcons,
                                                iconLoader = iconLoader,
                                                iconPackPackage = iconPackPackage,
                                                monochromeTint = monochromeAppIcons,
                                                iconShape = iconShape,
                                                iconSizeDp = iconSizeDp,
                                                fontSizeSp = 23f * textSize.multiplier,
                                                horizontalAlignment = horizontalAlignment,
                                                textAlign = composeTextAlign,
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
                                                previewApps = folderApps.take(4),
                                                unreadCount = unreadInFolder,
                                                showIcon = showIcons,
                                                iconLoader = iconLoader,
                                                iconPackPackage = iconPackPackage,
                                                monochromeTint = monochromeAppIcons,
                                                iconShape = iconShape,
                                                iconSizeDp = iconSizeDp,
                                                fontSizeSp = 23f * textSize.multiplier,
                                                horizontalAlignment = horizontalAlignment,
                                                onClick = { onOpenFolder(folder) },
                                                onLongPress = { onEditFolder(folder) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (widgets.isNotEmpty() && widgetPos == WidgetPosition.BELOW_FAVORITES) {
                        Spacer(Modifier.height(16.dp))
                        WidgetArea(
                            widgets = widgets,
                            stackWidgets = stackWidgets,
                            widgetHelper = widgetHelper,
                            onManageWidgets = onManageWidgets
                        )
                    }

                    AnimatedVisibility(
                        visible = standalonePreview != null,
                        enter = fadeIn(tween(180)) + expandVertically(tween(180)),
                        exit = fadeOut(tween(140)) + shrinkVertically(tween(140))
                    ) {
                        standalonePreview?.let { preview ->
                            Column {
                                Spacer(Modifier.height(14.dp))
                                NotificationPreviewCard(
                                    preview = preview,
                                    onClick = {
                                        if (!NotificationStore.openPreview(preview)) {
                                            favoriteApps.firstOrNull { it.packageName == preview.packageName }
                                                ?.let(onLaunchApp)
                                        }
                                    },
                                    onDismiss = {
                                        NotificationStore.dismissNotification(preview.key)
                                    }
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    // Bottom clearance + optional Default Home prompt on the left
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!isDefaultHome) {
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
                }
            }
        }

        // Right-edge Alphabet Wave aligned to where the Home app list starts
        if (showHomeWave && visibleApps.isNotEmpty()) {
            val bottomReservePx = with(density) { 104.dp.toPx() }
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
                modifier = Modifier.padding(top = waveTopDp, bottom = 100.dp)
            )
        }

        // Larger, higher themeable & gesture-customizable floating circle button at bottom-right
        HomeFloatingActionButton(
            style = homeButtonStyle,
            iconChoice = homeButtonIcon,
            tapBinding = gestures[GestureTrigger.BUTTON_TAP],
            doubleTapBinding = gestures[GestureTrigger.BUTTON_DOUBLE_TAP],
            swipeUpBinding = gestures[GestureTrigger.BUTTON_SWIPE_UP],
            swipeDownBinding = gestures[GestureTrigger.BUTTON_SWIPE_DOWN],
            visibleApps = visibleApps,
            iconLoader = iconLoader,
            iconPackPackage = iconPackPackage,
            monochromeAppIcons = monochromeAppIcons,
            iconShape = iconShape,
            onGesture = onGesture,
            onLongPress = onCustomizeFloatingButton,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 24.dp, bottom = 28.dp)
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
private fun ClockHeader(
    nowMs: Long,
    style: ClockStyle,
    clockFormatMode: Int,
    scale: Float,
    textAlign: TextAlign,
    onClockClick: () -> Unit,
    onDateClick: () -> Unit
) {
    if (style == ClockStyle.HIDDEN) return

    val context = LocalContext.current
    val is24h = when (clockFormatMode) {
        SettingsStore.CLOCK_FORMAT_12H -> false
        SettingsStore.CLOCK_FORMAT_24H -> true
        else -> DateFormat.is24HourFormat(context)
    }

    val date = remember(nowMs) { Date(nowMs) }
    val timePattern = if (is24h) "HH:mm" else "h:mm"
    val amPm = if (is24h) "" else SimpleDateFormat(" a", Locale.getDefault()).format(date)
    val timeText = SimpleDateFormat(timePattern, Locale.getDefault()).format(date) + amPm
    val dateText = SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(date)

    when (style) {
        ClockStyle.DIGITAL -> {
            Text(
                text = timeText,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = (46f * scale).sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-1).sp
                ),
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = textAlign,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onClockClick)
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = dateText,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = (16f * scale).sp,
                    fontWeight = FontWeight.Normal
                ),
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                textAlign = textAlign,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onDateClick)
            )
        }
        ClockStyle.STACKED -> {
            val hourStr = SimpleDateFormat(if (is24h) "HH" else "hh", Locale.getDefault()).format(date)
            val minStr = SimpleDateFormat("mm", Locale.getDefault()).format(date)
            val accent = MaterialTheme.colorScheme.primary
            val base = MaterialTheme.colorScheme.onBackground
            val stacked = buildAnnotatedString {
                withStyle(SpanStyle(color = accent)) { append(hourStr.take(1)) }
                withStyle(SpanStyle(color = base)) { append(hourStr.drop(1)) }
                append("\n")
                withStyle(SpanStyle(color = base)) { append(minStr.take(1)) }
                withStyle(SpanStyle(color = accent)) { append(minStr.drop(1)) }
            }
            Text(
                text = stacked,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = (54f * scale).sp,
                    lineHeight = (52f * scale).sp,
                    fontWeight = FontWeight.Normal,
                    letterSpacing = 2.sp
                ),
                textAlign = textAlign,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onClockClick)
            )
            Spacer(Modifier.height(6.dp))
            val compactDate = SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(date)
            Text(
                text = compactDate,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = (14.5f * scale).sp,
                    fontWeight = FontWeight.Medium
                ),
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.82f),
                textAlign = textAlign,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onDateClick)
            )
        }
        ClockStyle.MINIMAL -> {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = (26f * scale).sp,
                        fontWeight = FontWeight.Normal
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier
                        .alignByBaseline()
                        .clickable(onClick = onClockClick)
                )
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = (14f * scale).sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f),
                    modifier = Modifier
                        .alignByBaseline()
                        .clickable(onClick = onDateClick)
                )
            }
        }
        ClockStyle.HIDDEN -> Unit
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
    showIcon: Boolean,
    iconLoader: IconLoader,
    iconPackPackage: String,
    monochromeTint: Boolean = false,
    iconShape: IconShape = IconShape.DEFAULT,
    iconSizeDp: Int = 28,
    fontSizeSp: Float,
    horizontalAlignment: Alignment.Horizontal,
    textAlign: TextAlign,
    onClick: () -> Unit,
    onPopup: (Float?) -> Unit,
    onPreviewClick: (NotificationPreview) -> Unit,
    onDismissNotification: (NotificationPreview) -> Unit
) {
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

    val arrangement = when (horizontalAlignment) {
        Alignment.CenterHorizontally -> Arrangement.Center
        Alignment.End -> Arrangement.End
        else -> Arrangement.Start
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { coords ->
                rowCenterY = coords.boundsInWindow().center.y
            }
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
                translationX = animOffsetX
            }
            .pointerInput(app.componentKey) {
                var triggered = false
                detectHorizontalDragGestures(
                    onDragStart = { triggered = false },
                    onDragEnd = { swipeOffsetX = 0f },
                    onDragCancel = { swipeOffsetX = 0f },
                    onHorizontalDrag = { change, dragAmount ->
                        if (dragAmount > 0f || swipeOffsetX > 0f) {
                            change.consume()
                            swipeOffsetX = (swipeOffsetX + dragAmount * 0.6f).coerceIn(0f, swipeTriggerPx * 1.4f)
                            if (!triggered && swipeOffsetX >= swipeTriggerPx) {
                                triggered = true
                                swipeOffsetX = 0f
                                onPopup(rowCenterY.takeIf { it >= 0f })
                            }
                        }
                    }
                )
            },
        horizontalAlignment = horizontalAlignment
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                    onLongClick = { onPopup(rowCenterY.takeIf { it >= 0f }) }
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

        // Expanded inline notification card directly below favorite app with smooth animation & dismiss button
        AnimatedVisibility(
            visible = inlinePreview != null,
            enter = fadeIn(tween(170)) + expandVertically(
                spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow)
            ),
            exit = fadeOut(tween(130)) + shrinkVertically(tween(150))
        ) {
            inlinePreview?.let { preview ->
                Surface(
                    onClick = { onPreviewClick(preview) },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.62f),
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = if (showIcon && horizontalAlignment == Alignment.Start) (iconSizeDp + 16).dp else 4.dp,
                            end = 4.dp,
                            top = 2.dp,
                            bottom = 6.dp
                        )
                ) {
                    Row(
                        modifier = Modifier.padding(start = 10.dp, top = 7.dp, bottom = 7.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            if (preview.title.isNotBlank()) {
                                Text(
                                    text = preview.title,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (preview.text.isNotBlank()) {
                                Text(
                                    text = preview.text,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        IconButton(
                            onClick = { onDismissNotification(preview) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Dismiss notification",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeFolderRow(
    folder: HomeFolder,
    previewApps: List<AppEntry>,
    unreadCount: Int,
    showIcon: Boolean,
    iconLoader: IconLoader,
    iconPackPackage: String,
    monochromeTint: Boolean,
    iconShape: IconShape,
    iconSizeDp: Int,
    fontSizeSp: Float,
    horizontalAlignment: Alignment.Horizontal,
    onClick: () -> Unit,
    onLongPress: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.965f else 1f,
        animationSpec = tween(durationMillis = 100),
        label = "folder_row_scale"
    )
    val arrangement = when (horizontalAlignment) {
        Alignment.CenterHorizontally -> Arrangement.Center
        Alignment.End -> Arrangement.End
        else -> Arrangement.Start
    }
    val badgeShape = when (iconShape) {
        IconShape.CIRCLE -> CircleShape
        IconShape.SQUARE -> RoundedCornerShape(4.dp)
        IconShape.TEARDROP -> RoundedCornerShape(topStart = 50f, topEnd = 50f, bottomStart = 50f, bottomEnd = 14f)
        else -> RoundedCornerShape(9.dp)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(RoundedCornerShape(10.dp))
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongPress
            )
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = arrangement
    ) {
        if (showIcon) {
            Surface(
                shape = badgeShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.75f),
                modifier = Modifier.size(iconSizeDp.dp)
            ) {
                if (previewApps.isEmpty()) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Folder,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size((iconSizeDp * 0.62f).dp)
                        )
                    }
                } else {
                    val miniSize = (iconSizeDp * 0.36f).dp
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(3.dp),
                        verticalArrangement = Arrangement.SpaceEvenly,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            previewApps.getOrNull(0)?.let {
                                LazyAppIcon(it, iconLoader, iconPackPackage, miniSize, monochromeTint = monochromeTint, iconShape = iconShape)
                            }
                            previewApps.getOrNull(1)?.let {
                                LazyAppIcon(it, iconLoader, iconPackPackage, miniSize, monochromeTint = monochromeTint, iconShape = iconShape)
                            }
                        }
                        if (previewApps.size > 2) {
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                previewApps.getOrNull(2)?.let {
                                    LazyAppIcon(it, iconLoader, iconPackPackage, miniSize, monochromeTint = monochromeTint, iconShape = iconShape)
                                }
                                previewApps.getOrNull(3)?.let {
                                    LazyAppIcon(it, iconLoader, iconPackPackage, miniSize, monochromeTint = monochromeTint, iconShape = iconShape)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.width(14.dp))
        } else {
            Icon(
                imageVector = Icons.Rounded.Folder,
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

@Composable
private fun WidgetArea(
    widgets: List<WidgetEntry>,
    stackWidgets: Boolean,
    widgetHelper: AppWidgetHelper,
    onManageWidgets: () -> Unit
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
                SingleWidgetCard(entry = entry, widgetHelper = widgetHelper)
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
                    SingleWidgetCard(entry = entry, widgetHelper = widgetHelper)
                }
            }
        }
    }
}

@Composable
private fun SingleWidgetCard(
    entry: WidgetEntry,
    widgetHelper: AppWidgetHelper
) {
    AndroidView(
        factory = { ctx ->
            widgetHelper.createView(entry.appWidgetId)?.apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            } ?: android.widget.FrameLayout(ctx)
        },
        update = { view ->
            if (view is android.appwidget.AppWidgetHostView) {
                val widthDp = view.resources.configuration.screenWidthDp - 72
                widgetHelper.updateWidgetSize(view, widthDp.coerceAtLeast(200), entry.heightDp)
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(entry.heightDp.dp)
            .clip(RoundedCornerShape(16.dp))
    )
}

@Composable
private fun NotificationPreviewCard(
    preview: NotificationPreview,
    onClick: () -> Unit,
    onDismiss: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = preview.appName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val headline = preview.title.ifBlank { preview.text }
                if (headline.isNotBlank()) {
                    Text(
                        text = headline,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (preview.title.isNotBlank() && preview.text.isNotBlank()) {
                    Text(
                        text = preview.text,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(30.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Dismiss notification",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun ColorWeatherIcon(
    code: Int,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sunColor = Color(0xFFFFB300)
        val cloudColor = Color(0xFFE3F2FD)
        val cloudDark = Color(0xFF90A4AE)
        val rainColor = Color(0xFF29B6F6)
        val boltColor = Color(0xFFFFD54F)
        val snowColor = Color(0xFF81D4FA)

        when (code) {
            0, 1 -> {
                val c = Offset(w * 0.5f, h * 0.5f)
                drawCircle(color = sunColor, radius = w * 0.27f, center = c)
                val rayAngles = listOf(0, 45, 90, 135, 180, 225, 270, 315)
                rayAngles.forEach { deg ->
                    val rad = Math.toRadians(deg.toDouble())
                    val r1 = w * 0.35f
                    val r2 = w * 0.46f
                    drawLine(
                        color = sunColor,
                        start = Offset(c.x + (r1 * kotlin.math.cos(rad)).toFloat(), c.y + (r1 * kotlin.math.sin(rad)).toFloat()),
                        end = Offset(c.x + (r2 * kotlin.math.cos(rad)).toFloat(), c.y + (r2 * kotlin.math.sin(rad)).toFloat()),
                        strokeWidth = w * 0.09f,
                        cap = StrokeCap.Round
                    )
                }
            }
            2 -> {
                // Partly cloudy: golden sun behind cloud
                drawCircle(color = sunColor, radius = w * 0.22f, center = Offset(w * 0.65f, h * 0.34f))
                drawCircle(color = cloudColor, radius = w * 0.22f, center = Offset(w * 0.36f, h * 0.56f))
                drawCircle(color = cloudColor, radius = w * 0.26f, center = Offset(w * 0.56f, h * 0.50f))
                drawRect(color = cloudColor, topLeft = Offset(w * 0.30f, h * 0.52f), size = androidx.compose.ui.geometry.Size(w * 0.44f, h * 0.24f))
            }
            51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> {
                drawCircle(color = cloudDark, radius = w * 0.21f, center = Offset(w * 0.34f, h * 0.42f))
                drawCircle(color = cloudColor, radius = w * 0.25f, center = Offset(w * 0.55f, h * 0.36f))
                drawRect(color = cloudColor, topLeft = Offset(w * 0.30f, h * 0.40f), size = androidx.compose.ui.geometry.Size(w * 0.45f, h * 0.22f))
                listOf(0.32f, 0.50f, 0.68f).forEach { rx ->
                    drawLine(
                        color = rainColor,
                        start = Offset(w * rx, h * 0.70f),
                        end = Offset(w * (rx - 0.06f), h * 0.90f),
                        strokeWidth = w * 0.10f,
                        cap = StrokeCap.Round
                    )
                }
            }
            71, 73, 75, 77, 85, 86 -> {
                drawCircle(color = cloudColor, radius = w * 0.21f, center = Offset(w * 0.34f, h * 0.42f))
                drawCircle(color = cloudColor, radius = w * 0.25f, center = Offset(w * 0.55f, h * 0.36f))
                drawRect(color = cloudColor, topLeft = Offset(w * 0.30f, h * 0.40f), size = androidx.compose.ui.geometry.Size(w * 0.45f, h * 0.22f))
                listOf(0.32f, 0.50f, 0.68f).forEach { rx ->
                    drawCircle(color = snowColor, radius = w * 0.07f, center = Offset(w * rx, h * 0.78f))
                }
            }
            95, 96, 99 -> {
                drawCircle(color = cloudDark, radius = w * 0.22f, center = Offset(w * 0.34f, h * 0.38f))
                drawCircle(color = cloudDark, radius = w * 0.26f, center = Offset(w * 0.56f, h * 0.34f))
                drawRect(color = cloudDark, topLeft = Offset(w * 0.30f, h * 0.36f), size = androidx.compose.ui.geometry.Size(w * 0.46f, h * 0.22f))
                val bolt = Path().apply {
                    moveTo(w * 0.54f, h * 0.50f)
                    lineTo(w * 0.40f, h * 0.72f)
                    lineTo(w * 0.52f, h * 0.72f)
                    lineTo(w * 0.44f, h * 0.94f)
                    lineTo(w * 0.64f, h * 0.66f)
                    lineTo(w * 0.51f, h * 0.66f)
                    close()
                }
                drawPath(bolt, color = boltColor)
            }
            else -> {
                drawCircle(color = cloudColor.copy(alpha = 0.9f), radius = w * 0.23f, center = Offset(w * 0.36f, h * 0.54f))
                drawCircle(color = cloudColor, radius = w * 0.27f, center = Offset(w * 0.57f, h * 0.46f))
                drawRect(color = cloudColor, topLeft = Offset(w * 0.32f, h * 0.50f), size = androidx.compose.ui.geometry.Size(w * 0.46f, h * 0.24f))
            }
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
    tapBinding: GestureBinding?,
    doubleTapBinding: GestureBinding?,
    swipeUpBinding: GestureBinding?,
    swipeDownBinding: GestureBinding?,
    visibleApps: List<AppEntry>,
    iconLoader: IconLoader,
    iconPackPackage: String,
    monochromeAppIcons: Boolean,
    iconShape: IconShape,
    onGesture: (GestureTrigger) -> Unit,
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

    val hasTap = tapBinding != null && tapBinding.action != GestureActionType.NONE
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
            .pointerInput(hasTap, hasDoubleTap) {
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
                            onGesture(GestureTrigger.BUTTON_TAP)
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
                iconChoice == HomeButtonIcon.MATCH_ACTION &&
                tapBinding?.action == GestureActionType.LAUNCH_APP
            ) {
                visibleApps.firstOrNull { it.componentKey == tapBinding.appKey }
            } else null

            when {
                matchedLaunchApp != null -> {
                    LazyAppIcon(
                        app = matchedLaunchApp,
                        iconLoader = iconLoader,
                        packPackage = iconPackPackage,
                        size = 28.dp,
                        monochromeTint = monochromeAppIcons,
                        iconShape = iconShape
                    )
                }
                iconChoice == HomeButtonIcon.VEGA_STAR -> {
                    VegaStarGlyph(
                        tint = contentColor,
                        modifier = Modifier.size(26.dp)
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
private fun VegaStarGlyph(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width * 0.56f
        val cy = size.height * 0.48f
        val outer = size.minDimension * 0.42f
        val inner = outer * 0.30f

        val star = Path().apply {
            moveTo(cx, cy - outer)
            lineTo(cx + inner, cy - inner)
            lineTo(cx + outer, cy)
            lineTo(cx + inner, cy + inner)
            lineTo(cx, cy + outer)
            lineTo(cx - inner, cy + inner)
            lineTo(cx - outer, cy)
            lineTo(cx - inner, cy - inner)
            close()
        }
        drawPath(star, color = tint)

        val trail1 = Path().apply {
            moveTo(size.width * 0.08f, size.height * 0.72f)
            lineTo(size.width * 0.32f, size.height * 0.62f)
            lineTo(size.width * 0.24f, size.height * 0.78f)
            close()
        }
        drawPath(trail1, color = tint.copy(alpha = 0.78f))
    }
}

