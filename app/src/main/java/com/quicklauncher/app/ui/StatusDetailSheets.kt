package com.quicklauncher.app.ui

import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.provider.AlarmClock
import android.provider.CalendarContract
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FilterDrama
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.activity.compose.BackHandler
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.quicklauncher.app.core.BatteryHistory
import com.quicklauncher.app.core.CalendarRepository
import com.quicklauncher.app.core.SystemActions
import com.quicklauncher.app.core.WeatherParser
import com.quicklauncher.app.data.WeatherForecast
import com.quicklauncher.app.launcherApp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters
import java.time.temporal.WeekFields
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/** The Home status items that open a detail sheet when tapped. */
enum class StatusDetail { STEPS, BATTERY, WEATHER, CALENDAR, ALARM }

private val GOOD_GREEN = Color(0xFF5FD38D)
private val WARN_AMBER = Color(0xFFF6B04B)
private val RAIN_BLUE = Color(0xFF5AA9FF)

/**
 * Bottom sheet with the details behind one Home status item. As tall as its content; the
 * content scrolls if a small screen can't fit it.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatusDetailSheet(
    detail: StatusDetail,
    liveSteps: Int?,
    use24h: Boolean,
    useFahrenheit: Boolean,
    onOpenWeatherSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val close: () -> Unit = {
        scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() }
    }
    val glass = rememberSheetGlass()
    RequestHomeBlur(glass)
    // The weather sheet is tinted at the top by the current weather (Solid style only: Glass
    // keeps one colour)
    val weatherNow by context.launcherApp.weatherRepository.weather.collectAsState()
    val topTint = if (detail == StatusDetail.WEATHER && !glass) weatherTint(weatherNow?.weatherCode ?: 1, isDayNow()) else null
    val sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

    // Every detail sheet has the same height (about three quarters of the screen); longer
    // content scrolls inside it
    val sheetHeight = (LocalConfiguration.current.screenHeightDp * 0.74f).dp
    // Solid style: the weather tint starts under the handle, so the top of the sheet is one colour
    val solidHandle: @Composable () -> Unit = {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .then(if (topTint != null) Modifier.background(topTint) else Modifier)
        ) { BottomSheetDefaults.DragHandle() }
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (glass) Color.Transparent else MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = if (glass) Glass.Ink else MaterialTheme.colorScheme.onSurface,
        tonalElevation = 0.dp,
        scrimColor = if (glass) Color.Black.copy(alpha = 0.30f) else BottomSheetDefaults.ScrimColor,
        shape = sheetShape,
        dragHandle = if (glass) null else solidHandle,
        // Back slides the sheet down, the way it came in (the built-in back handling made it
        // vanish oddly on some phones)
        properties = ModalBottomSheetProperties(shouldDismissOnBackPress = false)
    ) {
      BackHandler { close() }
      MaybeGlass(glass) {
      Column(modifier = Modifier.fillMaxWidth().then(if (glass) Modifier.glassPanel(sheetShape) else Modifier)) {
        if (glass) GlassDragHandle()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(sheetHeight)
                .then(
                    if (topTint != null) {
                        Modifier.background(Brush.verticalGradient(0f to topTint, 0.45f to Color.Transparent))
                    } else Modifier
                )
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (detail) {
                StatusDetail.STEPS -> StepsDetail(liveSteps, use24h)
                StatusDetail.BATTERY -> BatteryDetail(use24h)
                StatusDetail.WEATHER -> WeatherDetail(use24h, useFahrenheit) {
                    close()
                    onOpenWeatherSettings()
                }
                StatusDetail.CALENDAR -> CalendarDetail(use24h)
                StatusDetail.ALARM -> AlarmDetail(use24h)
            }
        }
      }
      }
    }
}

// ---------------------------------------------------------------- shared pieces

@Composable
private fun SheetHeader(
    icon: ImageVector?,
    title: String,
    subtitle: String?,
    trailing: (@Composable () -> Unit)? = null
) {
    val cs = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        if (icon != null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .background(cs.primary.copy(alpha = 0.16f), CircleShape)
            ) {
                Icon(icon, contentDescription = null, tint = cs.primary, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                color = cs.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
            }
        }
        trailing?.invoke()
    }
}

@Composable
private fun DetailCard(
    modifier: Modifier = Modifier,
    padding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Column(modifier = Modifier.padding(padding), content = content)
    }
}

@Composable
private fun CardLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(Locale.getDefault()),
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.5.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
    )
}

private data class Tile(val label: String, val value: String, val color: Color? = null)

@Composable
private fun TileGrid(tiles: List<Tile>) {
    val cs = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        tiles.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { t ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = cs.surfaceContainerHighest,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)) {
                            Text(t.label, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant, maxLines = 1)
                            Text(
                                t.value,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = t.color ?: cs.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun SheetButtons(left: String, onLeft: () -> Unit, right: String, onRight: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        FilledTonalButton(onClick = onLeft, modifier = Modifier.weight(1f).height(46.dp)) {
            Text(left, maxLines = 1)
        }
        Button(onClick = onRight, modifier = Modifier.weight(1f).height(46.dp)) {
            Text(right, maxLines = 1)
        }
    }
}

/** A row of equal chips that all fit the width (no sideways scrolling). */
@Composable
private fun ChipRow(labels: List<String>, onClick: (Int) -> Unit) {
    val cs = MaterialTheme.colorScheme
    Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.fillMaxWidth()) {
        labels.forEachIndexed { i, label ->
            Surface(
                onClick = { onClick(i) },
                shape = RoundedCornerShape(12.dp),
                color = cs.surfaceContainerLow,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = cs.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier.padding(vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun Segmented(labels: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(cs.surfaceContainerLow, CircleShape)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        labels.forEachIndexed { i, label ->
            val on = i == selected
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(if (on) cs.primary else Color.Transparent)
                    .clickable { onSelect(i) }
                    .padding(vertical = 7.dp)
            ) {
                Text(
                    label,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = if (on) cs.onPrimary else cs.onSurfaceVariant
                )
            }
        }
    }
}

private fun startSafely(context: Context, intent: Intent, fallback: Intent? = null): Boolean {
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    if (runCatching { context.startActivity(intent) }.isSuccess) return true
    if (fallback != null) {
        fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching { context.startActivity(fallback) }.isSuccess
    }
    return false
}

private fun fmtClock(ms: Long, use24h: Boolean): String =
    SimpleDateFormat(if (use24h) "HH:mm" else "h:mm a", Locale.getDefault()).format(Date(ms))

private fun fmtDuration(ms: Long): String {
    val totalMin = (ms / 60_000L).coerceAtLeast(0L)
    val h = totalMin / 60
    val m = totalMin % 60
    return when {
        h == 0L -> "$m min"
        m == 0L -> "$h h"
        else -> "$h h $m min"
    }
}

private fun fmtInt(n: Int): String = NumberFormat.getIntegerInstance().format(n)

private fun compactSteps(n: Int): String = when {
    n >= 100_000 -> "${(n / 1000f).roundToInt()}k"
    n >= 10_000 -> String.format(Locale.getDefault(), "%.1fk", n / 1000f)
    else -> fmtInt(n)
}

private fun isDayNow(): Boolean = LocalDateTime.now().hour in 6..17

// ---------------------------------------------------------------- steps

private data class StepBar(val label: String, val name: String, val total: Int, val days: Int)

private fun stepBars(mode: Int, days: Map<String, Int>, today: LocalDate): List<StepBar> {
    val loc = Locale.getDefault()
    fun total(d: LocalDate) = days[d.toString()] ?: 0
    fun span(start: LocalDate, end: LocalDate): List<LocalDate> {
        val out = mutableListOf<LocalDate>()
        var d = start
        while (!d.isAfter(end)) { out += d; d = d.plusDays(1) }
        return out
    }
    return when (mode) {
        0 -> (6 downTo 0).map { back ->
            val d = today.minusDays(back.toLong())
            StepBar(
                label = d.format(DateTimeFormatter.ofPattern("EEEEE", loc)),
                name = when (back) {
                    0 -> "Today"
                    1 -> "Yesterday"
                    else -> d.format(DateTimeFormatter.ofPattern("EEE d MMM", loc))
                },
                total = total(d),
                days = 1
            )
        }
        1 -> {
            val firstDow = WeekFields.of(loc).firstDayOfWeek
            val thisWeek = today.with(TemporalAdjusters.previousOrSame(firstDow))
            val dm = DateTimeFormatter.ofPattern("d MMM", loc)
            (5 downTo 0).map { back ->
                val start = thisWeek.minusWeeks(back.toLong())
                val end = if (back == 0) today else start.plusDays(6)
                val list = span(start, end)
                StepBar(
                    label = if (back == 0) "Now" else start.format(dm),
                    name = if (back == 0) "This week" else "${start.format(dm)} – ${end.format(dm)}",
                    total = list.sumOf { total(it) },
                    days = list.count { total(it) > 0 }.coerceAtLeast(1)
                )
            }
        }
        else -> (5 downTo 0).map { back ->
            val start = today.withDayOfMonth(1).minusMonths(back.toLong())
            val end = if (back == 0) today else start.plusMonths(1).minusDays(1)
            val list = span(start, end)
            StepBar(
                label = start.format(DateTimeFormatter.ofPattern("MMM", loc)),
                name = if (back == 0) "${start.format(DateTimeFormatter.ofPattern("MMMM", loc))} so far"
                else start.format(DateTimeFormatter.ofPattern("MMMM yyyy", loc)),
                total = list.sumOf { total(it) },
                days = list.count { total(it) > 0 }.coerceAtLeast(1)
            )
        }
    }
}

private fun hourName(h: Int, use24h: Boolean): String =
    if (use24h) String.format(Locale.getDefault(), "%02d:00", h % 24)
    else "${(h % 12).let { if (it == 0) 12 else it }} ${if (h % 24 < 12) "am" else "pm"}"

@Composable
private fun HourlySteps(hours: IntArray, use24h: Boolean) {
    val cs = MaterialTheme.colorScheme
    val nowHour = remember { LocalDateTime.now().hour }
    var picked by remember { mutableIntStateOf(-1) }
    val busiest = hours.indices.maxByOrNull { hours[it] }?.takeIf { hours[it] > 0 }
    val shown = if (picked in 0..23) picked else busiest ?: nowHour
    val empty = hours.all { it == 0 }
    DetailCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CardLabel("Today by hour", Modifier.weight(1f))
            if (!empty) {
                Text(
                    text = (if (picked < 0 && shown == busiest) "Busiest · " else "") +
                        "${hourName(shown, use24h)}–${hourName(shown + 1, use24h)} · ${fmtInt(hours[shown])}",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant
                )
            }
        }
        val maxH = (hours.maxOrNull() ?: 0).coerceAtLeast(1)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(74.dp)
                .padding(top = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            for (h in 0 until 24) {
                val color = when {
                    !empty && h == shown -> cs.primary
                    h > nowHour -> cs.onSurface.copy(alpha = 0.05f)
                    hours[h] > 0 -> cs.primary.copy(alpha = 0.42f)
                    else -> cs.onSurface.copy(alpha = 0.12f)
                }
                Box(
                    contentAlignment = Alignment.BottomCenter,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { picked = h }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((hours[h].toFloat() / maxH * 60f).coerceAtLeast(3f).dp)
                            .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp, bottomStart = 1.dp, bottomEnd = 1.dp))
                            .background(color)
                    )
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
            listOf(0, 6, 12, 18).forEach { h ->
                Text(
                    hourName(h, use24h),
                    fontSize = 10.sp,
                    color = cs.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Text(
            if (empty) "Fills in as you walk today. Steps taken while Vega was closed are shared over those hours."
            else "Steps taken while Vega was closed are shared over those hours.",
            style = MaterialTheme.typography.labelSmall,
            color = cs.onSurfaceVariant,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}

@Composable
private fun StepsDetail(liveSteps: Int?, use24h: Boolean) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val settings = context.launcherApp.settings
    val goal by settings.stepGoal.collectAsState()
    val today = remember { LocalDate.now() }
    val todayKey = today.toString()
    val steps = liveSteps ?: remember { settings.lastKnownStepsToday(todayKey) }
    val history = remember { settings.stepHistory() }
    val days = remember(history, steps) { history + (todayKey to steps) }

    SheetHeader(
        icon = Icons.AutoMirrored.Outlined.DirectionsWalk,
        title = "Steps",
        subtitle = "Today · goal ${fmtInt(goal)}"
    )

    // Small ring holding only the percentage (always fits); the count sits beside it, so even a
    // six-digit number never runs into the ring
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        val progress = (steps.toFloat() / goal).coerceIn(0f, 1f)
        val track = cs.surfaceContainerHighest
        val ring = cs.primary
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(70.dp)) {
            Canvas(modifier = Modifier.size(70.dp)) {
                val stroke = 7.dp.toPx()
                val inset = stroke / 2
                val arcSize = Size(size.width - stroke, size.height - stroke)
                drawArc(track, 0f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(stroke))
                drawArc(ring, -90f, 360f * progress, false, Offset(inset, inset), arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
            }
            val pct = (steps * 100f / goal).roundToInt()
            Text(
                if (pct > 999) "999%+" else "$pct%",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = cs.onSurface,
                maxLines = 1
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    fmtInt(steps),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = cs.onSurface,
                    maxLines = 1
                )
                Spacer(Modifier.width(6.dp))
                Text("steps", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, modifier = Modifier.padding(bottom = 3.dp))
            }
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatLine("Distance", String.format(Locale.getDefault(), "%.1f km", steps * 0.00075f), Modifier.weight(1f))
                StatLine("Calories", "${fmtInt((steps * 0.04f).roundToInt())} kcal", Modifier.weight(1f))
                StatLine("To goal", if (steps >= goal) "Reached" else "${fmtInt(goal - steps)} left", Modifier.weight(1.15f))
            }
        }
    }

    // Today by hour: 24 small bars, tap one for its count
    HourlySteps(
        hours = remember(steps) { settings.stepsByHour(todayKey) },
        use24h = use24h
    )

    // History chart: days / weeks / months, tap a bar for its count
    var mode by remember { mutableIntStateOf(0) }
    val selected = remember { mutableStateMapOf<Int, Int>() }
    Segmented(listOf("Days", "Weeks", "Months"), mode) { mode = it }
    val bars = remember(mode, days) { stepBars(mode, days, today) }
    val selIdx = (selected[mode] ?: bars.lastIndex).coerceIn(0, bars.lastIndex)
    DetailCard {
        val totalDays = bars.sumOf { it.days }.coerceAtLeast(1)
        Row(verticalAlignment = Alignment.CenterVertically) {
            CardLabel(listOf("Last 7 days", "Last 6 weeks", "Last 6 months")[mode], Modifier.weight(1f))
            Text(
                "avg ${fmtInt(bars.sumOf { it.total } / totalDays)}/day",
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant
            )
        }
        val sel = bars[selIdx]
        val perDay = sel.total / sel.days
        Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.padding(top = 6.dp)) {
            Text(
                "${fmtInt(sel.total)} steps",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = cs.onSurface
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = sel.name + (if (mode != 0) " · ${fmtInt(perDay)}/day" else "") +
                    (if (sel.total > 0 && perDay >= goal) " · goal met" else ""),
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 3.dp)
            )
        }
        val maxV = (maxOf(bars.maxOf { it.total }, if (mode == 0) goal else 0).toFloat()).coerceAtLeast(1f)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(136.dp)
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            bars.forEachIndexed { i, b ->
                val on = i == selIdx
                val hit = b.total > 0 && b.total / b.days >= goal
                val color = when {
                    on -> cs.primary
                    hit -> cs.primary.copy(alpha = 0.42f)
                    else -> cs.onSurface.copy(alpha = 0.14f)
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { selected[mode] = i }
                ) {
                    Text(
                        compactSteps(b.total),
                        fontSize = 9.5.sp,
                        fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
                        color = if (on) cs.onSurface else cs.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((b.total / maxV * 82f).coerceAtLeast(4f).dp)
                            .clip(RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp, bottomStart = 3.dp, bottomEnd = 3.dp))
                            .background(color)
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        b.label,
                        fontSize = 10.5.sp,
                        fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
                        color = if (on) cs.onSurface else cs.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(top = 6.dp)) {
            LegendDot(cs.primary, "selected")
            LegendDot(cs.primary.copy(alpha = 0.42f), "goal met")
            LegendDot(cs.onSurface.copy(alpha = 0.14f), "below goal")
        }
        if (history.isEmpty()) {
            Text(
                "Vega keeps a total for every day from now on, so the chart fills in day by day.",
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }

    // Streak, best day, this week
    val streak = remember(days, goal) {
        var d = if (steps >= goal) today else today.minusDays(1)
        var n = 0
        while ((days[d.toString()] ?: 0) >= goal) { n++; d = d.minusDays(1) }
        n
    }
    val best = days.values.maxOrNull() ?: 0
    val thisWeek = remember(days) { stepBars(1, days, today).last().total }
    TileGrid(
        listOf(
            Tile("Streak", if (streak == 1) "1 day" else "$streak days"),
            Tile("Best day", fmtInt(best)),
            Tile("This week", compactSteps(thisWeek))
        )
    )

    // Daily goal
    DetailCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                CardLabel("Daily goal")
                Text(fmtInt(goal), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold), color = cs.onSurface)
            }
            RoundIconButton(Icons.Rounded.Remove, "Lower goal") { settings.setStepGoal(goal - 500) }
            Spacer(Modifier.width(10.dp))
            RoundIconButton(Icons.Rounded.Add, "Raise goal") { settings.setStepGoal(goal + 500) }
        }
    }

    // A count that went wrong (for example after a phone restart) can be started again
    var confirmReset by remember { mutableStateOf(false) }
    androidx.compose.material3.TextButton(
        onClick = { confirmReset = true },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Reset today's count", color = cs.onSurfaceVariant)
    }
    if (confirmReset) NoGlass {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset today's steps?") },
            text = { Text("Today's count starts again from 0 now. Use this if the number is clearly wrong; earlier days stay as they are.") },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    settings.resetStepsToday()
                    confirmReset = false
                    android.widget.Toast.makeText(context, "Today's steps reset. Home updates within a minute", android.widget.Toast.LENGTH_SHORT).show()
                }) { Text("Reset") }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { confirmReset = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun StatLine(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).background(color, RoundedCornerShape(2.dp)))
        Spacer(Modifier.width(4.dp))
        Text(label, fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun RoundIconButton(icon: ImageVector, description: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.size(38.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = description, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        }
    }
}

