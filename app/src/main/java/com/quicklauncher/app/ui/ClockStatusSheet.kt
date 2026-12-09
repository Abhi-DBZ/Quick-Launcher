package com.quicklauncher.app.ui

import android.app.AlarmManager
import android.app.WallpaperManager
import android.content.Context
import android.os.BatteryManager
import android.os.Build
import android.text.format.DateFormat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.Battery5Bar
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.DonutLarge
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Umbrella
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.DonutLarge
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Umbrella
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.activity.compose.BackHandler
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quicklauncher.app.QuickLauncherApp
import com.quicklauncher.app.core.WeatherParser
import com.quicklauncher.app.data.BatteryDisplayMode
import com.quicklauncher.app.data.ClockStyle
import com.quicklauncher.app.data.HomeTextAlign
import com.quicklauncher.app.data.SettingsStore
import com.quicklauncher.app.data.StatusIconTheme
import com.quicklauncher.app.data.StatusItemType
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Sheet opened by long-pressing the Home clock, date, weather, battery or steps.
 * A live preview of the clock and status line at Home size sits at the top; below it the
 * clock style and icon theme (step with ‹ › or pick from the list), time format, which
 * items show, and their sizes. Nothing scrolls sideways.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClockStatusSheet(
    settings: SettingsStore,
    onDismiss: () -> Unit,
    onOpenAllSettings: () -> Unit,
    onRequestCalendarPermission: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    // Back and "All settings" slide the sheet down first, the way it came in
    fun closeThen(after: (() -> Unit)? = null) {
        scope.launch { sheetState.hide() }.invokeOnCompletion {
            onDismiss()
            after?.invoke()
        }
    }

    val clockStyle by settings.clockStyle.collectAsState()
    val clockFormat by settings.clockFormatMode.collectAsState()
    val showWeather by settings.showWeather.collectAsState()
    val showBattery by settings.showBatteryInfo.collectAsState()
    val showSteps by settings.showStepsInfo.collectAsState()
    val showAlarm by settings.showNextAlarm.collectAsState()
    val statusTheme by settings.statusIconTheme.collectAsState()
    val clockScale by settings.clockScale.collectAsState()
    val weatherScale by settings.weatherScale.collectAsState()
    val weatherColorIconSetting by settings.weatherColorIcon.collectAsState()
    val showNextEvent by settings.showCalendarEvent.collectAsState()
    val rainAlert by settings.rainAlert.collectAsState()
    val holidayHeadsUp by settings.holidayHeadsUp.collectAsState()
    val stepGoalRing by settings.stepGoalRing.collectAsState()
    val calendarRepo = (context.applicationContext as QuickLauncherApp).calendarRepository
    // Calendar lines need the calendar permission: ask for it when one is turned on
    fun calendarToggled(enabled: Boolean) {
        if (enabled && !calendarRepo.hasPermission()) onRequestCalendarPermission()
        else scope.launch { calendarRepo.refresh(settings.showCalendarEvent.value) }
    }
    // Full lists with previews, the same pickers as in Settings
    var showClockGallery by remember { mutableStateOf(false) }
    var showThemeGallery by remember { mutableStateOf(false) }
    val glass = rememberSheetGlass()
    RequestHomeBlur(glass)
    if (showClockGallery) NoGlass {
        ClockStylePickerDialog(
            current = clockStyle,
            clockFormatMode = clockFormat,
            onSelect = {
                settings.setClockStyle(it)
                showClockGallery = false
            },
            onDismiss = { showClockGallery = false }
        )
    }
    if (showThemeGallery) NoGlass {
        StatusIconPresetPickerDialog(
            title = "Status icon themes",
            items = StatusIconTheme.entries,
            selected = statusTheme,
            labelOf = { it.label },
            onSelect = {
                settings.setStatusIconTheme(it)
                showThemeGallery = false
            },
            onDismiss = { showThemeGallery = false },
            preview = { theme -> StatusThemePreview(theme, weatherColorIconSetting) }
        )
    }

    val sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    val solidHandle: @Composable () -> Unit = { BottomSheetDefaults.DragHandle() }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (glass) Color.Transparent else MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = if (glass) Glass.Ink else MaterialTheme.colorScheme.onSurface,
        tonalElevation = 0.dp,
        scrimColor = if (glass) Color.Black.copy(alpha = 0.30f) else BottomSheetDefaults.ScrimColor,
        shape = sheetShape,
        dragHandle = if (glass) null else solidHandle,
        properties = ModalBottomSheetProperties(shouldDismissOnBackPress = false)
    ) {
      BackHandler { closeThen() }
      MaybeGlass(glass) {
      Column(modifier = Modifier.fillMaxWidth().then(if (glass) Modifier.glassPanel(sheetShape) else Modifier)) {
        if (glass) GlassDragHandle()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(bottom = 12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Clock & status",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = { closeThen(onOpenAllSettings) }) {
                    Text("All settings")
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(Modifier.height(6.dp))

            AccentTheme { ClockStatusPreview(settings = settings) }
            Text(
                text = "Live preview at your Home screen size",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 6.dp)
            )

            StepperChoiceRow(
                title = "Clock style",
                options = ClockStyle.entries,
                selected = clockStyle,
                labelOf = { it.label },
                onSelect = settings::setClockStyle,
                onBrowse = { showClockGallery = true }
            )
            StepperChoiceRow(
                title = "Icon theme",
                options = StatusIconTheme.entries,
                selected = statusTheme,
                labelOf = { it.label },
                onSelect = settings::setStatusIconTheme,
                onBrowse = { showThemeGallery = true }
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Time format", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                SegmentedPills(
                    options = listOf(
                        SettingsStore.CLOCK_FORMAT_SYSTEM to "System",
                        SettingsStore.CLOCK_FORMAT_12H to "12h",
                        SettingsStore.CLOCK_FORMAT_24H to "24h"
                    ),
                    selected = clockFormat,
                    onSelect = settings::setClockFormatMode
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Sheet background", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                SegmentedPills(
                    options = listOf(false to "Solid", true to "Glass"),
                    selected = glass,
                    onSelect = settings::setSheetGlass
                )
            }

            SheetLabel("Show on Home")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ShowToggle("Weather", Icons.Outlined.WbSunny, showWeather, Modifier.weight(1f)) { enabled ->
                    settings.setShowWeather(enabled)
                    val repo = (context.applicationContext as QuickLauncherApp).weatherRepository
                    repo.schedulePeriodicUpdates()
                    if (enabled) scope.launch { repo.refreshNow() }
                }
                ShowToggle("Battery", Icons.Outlined.Battery5Bar, showBattery, Modifier.weight(1f)) { settings.setShowBatteryInfo(it) }
                ShowToggle("Steps", Icons.AutoMirrored.Outlined.DirectionsWalk, showSteps, Modifier.weight(1f)) { settings.setShowStepsInfo(it) }
                ShowToggle("Alarm", Icons.Outlined.Alarm, showAlarm, Modifier.weight(1f)) { settings.setShowNextAlarm(it) }
            }

            SheetLabel("Under the clock")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ShowToggle("Next event", Icons.Outlined.Event, showNextEvent, Modifier.weight(1f)) { enabled ->
                    settings.setShowCalendarEvent(enabled)
                    calendarToggled(enabled)
                }
                ShowToggle("Rain alert", Icons.Outlined.Umbrella, rainAlert, Modifier.weight(1f)) { enabled ->
                    settings.setRainAlert(enabled)
                    if (enabled) scope.launch { (context.applicationContext as QuickLauncherApp).weatherRepository.refreshNow() }
                }
                ShowToggle("Holidays", Icons.Outlined.Celebration, holidayHeadsUp, Modifier.weight(1f)) { enabled ->
                    settings.setHolidayHeadsUp(enabled)
                    calendarToggled(enabled)
                }
            }

            SheetLabel("Icon extras")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ShowToggle("Step goal ring", Icons.Outlined.DonutLarge, stepGoalRing, Modifier.weight(1f)) { settings.setStepGoalRing(it) }
                ShowToggle("Colour weather", Icons.Outlined.Palette, weatherColorIconSetting, Modifier.weight(1f)) { settings.setWeatherColorIcon(it) }
            }

            SheetLabel("Size")
            SizeSliderRow("Clock", clockScale, 0.70f..1.80f, settings::setClockScale)
            SizeSliderRow("Status icons", weatherScale, SettingsStore.MIN_STATUS_SCALE..SettingsStore.MAX_STATUS_SCALE) { v ->
                settings.setWeatherScale(v)
                settings.setBatteryScale(v)
                settings.setStepsScale(v)
            }
        }
      }
      }
    }
}

