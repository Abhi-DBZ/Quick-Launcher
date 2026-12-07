package com.quicklauncher.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.quicklauncher.app.QuickLauncherApp
import com.quicklauncher.app.data.ClockStyle
import com.quicklauncher.app.data.SettingsStore
import com.quicklauncher.app.data.StatusIconTheme
import kotlinx.coroutines.launch

/**
 * Quick sheet opened by long-pressing the Home clock, date, weather, battery or steps:
 * clock style and format, which status items show, their icon theme and sizes.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClockStatusSheet(
    settings: SettingsStore,
    onDismiss: () -> Unit,
    onOpenAllSettings: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val clockStyle by settings.clockStyle.collectAsState()
    val clockFormat by settings.clockFormatMode.collectAsState()
    val showWeather by settings.showWeather.collectAsState()
    val showBattery by settings.showBatteryInfo.collectAsState()
    val showSteps by settings.showStepsInfo.collectAsState()
    val showAlarm by settings.showNextAlarm.collectAsState()
    val statusTheme by settings.statusIconTheme.collectAsState()
    val clockScale by settings.clockScale.collectAsState()
    val weatherScale by settings.weatherScale.collectAsState()
    val batteryScale by settings.batteryScale.collectAsState()
    val stepsScale by settings.stepsScale.collectAsState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(bottom = 12.dp)
        ) {
            Text(
                text = "Clock & status",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(12.dp))

            SheetLabel("Clock style")
            ChipScroller {
                ClockStyle.entries.forEach { style ->
                    FilterChip(
                        selected = style == clockStyle,
                        onClick = { settings.setClockStyle(style) },
                        label = { Text(style.label, maxLines = 1) },
                        shape = CircleShape
                    )
                }
            }

            SheetLabel("Time format")
            ChipScroller {
                listOf(
                    SettingsStore.CLOCK_FORMAT_SYSTEM to "System",
                    SettingsStore.CLOCK_FORMAT_12H to "12h",
                    SettingsStore.CLOCK_FORMAT_24H to "24h"
                ).forEach { (mode, label) ->
                    FilterChip(
                        selected = clockFormat == mode,
                        onClick = { settings.setClockFormatMode(mode) },
                        label = { Text(label) },
                        shape = CircleShape
                    )
                }
            }

            SheetLabel("Show")
            SheetSwitch("Weather", showWeather) { enabled ->
                settings.setShowWeather(enabled)
                val repo = (context.applicationContext as QuickLauncherApp).weatherRepository
                repo.schedulePeriodicUpdates()
                if (enabled) scope.launch { repo.refreshNow() }
            }
            SheetSwitch("Battery", showBattery) { settings.setShowBatteryInfo(it) }
            SheetSwitch("Steps", showSteps) { settings.setShowStepsInfo(it) }
            SheetSwitch("Next alarm", showAlarm) { settings.setShowNextAlarm(it) }

            SheetLabel("Status icon theme")
            ChipScroller {
                StatusIconTheme.entries.forEach { theme ->
                    FilterChip(
                        selected = theme == statusTheme,
                        onClick = { settings.setStatusIconTheme(theme) },
                        label = { Text(theme.label, maxLines = 1) },
                        shape = CircleShape
                    )
                }
            }

            CompactSizeEditor(
                items = listOf(
                    SizeEditorItem("Clock", clockScale, settings::setClockScale, 0.70f..1.80f),
                    SizeEditorItem("Weather", weatherScale, settings::setWeatherScale, SettingsStore.MIN_STATUS_SCALE..SettingsStore.MAX_STATUS_SCALE),
                    SizeEditorItem("Battery", batteryScale, settings::setBatteryScale, SettingsStore.MIN_STATUS_SCALE..SettingsStore.MAX_STATUS_SCALE),
                    SizeEditorItem("Steps", stepsScale, settings::setStepsScale, SettingsStore.MIN_STATUS_SCALE..SettingsStore.MAX_STATUS_SCALE)
                )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = {
                    onDismiss()
                    onOpenAllSettings()
                }) { Text("All Home screen settings") }
            }
        }
    }
}

@Composable
private fun SheetLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 6.dp)
    )
}

@Composable
private fun ChipScroller(content: @Composable () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        content()
    }
}

@Composable
private fun SheetSwitch(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onChange(!checked) }
            .padding(horizontal = 20.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