// ---------------------------------------------------------------- battery

private data class BatteryInfo(
    val level: Int,
    val charging: Boolean,
    val full: Boolean,
    val plugged: Int,
    val tempC: Float,
    val voltageMv: Int,
    val health: Int,
    val technology: String,
    val cycles: Int
)

private fun Intent.toBatteryInfo(): BatteryInfo? {
    val level = getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
    val scale = getIntExtra(BatteryManager.EXTRA_SCALE, 100).takeIf { it > 0 } ?: 100
    if (level < 0) return null
    val status = getIntExtra(BatteryManager.EXTRA_STATUS, -1)
    return BatteryInfo(
        level = (level * 100 / scale).coerceIn(0, 100),
        charging = status == BatteryManager.BATTERY_STATUS_CHARGING,
        full = status == BatteryManager.BATTERY_STATUS_FULL,
        plugged = getIntExtra(BatteryManager.EXTRA_PLUGGED, 0),
        tempC = getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) / 10f,
        voltageMv = getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0),
        health = getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_UNKNOWN),
        technology = getStringExtra(BatteryManager.EXTRA_TECHNOLOGY).orEmpty(),
        // BatteryManager.EXTRA_CYCLE_COUNT (Android 14+); -1 where the phone doesn't report it
        cycles = getIntExtra("android.os.extra.CYCLE_COUNT", -1)
    )
}

