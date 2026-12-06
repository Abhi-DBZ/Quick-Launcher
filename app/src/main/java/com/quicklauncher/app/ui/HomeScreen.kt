package com.quicklauncher.app.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.text.format.DateFormat
import android.view.ViewGroup
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.quicklauncher.app.core.CalendarRepository
import com.quicklauncher.app.core.IconLoader
import com.quicklauncher.app.core.MediaControllerHelper
import com.quicklauncher.app.core.SystemActions
import com.quicklauncher.app.core.WeatherParser
import com.quicklauncher.app.core.WeatherRepository
import com.quicklauncher.app.data.AppEntry
import com.quicklauncher.app.data.CalendarEventSummary
import com.quicklauncher.app.data.ClockStyle
import com.quicklauncher.app.data.GestureTrigger
import com.quicklauncher.app.data.HomeTextAlign
import com.quicklauncher.app.data.MediaPlaybackState
import com.quicklauncher.app.data.NotificationPreview
import com.quicklauncher.app.data.SettingsStore
import com.quicklauncher.app.data.WidgetEntry
import com.quicklauncher.app.data.WidgetPosition
import com.quicklauncher.app.service.NotificationStore
import com.quicklauncher.app.widget.AppWidgetHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    settings: SettingsStore,
    favoriteApps: List<AppEntry>,
    iconLoader: IconLoader,
    weatherRepository: WeatherRepository,
    calendarRepository: CalendarRepository,
    mediaHelper: MediaControllerHelper,
    widgetHelper: AppWidgetHelper,
    isDefaultHome: Boolean,
    onRequestDefaultHome: () -> Unit,
    onLaunchApp: (AppEntry) -> Unit,
    onAppLongPress: (AppEntry) -> Unit,
    onGesture: (GestureTrigger) -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenWeatherSettings: () -> Unit,
    onRefreshWeather: () -> Unit
) {
    val context = LocalContext.current
    val viewConfig = LocalViewConfiguration.current

    val clockStyle by settings.clockStyle.collectAsState()
    val clockFormatMode by settings.clockFormatMode.collectAsState()
    val textSize by settings.textSize.collectAsState()
    val textAlign by settings.textAlign.collectAsState()
    val showIcons by settings.showIcons.collectAsState()
    val iconPackPackage by settings.iconPackPackage.collectAsState()
    val showWeather by settings.showWeather.collectAsState()
    val weatherFahrenheit by settings.weatherUseFahrenheit.collectAsState()
    val showCalendar by settings.showCalendarEvent.collectAsState()
    val showMusic by settings.showMusicControls.collectAsState()
    val showBadges by settings.showNotificationBadges.collectAsState()
    val showNotifPreview by settings.showNotificationPreview.collectAsState()
    val selectedPreviewApps by settings.notificationPreviewApps.collectAsState()
    val widgets by settings.widgets.collectAsState()
    val widgetPos by settings.widgetPosition.collectAsState()

    val weatherData by weatherRepository.weather.collectAsState()
    val nextEvent by calendarRepository.nextEvent.collectAsState()
    val playback by mediaHelper.playback.collectAsState()
    val unreadCounts by NotificationStore.unreadPackages.collectAsState()
    val notifPreviews by NotificationStore.previews.collectAsState()

    val nowMs = rememberMinuteTicker()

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

    val latestPreview = remember(notifPreviews, selectedPreviewApps, favoriteApps, showNotifPreview) {
        if (!showNotifPreview) null
        else if (selectedPreviewApps.isNotEmpty()) {
            notifPreviews.firstOrNull { selectedPreviewApps.contains(it.packageName) }
        } else {
            val favPkgs = favoriteApps.map { it.packageName }.toSet()
            notifPreviews.firstOrNull { favPkgs.contains(it.packageName) } ?: notifPreviews.firstOrNull()
        }
    }

    val swipeThresholdPx = with(androidx.compose.ui.platform.LocalDensity.current) { 56.dp.toPx() }
    val scrollState = rememberScrollState()

    val contentModifier = if (widgets.isNotEmpty()) {
        Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    } else {
        Modifier.fillMaxSize()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(swipeThresholdPx, widgets.isEmpty()) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    var totalDx = 0f
                    var totalDy = 0f
                    var lastPos = down.position
                    var triggered = false

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break
                        val delta = change.position - lastPos
                        lastPos = change.position
                        totalDx += delta.x
                        totalDy += delta.y

                        if (!triggered && (abs(totalDx) > swipeThresholdPx || abs(totalDy) > swipeThresholdPx)) {
                            val absX = abs(totalDx)
                            val absY = abs(totalDy)
                            if (absX > absY * 1.25f) {
                                triggered = true
                                change.consume()
                                onGesture(if (totalDx < 0f) GestureTrigger.SWIPE_LEFT else GestureTrigger.SWIPE_RIGHT)
                            } else if (absY > absX * 1.25f) {
                                val atTop = widgets.isEmpty() || scrollState.value == 0
                                val atBottom = widgets.isEmpty() || scrollState.value >= scrollState.maxValue
                                if (totalDy < 0f && atBottom) {
                                    triggered = true
                                    change.consume()
                                    onGesture(GestureTrigger.SWIPE_UP)
                                } else if (totalDy > 0f && atTop) {
                                    triggered = true
                                    change.consume()
                                    onGesture(GestureTrigger.SWIPE_DOWN)
                                }
                            }
                        }
                    }
                }
            }
            .pointerInput(viewConfig) {
                detectTapGestures(
                    onDoubleTap = { onGesture(GestureTrigger.DOUBLE_TAP) },
                    onLongPress = { onGesture(GestureTrigger.LONG_PRESS) }
                )
            }
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        Column(
            modifier = contentModifier,
            horizontalAlignment = horizontalAlignment
        ) {
            // Top bar: Clock/Date + subtle Settings icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (textAlign == HomeTextAlign.RIGHT) {
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Settings",
                            tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                } else if (textAlign == HomeTextAlign.CENTER) {
                    Spacer(Modifier.width(36.dp))
                }
                Column(
                    modifier = Modifier.weight(1f),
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

                    if (showWeather) {
                        Spacer(Modifier.height(6.dp))
                        val weatherLine = weatherData?.let {
                            WeatherParser.formatWeatherLine(it, weatherFahrenheit)
                        }
                        Text(
                            text = weatherLine ?: "Tap to set weather city",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = (14.5f * textSize.multiplier).sp
                            ),
                            color = MaterialTheme.colorScheme.onBackground.copy(
                                alpha = if (weatherLine != null) 0.78f else 0.48f
                            ),
                            textAlign = composeTextAlign,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    if (weatherLine != null) onRefreshWeather() else onOpenWeatherSettings()
                                }
                                .padding(vertical = 2.dp, horizontal = 2.dp)
                        )
                    }

                    if (showCalendar && nextEvent != null) {
                        Spacer(Modifier.height(4.dp))
                        CalendarLine(
                            event = nextEvent!!,
                            clockFormatMode = clockFormatMode,
                            textAlign = composeTextAlign,
                            scale = textSize.multiplier,
                            onClick = { SystemActions.openCalendarApp(context) }
                        )
                    }
                }
                if (textAlign != HomeTextAlign.RIGHT) {
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Settings",
                            tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            if (showMusic && playback != null) {
                Spacer(Modifier.height(14.dp))
                MusicControlsLine(
                    playback = playback!!,
                    onPrevious = { mediaHelper.previous() },
                    onPlayPause = { mediaHelper.playPause() },
                    onNext = { mediaHelper.next() }
                )
            }

            if (widgets.isNotEmpty() && widgetPos == WidgetPosition.ABOVE_FAVORITES) {
                Spacer(Modifier.height(16.dp))
                WidgetArea(widgets = widgets, widgetHelper = widgetHelper)
            }

            if (widgets.isEmpty()) {
                Spacer(Modifier.weight(1f))
            } else {
                Spacer(Modifier.height(24.dp))
            }

            // Favorite apps list
            if (favoriteApps.isEmpty()) {
                Text(
                    text = "Swipe up to pick your favorite apps",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
                    textAlign = composeTextAlign,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenDrawer() }
                        .padding(vertical = 12.dp)
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = horizontalAlignment,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    favoriteApps.forEach { app ->
                        val unreadCount = if (showBadges) (unreadCounts[app.packageName] ?: 0) else 0
                        FavoriteAppRow(
                            app = app,
                            unreadCount = unreadCount,
                            showIcon = showIcons,
                            iconLoader = iconLoader,
                            iconPackPackage = iconPackPackage,
                            fontSizeSp = 24f * textSize.multiplier,
                            horizontalAlignment = horizontalAlignment,
                            textAlign = composeTextAlign,
                            onClick = { onLaunchApp(app) },
                            onLongPress = { onAppLongPress(app) }
                        )
                    }
                }
            }

            if (widgets.isNotEmpty() && widgetPos == WidgetPosition.BELOW_FAVORITES) {
                Spacer(Modifier.height(16.dp))
                WidgetArea(widgets = widgets, widgetHelper = widgetHelper)
            }

            if (latestPreview != null) {
                Spacer(Modifier.height(16.dp))
                NotificationPreviewCard(
                    preview = latestPreview,
                    onClick = {
                        if (!NotificationStore.openPreview(latestPreview)) {
                            favoriteApps.firstOrNull { it.packageName == latestPreview.packageName }
                                ?.let(onLaunchApp)
                        }
                    }
                )
            }

            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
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
                } else {
                    Spacer(Modifier.width(1.dp))
                }

                Text(
                    text = "All apps ↑",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { onOpenDrawer() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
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
                    fontSize = (48f * scale).sp,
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
private fun FavoriteAppRow(
    app: AppEntry,
    unreadCount: Int,
    showIcon: Boolean,
    iconLoader: IconLoader,
    iconPackPackage: String,
    fontSizeSp: Float,
    horizontalAlignment: Alignment.Horizontal,
    textAlign: TextAlign,
    onClick: () -> Unit,
    onLongPress: () -> Unit
) {
    val arrangement = when (horizontalAlignment) {
        Alignment.CenterHorizontally -> Arrangement.Center
        Alignment.End -> Arrangement.End
        else -> Arrangement.Start
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongPress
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
                size = 26.dp
            )
            Spacer(Modifier.width(12.dp))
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
    }
}

@Composable
private fun WidgetArea(
    widgets: List<WidgetEntry>,
    widgetHelper: AppWidgetHelper
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        widgets.forEach { entry ->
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
                        val widthDp = view.resources.configuration.screenWidthDp - 48
                        widgetHelper.updateWidgetSize(view, widthDp.coerceAtLeast(200), entry.heightDp)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(entry.heightDp.dp)
                    .clip(RoundedCornerShape(16.dp))
            )
        }
    }
}

@Composable
private fun NotificationPreviewCard(
    preview: NotificationPreview,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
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
    }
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
