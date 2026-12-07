package com.quicklauncher.app.ui

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * Compact theme colour chooser: one swipeable row of swatches (custom picker first, then the
 * monochromes and presets), with "All colors" to open them as a grid.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThemeColorPicker(
    seedColor: Int,
    usingMonet: Boolean,
    onPick: (Int) -> Unit,
    onCustom: () -> Unit
) {
    var showAll by remember { mutableStateOf(false) }
    val isCustom = !usingMonet && PRESET_COLORS.none { it.second == seedColor }
    val selectedName = when {
        usingMonet -> "Wallpaper Monet"
        isCustom -> "Custom #" + String.format("%06X", seedColor and 0xFFFFFF)
        else -> PRESET_COLORS.first { it.second == seedColor }.first
    }
    val listState = rememberLazyListState()
    LaunchedEffect(Unit) {
        // Bring the current colour into view (+1: the custom swatch comes first)
        val idx = PRESET_COLORS.indexOfFirst { it.second == seedColor }
        if (!usingMonet && idx > 3) listState.scrollToItem((idx + 1 - 2).coerceAtLeast(0))
    }

    Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Theme color", style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = selectedName,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            TextButton(onClick = { showAll = !showAll }) {
                Text(if (showAll) "Less" else "All colors")
            }
        }
        Spacer(Modifier.height(8.dp))
        if (showAll) {
            FlowRow(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomSwatch(selected = isCustom, color = seedColor, onClick = onCustom)
                PRESET_COLORS.forEach { (name, argb) ->
                    ColorSwatch(name, argb, selected = !usingMonet && seedColor == argb) { onPick(argb) }
                }
            }
        } else {
            LazyRow(
                state = listState,
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item(key = "custom") { CustomSwatch(selected = isCustom, color = seedColor, onClick = onCustom) }
                items(PRESET_COLORS, key = { it.first }) { (name, argb) ->
                    ColorSwatch(name, argb, selected = !usingMonet && seedColor == argb) { onPick(argb) }
                }
            }
        }
    }
}

/** 40dp touch target: a 30dp colour dot, with a ring around it when selected. */
@Composable
private fun SwatchFrame(
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .border(
                width = if (selected) 2.dp else 0.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                shape = CircleShape
            )
            .clickable(onClick = onClick)
            .semantics { contentDescription = label }
            .padding(5.dp),
        contentAlignment = Alignment.Center
    ) { content() }
}

@Composable
private fun ColorSwatch(name: String, argb: Int, selected: Boolean, onClick: () -> Unit) {
    val mono = isMonoSeed(argb)
    val fill = if (mono) Color(0xFF1C1C1F) else Color(argb)
    SwatchFrame(selected = selected, label = name, onClick = onClick) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(fill)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (mono) {
                Box(
                    modifier = Modifier
                        .size(13.dp)
                        .clip(CircleShape)
                        .background(if (argb == MONO_SEED) Color.White else Color(0xFFB9B9C0))
                )
            } else if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = if (fill.luminance() > 0.5f) Color.Black else Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun CustomSwatch(selected: Boolean, color: Int, onClick: () -> Unit) {
    SwatchFrame(selected = selected, label = "Custom color", onClick = onClick) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(Brush.sweepGradient(HUE_RAINBOW)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(if (selected) Color(color) else Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (selected) Icons.Rounded.Check else Icons.Rounded.Add,
                    contentDescription = null,
                    tint = if (selected && Color(color).luminance() <= 0.5f) Color.White else Color.Black,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}