@Composable
private fun rememberBatteryInfo(): BatteryInfo? {
    val context = LocalContext.current
    var info by remember { mutableStateOf<BatteryInfo?>(null) }
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context, intent: Intent) {
                intent.toBatteryInfo()?.let { info = it }
            }
        }
        val sticky = runCatching {
            ContextCompat.registerReceiver(
                context, receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED), ContextCompat.RECEIVER_NOT_EXPORTED
            )
        }.getOrNull()
        sticky?.toBatteryInfo()?.let { info = it }
        onDispose { runCatching { context.unregisterReceiver(receiver) } }
    }
    return info
}

@Composable
private fun BatteryDetail(use24h: Boolean) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val info = rememberBatteryInfo()
    if (info == null) {
        SheetHeader(Icons.Outlined.BatteryChargingFull, "Battery", "Reading battery status…")
        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        return
    }
    val bm = remember { context.getSystemService(BatteryManager::class.java) }
    val plugLabel = when (info.plugged) {
        BatteryManager.BATTERY_PLUGGED_AC -> "charger"
        BatteryManager.BATTERY_PLUGGED_USB -> "USB"
        BatteryManager.BATTERY_PLUGGED_WIRELESS -> "wireless"
        8 -> "dock"
        else -> null
    }
    val now = System.currentTimeMillis()
    val history = remember(info.level, info.charging) { BatteryHistory.points(context) }
    val chargeLeftMs = remember(info.level, info.charging) {
        if (info.charging && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            runCatching { bm?.computeChargeTimeRemaining() ?: -1L }.getOrDefault(-1L)
        } else -1L
    }
    val hoursLeft = remember(info.level, info.charging, history) {
        BatteryHistory.hoursLeft(history, info.level, info.charging || info.full)
    }

    SheetHeader(
        icon = Icons.Outlined.BatteryChargingFull,
        title = "Battery",
        subtitle = when {
            info.full -> "Fully charged"
            info.charging -> "Charging" + (plugLabel?.let { " · $it" } ?: "")
            else -> "On battery"
        }
    )

    val levelColor = when {
        info.charging || info.full -> GOOD_GREEN
        info.level <= 15 -> cs.error
        info.level <= 30 -> WARN_AMBER
        else -> GOOD_GREEN
    }
    DetailCard {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                "${info.level}",
                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Light),
                color = cs.onSurface
            )
            Text("%", style = MaterialTheme.typography.titleLarge, color = cs.onSurfaceVariant, modifier = Modifier.padding(bottom = 8.dp))
            // Short, one line each, kept clear of the big percentage
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp, bottom = 6.dp)
            ) {
                when {
                    info.charging && chargeLeftMs > 0 -> {
                        Text("Full in ${fmtDuration(chargeLeftMs)}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = GOOD_GREEN)
                        Text("at about ${fmtClock(now + chargeLeftMs, use24h)}", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                    }
                    info.charging -> Text("Charging", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = GOOD_GREEN)
                    info.full -> Text("Full", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = GOOD_GREEN)
                    hoursLeft != null -> {
                        Text("${fmtDuration((hoursLeft * 3_600_000L).toLong())} left", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = cs.onSurface, maxLines = 1)
                        Text("at your current use", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, maxLines = 1)
                    }
                    else -> Text("Estimate after an hour on battery", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, textAlign = TextAlign.End)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .border(2.dp, cs.outline.copy(alpha = 0.6f), RoundedCornerShape(9.dp))
                .padding(4.dp)
        ) {
            Box(
                Modifier
                    .fillMaxWidth(info.level / 100f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(5.dp))
                    .background(levelColor)
            )
        }
    }

    // Last 24 hours
    DetailCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CardLabel("Last 24 hours", Modifier.weight(1f))
            LegendDot(GOOD_GREEN.copy(alpha = 0.25f), "charging")
        }
        val dayAgo = now - 24L * 3_600_000L
        val pts = remember(history, info.level) {
            val inRange = history.filter { it.atMs >= dayAgo }
            // Start the line at the level we had 24 h ago, if we know it
            val before = history.lastOrNull { it.atMs < dayAgo }
            (listOfNotNull(before?.copy(atMs = dayAgo)) + inRange +
                BatteryHistory.Point(now, info.level, info.charging || info.full))
        }
        if (pts.size < 3) {
            Text(
                "The chart fills in as Vega notes your battery level through the day.",
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
        } else {
            val grid = cs.outlineVariant
            val start = pts.first().atMs
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .padding(top = 8.dp)
            ) {
                val span = (now - start).coerceAtLeast(1L).toFloat()
                fun x(t: Long) = (t - start) / span * size.width
                fun y(l: Int) = size.height - l / 100f * size.height
                for (i in 0 until pts.size - 1) {
                    if (pts[i].charging) {
                        drawRect(GOOD_GREEN.copy(alpha = 0.12f), Offset(x(pts[i].atMs), 0f), Size(x(pts[i + 1].atMs) - x(pts[i].atMs), size.height))
                    }
                }
                drawLine(grid, Offset(0f, y(50)), Offset(size.width, y(50)), 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 8f)))
                drawLine(grid, Offset(0f, size.height), Offset(size.width, size.height), 1.dp.toPx())
                val path = Path()
                pts.forEachIndexed { i, p -> if (i == 0) path.moveTo(x(p.atMs), y(p.level)) else path.lineTo(x(p.atMs), y(p.level)) }
                drawPath(path, GOOD_GREEN, style = Stroke(2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
                Text(fmtClock(start, use24h), fontSize = 10.sp, color = cs.onSurfaceVariant)
                Spacer(Modifier.weight(1f))
                Text(fmtClock(start + (now - start) / 2, use24h), fontSize = 10.sp, color = cs.onSurfaceVariant)
                Spacer(Modifier.weight(1f))
                Text("now", fontSize = 10.sp, color = cs.onSurfaceVariant)
            }
        }
    }

    // Details
    val capacityMah = remember(info.level) {
        val counter = runCatching { bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER) ?: 0 }.getOrDefault(0)
        if (counter > 0 && info.level >= 5) (counter / 1000f * 100f / info.level).roundToInt().takeIf { it in 1000..20000 } else null
    }
    val tiles = buildList {
        add(Tile("Temperature", String.format(Locale.getDefault(), "%.1f°C", info.tempC), if (info.tempC >= 42f) cs.error else null))
        add(
            Tile(
                "Health",
                when (info.health) {
                    BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
                    BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheating"
                    BatteryManager.BATTERY_HEALTH_DEAD -> "Worn out"
                    BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over voltage"
                    BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
                    else -> "Unknown"
                },
                if (info.health == BatteryManager.BATTERY_HEALTH_GOOD) GOOD_GREEN else null
            )
        )
        if (info.cycles >= 0) add(Tile("Charge cycles", fmtInt(info.cycles)))
        if (info.voltageMv > 0) add(Tile("Voltage", String.format(Locale.getDefault(), "%.2f V", info.voltageMv / 1000f)))
        capacityMah?.let { add(Tile("Capacity", "≈ ${fmtInt(it)} mAh")) }
        if (info.technology.isNotBlank()) add(Tile("Type", info.technology))
    }
    TileGrid(tiles)

    // One button to the phone's battery page (battery saver and usage both live there)
    Button(
        onClick = { startSafely(context, Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS), Intent(Settings.ACTION_SETTINGS)) },
        modifier = Modifier.fillMaxWidth().height(46.dp)
    ) { Text("Battery settings") }
}