/**
 * The Home clock and status line, drawn with the user's real settings and sizes on a card
 * tinted like the wallpaper (Vega cannot read the wallpaper image without a permission, so
 * it uses the wallpaper's colours) under the same scrim as Home.
 */
@Composable
private fun ClockStatusPreview(settings: SettingsStore) {
    val context = LocalContext.current
    val clockStyle by settings.clockStyle.collectAsState()
    val clockFormat by settings.clockFormatMode.collectAsState()
    val clockScale by settings.clockScale.collectAsState()
    val textAlign by settings.textAlign.collectAsState()
    val showWeather by settings.showWeather.collectAsState()
    val showBattery by settings.showBatteryInfo.collectAsState()
    val showSteps by settings.showStepsInfo.collectAsState()
    val showAlarm by settings.showNextAlarm.collectAsState()
    val statusTheme by settings.statusIconTheme.collectAsState()
    val statusOrder by settings.statusOrder.collectAsState()
    val weatherPreset by settings.weatherIconPreset.collectAsState()
    val batteryPreset by settings.batteryIconPreset.collectAsState()
    val stepsPreset by settings.stepsIconPreset.collectAsState()
    val batteryDisplayMode by settings.batteryDisplayMode.collectAsState()
    val weatherColorIcon by settings.weatherColorIcon.collectAsState()
    val fahrenheit by settings.weatherUseFahrenheit.collectAsState()
    val weatherScale by settings.weatherScale.collectAsState()
    val showWallpaper by settings.showWallpaper.collectAsState()
    val scrimAlpha by settings.wallpaperScrimAlpha.collectAsState()
    val weather by (context.applicationContext as QuickLauncherApp).weatherRepository.weather.collectAsState()

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000L - System.currentTimeMillis() % 60_000L + 50L)
            nowMs = System.currentTimeMillis()
        }
    }
    val batteryPercent = remember(nowMs) { currentBatteryPercent(context) }
    val steps = remember(nowMs) { settings.lastKnownStepsToday(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(nowMs))) }
    val alarmText = remember(nowMs) { nextAlarmText(context) }

    val bg = MaterialTheme.colorScheme.background
    val isDark = bg.luminance() < 0.5f
    val wallBrush = remember(showWallpaper, bg) { wallpaperBrush(context, showWallpaper, bg) }
    val scrim = if (isDark) Color.Black.copy(alpha = scrimAlpha) else Color.White.copy(alpha = scrimAlpha)
    val shape = RoundedCornerShape(22.dp)

    val hAlign = when (textAlign) {
        HomeTextAlign.LEFT -> Alignment.Start
        HomeTextAlign.CENTER -> Alignment.CenterHorizontally
        HomeTextAlign.RIGHT -> Alignment.End
    }
    val tAlign = when (textAlign) {
        HomeTextAlign.LEFT -> TextAlign.Start
        HomeTextAlign.CENTER -> TextAlign.Center
        HomeTextAlign.RIGHT -> TextAlign.End
    }

    Box(
        modifier = Modifier
            .padding(horizontal = 14.dp)
            .fillMaxWidth()
            .clip(shape)
            .background(wallBrush)
            .background(scrim)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f), shape)
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = hAlign) {
            ClockHeader(
                nowMs = nowMs,
                style = clockStyle,
                clockFormatMode = clockFormat,
                scale = clockScale,
                textAlign = tAlign,
                onClockClick = {},
                onDateClick = {},
                interactive = false
            )
            val muted = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.80f)
            val ws = weatherScale.coerceIn(0.5f, 2.2f)
            val visible = statusOrder.filter {
                when (it) {
                    StatusItemType.WEATHER -> showWeather
                    StatusItemType.BATTERY -> showBattery
                    StatusItemType.STEPS -> showSteps
                }
            }
            if (visible.isNotEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    visible.forEachIndexed { i, type ->
                        if (i > 0) {
                            Text("·", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.36f), fontSize = (13.5f * weatherScale).sp, modifier = Modifier.padding(horizontal = 1.dp))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            when (type) {
                                StatusItemType.WEATHER -> {
                                    WeatherPresetIcon(
                                        code = weather?.weatherCode ?: 1,
                                        preset = weatherPreset,
                                        colorMode = weatherColorIcon && !statusTheme.isMonochrome,
                                        tint = muted,
                                        modifier = Modifier.size(((if (isModernStatusPreset(weatherPreset.code)) 21f else 16f) * ws).dp)
                                    )
                                    Spacer(Modifier.width((3f * ws).dp))
                                    StatusText(weather?.let { WeatherParser.formatCompactTemperature(it.temperatureC, fahrenheit) } ?: "24°", weatherScale, muted)
                                }
                                StatusItemType.BATTERY -> {
                                    if (batteryDisplayMode == BatteryDisplayMode.ICON_AND_PERCENT) {
                                        BatteryPresetIcon(
                                            percent = batteryPercent,
                                            isCharging = false,
                                            preset = batteryPreset,
                                            tint = muted,
                                            monochrome = statusTheme.isMonochrome || !weatherColorIcon,
                                            modifier = if (isModernStatusPreset(batteryPreset.code)) {
                                                Modifier.size((21f * ws).dp)
                                            } else {
                                                Modifier.size(width = (18f * ws).dp, height = (12f * ws).dp)
                                            }
                                        )
                                        Spacer(Modifier.width((3f * ws).dp))
                                    }
                                    StatusText("$batteryPercent%", weatherScale, muted)
                                }
                                StatusItemType.STEPS -> {
                                    StepsPresetIcon(
                                        preset = stepsPreset,
                                        tint = if (statusTheme.isMonochrome || !weatherColorIcon) muted else MaterialTheme.colorScheme.primary.copy(alpha = 0.9f),
                                        modifier = Modifier.size(((if (isModernStatusPreset(stepsPreset.code)) 21f else 14f) * ws).dp)
                                    )
                                    Spacer(Modifier.width((3f * ws).dp))
                                    StatusText(NumberFormat.getIntegerInstance().format(steps), weatherScale, muted)
                                }
                            }
                        }
                    }
                }
            }
            if (showAlarm && alarmText != null) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 6.dp)) {
                    Icon(Icons.Rounded.Alarm, contentDescription = null, tint = muted, modifier = Modifier.size((13f * ws).dp))
                    Spacer(Modifier.width(4.dp))
                    Text(alarmText, style = MaterialTheme.typography.bodySmall.copy(fontSize = (12.5f * weatherScale).sp), color = muted)
                }
            }
        }
    }
}