// ---------------------------------------------------------------- weather

private fun weatherTint(code: Int, isDay: Boolean): Color = when {
    code in 95..99 || code in 61..67 || code in 80..82 || code in 51..57 -> Color(0xFF252C38)
    code in 71..77 || code in 85..86 -> Color(0xFF2A3342)
    !isDay -> Color(0xFF171C30)
    code == 3 || code == 45 || code == 48 -> Color(0xFF262B33)
    else -> Color(0xFF1F2B3E)
}

@Composable
internal fun ForecastIcon(code: Int, isDay: Boolean, size: Dp) {
    val (vec, color) = when {
        code in 95..99 -> Icons.Rounded.Thunderstorm to Color(0xFFB39DFF)
        code in 71..77 || code in 85..86 -> Icons.Rounded.AcUnit to Color(0xFFBFE3FF)
        code in 61..67 || code in 80..82 -> Icons.Rounded.WaterDrop to RAIN_BLUE
        code in 51..57 -> Icons.Rounded.Grain to Color(0xFF8FC1FF)
        code == 3 || code == 45 || code == 48 -> Icons.Rounded.Cloud to Color(0xFFC3CAD4)
        code == 2 -> Icons.Rounded.FilterDrama to (if (isDay) Color(0xFFF2C46B) else Color(0xFFC9D3E0))
        isDay -> Icons.Rounded.WbSunny to WARN_AMBER
        else -> Icons.Rounded.DarkMode to Color(0xFFC9D3E0)
    }
    Icon(vec, contentDescription = null, tint = color, modifier = Modifier.size(size))
}

private fun localTime(iso: String, use24h: Boolean): String = runCatching {
    LocalDateTime.parse(iso).format(DateTimeFormatter.ofPattern(if (use24h) "HH:mm" else "h:mm a", Locale.getDefault()))
}.getOrDefault("–")

@Composable
private fun WeatherDetail(use24h: Boolean, useFahrenheit: Boolean, onOpenSettings: () -> Unit) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val repo = context.launcherApp.weatherRepository
    val forecast by repo.forecast.collectAsState()
    val hasLocation = remember { repo.hasLocation() }
    var loading by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    fun load(force: Boolean) {
        if (loading) return
        scope.launch {
            loading = true
            failed = !repo.refreshForecast(if (force) 0L else 30L * 60 * 1000)
            loading = false
        }
    }
    LaunchedEffect(hasLocation) { if (hasLocation) load(force = false) }
    fun t(c: Double) = WeatherParser.formatCompactTemperature(c, useFahrenheit)

    if (!hasLocation) {
        SheetHeader(Icons.Outlined.WbSunny, "Weather", "No place set yet")
        Text(
            "Choose a city, or allow location, to see the forecast here.",
            style = MaterialTheme.typography.bodyMedium,
            color = cs.onSurfaceVariant
        )
        Button(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth().height(46.dp)) { Text("Set location") }
        return
    }
    val f: WeatherForecast? = forecast
    if (f == null) {
        SheetHeader(Icons.Outlined.WbSunny, "Weather", if (failed) "Couldn't load the forecast" else "Loading forecast…")
        if (failed) {
            Text("Check your connection and try again.", style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
            Button(onClick = { load(force = true) }, modifier = Modifier.fillMaxWidth().height(46.dp)) { Text("Try again") }
        } else {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
        return
    }

    val ageMin = ((System.currentTimeMillis() - f.updatedAtMs) / 60_000L).coerceAtLeast(0L)
    SheetHeader(
        icon = null,
        title = f.cityName.ifBlank { "Weather" },
        subtitle = when {
            failed -> "Offline · updated ${fmtDuration(ageMin * 60_000L)} ago"
            ageMin < 1 -> "Updated just now"
            else -> "Updated ${fmtDuration(ageMin * 60_000L)} ago"
        },
        trailing = {
            if (loading) {
                CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(20.dp).padding(2.dp))
            } else {
                IconButton(onClick = { load(force = true) }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", tint = cs.primary)
                }
            }
        }
    )

    // Now
    val today = f.daily.firstOrNull()
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        ForecastIcon(f.weatherCode, f.isDay, 72.dp)
        Column {
            Text(t(f.temperatureC), style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Light), color = cs.onSurface)
            Text(WeatherParser.describeWeatherCode(f.weatherCode), style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
            Text(
                "Feels ${t(f.feelsLikeC)}" + (today?.let { " · H ${t(it.maxC)} L ${t(it.minC)}" } ?: ""),
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant
            )
        }
    }

    // Next 12 hours: six columns, every two hours (fits the width, no sideways scroll)
    val nowKey = LocalDateTime.now().truncatedTo(ChronoUnit.HOURS).toString().take(13)
    val upcoming = f.hourly.filter { it.time.take(13) >= nowKey }
    if (upcoming.isNotEmpty()) {
        DetailCard {
            CardLabel("Next 12 hours", Modifier.padding(bottom = 8.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                upcoming.filterIndexed { i, _ -> i % 2 == 0 }.take(6).forEachIndexed { i, h ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text(
                            if (i == 0) "Now" else localTime(h.time, use24h).let { if (use24h) it else it.replace(":00", "") },
                            fontSize = 11.sp,
                            color = cs.onSurfaceVariant,
                            maxLines = 1
                        )
                        Spacer(Modifier.height(4.dp))
                        ForecastIcon(h.weatherCode, h.isDay, 22.dp)
                        Spacer(Modifier.height(4.dp))
                        Text(t(h.temperatureC), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = cs.onSurface)
                        if (h.rainChance >= 20) {
                            Text("${h.rainChance}%", fontSize = 10.sp, color = RAIN_BLUE)
                        }
                    }
                }
            }
        }
    }

    // 7 days
    if (f.daily.isNotEmpty()) {
        val lo = f.daily.minOf { it.minC }
        val hi = f.daily.maxOf { it.maxC }
        val range = (hi - lo).coerceAtLeast(1.0)
        DetailCard(padding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)) {
            CardLabel("7-day forecast", Modifier.padding(bottom = 4.dp))
            f.daily.forEachIndexed { i, d ->
                val name = if (i == 0) "Today" else runCatching {
                    LocalDate.parse(d.date).format(DateTimeFormatter.ofPattern("EEE", Locale.getDefault()))
                }.getOrDefault(d.date)
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 5.dp)) {
                    Text(name, style = MaterialTheme.typography.bodyMedium, color = cs.onSurface, modifier = Modifier.width(52.dp), maxLines = 1)
                    ForecastIcon(d.weatherCode, true, 20.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(t(d.minC), style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant, modifier = Modifier.width(34.dp), textAlign = TextAlign.End)
                    Spacer(Modifier.width(8.dp))
                    val startF = ((d.minC - lo) / range).toFloat()
                    val endF = ((d.maxC - lo) / range).toFloat()
                    Canvas(modifier = Modifier.weight(1f).height(6.dp)) {
                        val r = size.height / 2
                        drawRoundRect(cs.surfaceContainerLow, cornerRadius = androidx.compose.ui.geometry.CornerRadius(r, r))
                        drawRoundRect(
                            brush = Brush.horizontalGradient(listOf(RAIN_BLUE, WARN_AMBER), startX = 0f, endX = size.width),
                            topLeft = Offset(startF * size.width, 0f),
                            size = Size(((endF - startF) * size.width).coerceAtLeast(size.height), size.height),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(r, r)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(t(d.maxC), style = MaterialTheme.typography.bodyMedium, color = cs.onSurface, modifier = Modifier.width(34.dp))
                    Text(
                        if (d.rainChance >= 20) "${d.rainChance}%" else "",
                        fontSize = 11.sp,
                        color = RAIN_BLUE,
                        modifier = Modifier.width(34.dp),
                        textAlign = TextAlign.End
                    )
                }
            }
        }
    }

    // Details
    if (today != null) {
        val uv = today.uvMax
        val uvLabel = when {
            uv < 3 -> "Low"
            uv < 6 -> "Moderate"
            uv < 8 -> "High"
            uv < 11 -> "Very high"
            else -> "Extreme"
        }
        val wind = if (useFahrenheit) "${(f.windKmh * 0.621371).roundToInt()} mph" else "${f.windKmh.roundToInt()} km/h"
        TileGrid(
            listOf(
                Tile("Humidity", "${f.humidity}%"),
                Tile("Wind", wind),
                Tile("UV index", "${uv.roundToInt()} $uvLabel", if (uv >= 6) WARN_AMBER else null),
                Tile("Sunrise", localTime(today.sunrise, use24h)),
                Tile("Sunset", localTime(today.sunset, use24h)),
                Tile("Rain today", String.format(Locale.getDefault(), "%.1f mm", today.rainMm))
            )
        )
    }
}