@Composable
private fun StatusText(text: String, scale: Float, color: Color) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium.copy(fontSize = (13.5f * scale).sp, fontWeight = FontWeight.Medium),
        color = color
    )
}

private fun wallpaperBrush(context: Context, showWallpaper: Boolean, background: Color): Brush {
    if (!showWallpaper) return Brush.linearGradient(listOf(background, background))
    val colors = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            WallpaperManager.getInstance(context).getWallpaperColors(WallpaperManager.FLAG_SYSTEM)
        } else null
    }.getOrNull()
    val c1 = colors?.primaryColor?.toArgb()?.let { Color(it) } ?: Color(0xFF2A2F45)
    val c2 = colors?.secondaryColor?.toArgb()?.let { Color(it) } ?: Color(0xFF141621)
    val c3 = colors?.tertiaryColor?.toArgb()?.let { Color(it) } ?: c1
    return Brush.linearGradient(listOf(c1, c2, c3))
}

private fun currentBatteryPercent(context: Context): Int = runCatching {
    context.getSystemService(BatteryManager::class.java)
        ?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        ?.takeIf { it in 0..100 }
}.getOrNull() ?: 78

private fun nextAlarmText(context: Context): String? = runCatching {
    val next = context.getSystemService(AlarmManager::class.java)?.nextAlarmClock ?: return null
    val pattern = if (DateFormat.is24HourFormat(context)) "EEE HH:mm" else "EEE h:mm a"
    SimpleDateFormat(pattern, Locale.getDefault()).format(Date(next.triggerTime))
}.getOrNull()