// ---------------------------------------------------------------- calendar

private fun LocalDate.startMs(): Long = atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

@Composable
private fun CalendarDetail(use24h: Boolean) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val repo = context.launcherApp.calendarRepository
    val loc = Locale.getDefault()
    val today = remember { LocalDate.now() }
    var month by remember { mutableStateOf(YearMonth.from(today)) }
    var selectedDay by remember { mutableStateOf(today) }
    var monthEvents by remember { mutableStateOf<List<CalendarRepository.SheetEvent>>(emptyList()) }
    var upcoming by remember { mutableStateOf<List<CalendarRepository.SheetEvent>>(emptyList()) }
    val firstDow = remember { WeekFields.of(loc).firstDayOfWeek }
    val gridStart = month.atDay(1).with(TemporalAdjusters.previousOrSame(firstDow))
    val weeks = ((month.atDay(1).dayOfWeek.value - firstDow.value + 7) % 7 + month.lengthOfMonth() + 6) / 7

    LaunchedEffect(month) {
        monthEvents = repo.loadRange(gridStart.minusDays(1).startMs(), gridStart.plusDays(weeks * 7L + 1).startMs())
    }
    LaunchedEffect(Unit) {
        upcoming = repo.loadRange(today.startMs(), today.plusDays(150).startMs())
    }

    if (!repo.hasPermission()) {
        SheetHeader(Icons.Outlined.CalendarMonth, "Calendar", "No access to your calendar")
        Text(
            "Turn on Calendar in Home screen settings to see your schedule and holidays here.",
            style = MaterialTheme.typography.bodyMedium,
            color = cs.onSurfaceVariant
        )
        Button(onClick = { SystemActions.openCalendarApp(context) }, modifier = Modifier.fillMaxWidth().height(46.dp)) { Text("Open Calendar") }
        return
    }

    val todayKey = today.toString()
    val weekEnd = today.plusDays(7).toString()
    val weekCount = upcoming.count { !it.isHoliday && it.day >= todayKey && it.day < weekEnd }
    val holidays = upcoming.filter { it.isHoliday && it.day >= todayKey }.distinctBy { it.day + it.title }
    SheetHeader(
        icon = Icons.Outlined.CalendarMonth,
        title = month.format(DateTimeFormatter.ofPattern("MMMM yyyy", loc)),
        subtitle = (if (weekCount == 1) "1 event" else "$weekCount events") + " in the next 7 days",
        trailing = {
            IconButton(onClick = { month = month.minusMonths(1) }) { Icon(Icons.Rounded.ChevronLeft, "Previous month", tint = cs.primary) }
            IconButton(onClick = { month = month.plusMonths(1) }) { Icon(Icons.Rounded.ChevronRight, "Next month", tint = cs.primary) }
        }
    )

    // Month grid
    val eventDays = remember(monthEvents) { monthEvents.filter { !it.isHoliday }.map { it.day }.toSet() }
    val holidayDays = remember(monthEvents) { monthEvents.filter { it.isHoliday }.map { it.day }.toSet() }
    DetailCard(padding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)) {
        Row(modifier = Modifier.fillMaxWidth()) {
            (0 until 7).forEach { i ->
                Text(
                    firstDow.plus(i.toLong()).getDisplayName(java.time.format.TextStyle.NARROW, loc),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = cs.onSurfaceVariant.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        (0 until weeks).forEach { w ->
            Row(modifier = Modifier.fillMaxWidth()) {
                (0 until 7).forEach { i ->
                    val d = gridStart.plusDays(w * 7L + i)
                    val key = d.toString()
                    val inMonth = d.month == month.month
                    val isToday = d == today
                    val isSel = d == selectedDay
                    val isHoliday = key in holidayDays
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp)
                            .clip(CircleShape)
                            .clickable {
                                selectedDay = d
                                if (!inMonth) month = YearMonth.from(d)
                            }
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(30.dp)
                                .then(
                                    when {
                                        isToday -> Modifier.background(cs.primary, CircleShape)
                                        isSel -> Modifier.border(1.5.dp, cs.primary, CircleShape)
                                        else -> Modifier
                                    }
                                )
                        ) {
                            Text(
                                "${d.dayOfMonth}",
                                fontSize = 13.sp,
                                fontWeight = if (isToday || isHoliday) FontWeight.Bold else FontWeight.Normal,
                                color = when {
                                    isToday -> cs.onPrimary
                                    !inMonth -> cs.onSurfaceVariant.copy(alpha = 0.45f)
                                    isHoliday -> cs.primary
                                    else -> cs.onSurface
                                }
                            )
                        }
                        if (key in eventDays) {
                            Box(
                                Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 3.dp)
                                    .size(4.dp)
                                    .background(if (isToday) cs.primary else cs.onSurfaceVariant, CircleShape)
                            )
                        }
                    }
                }
            }
        }
    }

    // Agenda for the selected day (and what comes next when that is today)
    val selKey = selectedDay.toString()
    fun dayName(d: LocalDate): String = when (d) {
        today -> "Today"
        today.plusDays(1) -> "Tomorrow"
        else -> d.format(DateTimeFormatter.ofPattern("EEE d MMM", loc))
    }
    val source = if (selectedDay >= today && selectedDay < today.plusDays(150)) upcoming + monthEvents else monthEvents
    val dayEvents = source.filter { it.day == selKey }.distinctBy { it.eventId to it.beginMs }
    val later = if (selectedDay == today) {
        upcoming.filter { !it.isHoliday && it.day > todayKey }.distinctBy { it.eventId to it.beginMs }.take(4)
    } else emptyList()
    DetailCard(padding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)) {
        CardLabel(dayName(selectedDay), Modifier.padding(vertical = 4.dp))
        if (dayEvents.isEmpty()) {
            Text("Nothing planned", style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant, modifier = Modifier.padding(vertical = 4.dp))
        }
        dayEvents.forEach { ev -> AgendaRow(ev, use24h) }
        var lastDay = ""
        later.forEach { ev ->
            if (ev.day != lastDay) {
                lastDay = ev.day
                CardLabel(dayName(LocalDate.parse(ev.day)), Modifier.padding(top = 8.dp, bottom = 2.dp))
            }
            AgendaRow(ev, use24h)
        }
    }

    // Holidays
    DetailCard(padding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)) {
        CardLabel("Upcoming holidays", Modifier.padding(vertical = 4.dp))
        if (holidays.isEmpty()) {
            Text(
                "Add a holiday calendar in your calendar app (for example Google's \"Holidays in India\") to see holidays here.",
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }
        holidays.take(3).forEachIndexed { i, h ->
            val d = LocalDate.parse(h.day)
            val inDays = ChronoUnit.DAYS.between(today, d)
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 6.dp)) {
                Text(
                    d.format(DateTimeFormatter.ofPattern("EEE d MMM", loc)),
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = cs.primary,
                    modifier = Modifier.width(84.dp)
                )
                Text(h.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = cs.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                if (i == 0) {
                    Spacer(Modifier.width(6.dp))
                    Text(
                        when (inDays) {
                            0L -> "today"
                            1L -> "tomorrow"
                            else -> "$inDays days"
                        },
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = cs.primary,
                        modifier = Modifier
                            .background(cs.primary.copy(alpha = 0.16f), CircleShape)
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }

    SheetButtons(
        left = "Open Calendar",
        onLeft = { SystemActions.openCalendarApp(context) },
        right = "+ New event",
        onRight = {
            val begin = selectedDay.atTime(9, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            startSafely(
                context,
                Intent(Intent.ACTION_INSERT)
                    .setData(CalendarContract.Events.CONTENT_URI)
                    .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, begin)
                    .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, begin + 3_600_000L)
            )
        }
    )
}

@Composable
private fun AgendaRow(ev: CalendarRepository.SheetEvent, use24h: Boolean) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable {
                startSafely(
                    context,
                    Intent(Intent.ACTION_VIEW, ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, ev.eventId))
                        .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, ev.beginMs)
                        .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, ev.endMs)
                )
            }
            .padding(vertical = 6.dp)
    ) {
        Box(
            Modifier
                .width(3.dp)
                .height(34.dp)
                .background(if (ev.color != 0) Color(ev.color).copy(alpha = 1f) else RAIN_BLUE, RoundedCornerShape(3.dp))
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = if (ev.allDay) "All day" else fmtClock(ev.beginMs, use24h) +
                if (ev.endMs > ev.beginMs) "–" + fmtClock(ev.endMs, use24h) else "",
            style = MaterialTheme.typography.bodySmall,
            color = cs.onSurfaceVariant,
            modifier = Modifier.width(if (use24h) 78.dp else 104.dp)
        )
        Text(
            ev.title,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = if (ev.isHoliday) cs.primary else cs.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

// ---------------------------------------------------------------- alarm

@Composable
private fun AlarmDetail(use24h: Boolean) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val am = remember { context.getSystemService(AlarmManager::class.java) }
    var version by remember { mutableIntStateOf(0) }
    val alarm = remember(version) { runCatching { am?.nextAlarmClock }.getOrNull() }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(15_000)
            now = System.currentTimeMillis()
        }
    }
    val appLabel = remember(alarm) {
        val pkg = alarm?.showIntent?.creatorPackage ?: return@remember null
        runCatching {
            val pm = context.packageManager
            pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString()
        }.getOrNull()
    }
    val scope = rememberCoroutineScope()
    fun recheckSoon() {
        scope.launch {
            delay(1500)
            version++
        }
    }

    SheetHeader(
        icon = Icons.Outlined.Alarm,
        title = "Next alarm",
        subtitle = when {
            alarm == null -> "No alarm set"
            appLabel != null -> "Set in $appLabel"
            else -> null
        }
    )

    if (alarm != null) {
        val trigger = alarm.triggerTime
        DetailCard(
            padding = PaddingValues(horizontal = 14.dp, vertical = 20.dp),
            onClick = {
                runCatching { alarm.showIntent!!.let { com.quicklauncher.app.core.PendingIntents.sendOpeningActivity(it) } }
                    .onFailure { SystemActions.openClockApp(context) }
            }
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        SimpleDateFormat(if (use24h) "HH:mm" else "h:mm", Locale.getDefault()).format(Date(trigger)),
                        style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Light),
                        color = cs.onSurface
                    )
                    if (!use24h) {
                        Text(
                            SimpleDateFormat("a", Locale.getDefault()).format(Date(trigger)),
                            style = MaterialTheme.typography.titleMedium,
                            color = cs.onSurfaceVariant,
                            modifier = Modifier.padding(start = 6.dp, bottom = 10.dp)
                        )
                    }
                }
                Text(
                    SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date(trigger)),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = cs.onSurface
                )
                Row(modifier = Modifier.padding(top = 2.dp)) {
                    Text("rings in ", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                    Text(
                        fmtDuration(trigger - now),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = cs.primary
                    )
                }
            }
        }
        val untilMs = trigger - now
        if (untilMs in 1..(24L * 3_600_000L)) {
            DetailCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = Color(0xFF9FB4FF), modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            "Sleep by ${fmtClock(trigger - 8L * 3_600_000L, use24h)} for 8 h of sleep",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = cs.onSurface
                        )
                        Text(
                            "Going to bed now gives you ${fmtDuration(untilMs)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                }
            }
        }
    } else {
        DetailCard {
            Text(
                "Android shares only the next alarm with other apps. Set one in your Clock app, or use a quick alarm below.",
                style = MaterialTheme.typography.bodyMedium,
                color = cs.onSurfaceVariant
            )
        }
    }

    // Quick timer: handed to the Clock app, which starts it without opening
    val timerMinutes = listOf(5, 10, 15, 30)
    DetailCard {
        CardLabel("Quick timer", Modifier.padding(bottom = 8.dp))
        ChipRow(timerMinutes.map { "$it min" }) { i ->
            val min = timerMinutes[i]
            val ok = startSafely(
                context,
                Intent(AlarmClock.ACTION_SET_TIMER)
                    .putExtra(AlarmClock.EXTRA_LENGTH, min * 60)
                    .putExtra(AlarmClock.EXTRA_SKIP_UI, true)
                    .putExtra(AlarmClock.EXTRA_MESSAGE, "Timer")
            )
            Toast.makeText(context, if (ok) "Timer started: $min min" else "No clock app accepted the timer", Toast.LENGTH_SHORT).show()
        }
    }

    // Quick alarm: from now
    val offsets = listOf(30, 60, 120)
    DetailCard {
        CardLabel("Quick alarm", Modifier.padding(bottom = 8.dp))
        ChipRow(listOf("+30 min", "+1 h", "+2 h", "Custom")) { i ->
            if (i == 3) {
                startSafely(context, Intent(AlarmClock.ACTION_SET_ALARM))
                return@ChipRow
            }
            val at = LocalDateTime.now().plusMinutes(offsets[i].toLong())
            val ok = startSafely(
                context,
                Intent(AlarmClock.ACTION_SET_ALARM)
                    .putExtra(AlarmClock.EXTRA_HOUR, at.hour)
                    .putExtra(AlarmClock.EXTRA_MINUTES, at.minute)
                    .putExtra(AlarmClock.EXTRA_SKIP_UI, true)
                    .putExtra(AlarmClock.EXTRA_MESSAGE, "Quick alarm")
            )
            val label = at.format(DateTimeFormatter.ofPattern(if (use24h) "HH:mm" else "h:mm a", Locale.getDefault()))
            Toast.makeText(context, if (ok) "Alarm set for $label" else "No clock app accepted the alarm", Toast.LENGTH_SHORT).show()
            if (ok) recheckSoon()
        }
    }

    SheetButtons(
        left = "All alarms",
        onLeft = { SystemActions.openClockApp(context) },
        right = "+ New alarm",
        onRight = { startSafely(context, Intent(AlarmClock.ACTION_SET_ALARM)) }
    )
}