/** Title on the left; ‹ current › on the right, tap the name for the full list. */
@Composable
private fun <T> StepperChoiceRow(
    title: String,
    options: List<T>,
    selected: T,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit,
    onBrowse: (() -> Unit)? = null
) {
    var open by remember { mutableStateOf(false) }
    val n = options.size
    val idx = options.indexOf(selected).coerceAtLeast(0)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHighest) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onSelect(options[(idx - 1 + n) % n]) }, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous $title")
                }
                Box {
                    Text(
                        text = labelOf(selected),
                        style = MaterialTheme.typography.labelLarge,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .widthIn(min = 92.dp, max = 118.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { open = true }
                            .padding(vertical = 8.dp)
                    )
                    OptionDropdownMenu(open, { open = false }, options, selected, labelOf) {
                        onSelect(it)
                        open = false
                    }
                }
                IconButton(onClick = { onSelect(options[(idx + 1) % n]) }, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Rounded.ChevronRight, contentDescription = "Next $title")
                }
            }
        }
        if (onBrowse != null) {
            Spacer(Modifier.width(6.dp))
            Surface(
                onClick = onBrowse,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Rounded.GridView,
                        contentDescription = "See all ${title.lowercase()}s",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun <T> SegmentedPills(options: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit) {
    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHighest) {
        Row(modifier = Modifier.padding(3.dp)) {
            options.forEach { (value, label) ->
                val isSel = value == selected
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isSel) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (isSel) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                        .clickable { onSelect(value) }
                        .padding(horizontal = 13.dp, vertical = 7.dp)
                )
            }
        }
    }
}

@Composable
private fun ShowToggle(label: String, icon: ImageVector, on: Boolean, modifier: Modifier, onChange: (Boolean) -> Unit) {
    Surface(
        onClick = { onChange(!on) },
        shape = RoundedCornerShape(16.dp),
        color = if (on) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        border = if (on) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (on) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (on) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SizeSliderRow(label: String, value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.width(100.dp))
        Slider(value = value.coerceIn(range), onValueChange = onChange, valueRange = range, modifier = Modifier.weight(1f))
        Text(
            text = "${(value * 100).roundToInt()}%",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
            modifier = Modifier.width(46.dp)
        )
    }
}

@Composable
private fun SheetLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 6.dp)
    )
}
