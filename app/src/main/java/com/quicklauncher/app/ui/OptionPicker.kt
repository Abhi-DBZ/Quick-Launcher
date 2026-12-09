package com.quicklauncher.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * True when every label fits as a chip on one line of [maxWidth]. Measured with the chip's
 * real label style, so the answer follows the phone's font size and the labels' language.
 */
@Composable
internal fun chipsFitOnOneLine(labels: List<String>, maxWidth: Dp, spacing: Dp = 8.dp): Boolean {
    val measurer = rememberTextMeasurer()
    val style = MaterialTheme.typography.labelLarge
    val density = LocalDensity.current
    return remember(labels, maxWidth, style, density) {
        val textPx = labels.sumOf { measurer.measure(it, style, maxLines = 1).size.width }
        val needed = with(density) { textPx.toDp() } + CHIP_PADDING * labels.size + spacing * (labels.size - 1).coerceAtLeast(0)
        needed <= maxWidth
    }
}

/** A chip's padding and border around its label (Material 3 filter chip, no icon). */
private val CHIP_PADDING = 34.dp

/**
 * One choice from a list. Shows chips when they all fit on one line, and otherwise a
 * dropdown row (setting name on the left, current choice on the right), so no option row
 * ever scrolls sideways.
 */
@Composable
internal fun <T> AdaptiveChoiceRow(
    title: String?,
    options: List<T>,
    selected: T,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 16.dp,
    chipShape: Shape? = null
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val labels = remember(options) { options.map(labelOf) }
        if (chipsFitOnOneLine(labels, maxWidth - horizontalPadding * 2)) {
            Column(modifier = Modifier.padding(horizontal = horizontalPadding, vertical = 10.dp)) {
                if (!title.isNullOrBlank()) {
                    Text(text = title, style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(6.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    options.forEachIndexed { i, option ->
                        if (chipShape != null) {
                            FilterChip(
                                selected = option == selected,
                                onClick = { onSelect(option) },
                                label = { Text(labels[i], maxLines = 1) },
                                shape = chipShape
                            )
                        } else {
                            FilterChip(
                                selected = option == selected,
                                onClick = { onSelect(option) },
                                label = { Text(labels[i], maxLines = 1) }
                            )
                        }
                    }
                }
            }
        } else {
            OptionDropdownRow(
                title = title.orEmpty(),
                options = options,
                selected = selected,
                labelOf = labelOf,
                onSelect = onSelect,
                horizontalPadding = horizontalPadding
            )
        }
    }
}

/** Setting name on the left, the current choice in the accent colour on the right; tap for the list. */
@Composable
internal fun <T> OptionDropdownRow(
    title: String,
    options: List<T>,
    selected: T,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 16.dp
) {
    var open by remember { mutableStateOf(false) }
    Box(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { open = true }
                .padding(horizontal = horizontalPadding, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (title.isNotBlank()) {
                Text(text = title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                Spacer(Modifier.size(12.dp))
            }
            Text(
                text = labelOf(selected),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .widthIn(max = 200.dp)
                    .then(if (title.isBlank()) Modifier.weight(1f) else Modifier)
            )
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
        }
        // Anchor at the right edge so the list opens under the current choice
        Box(modifier = Modifier.align(Alignment.BottomEnd)) {
            OptionDropdownMenu(open, { open = false }, options, selected, labelOf) {
                onSelect(it)
                open = false
            }
        }
    }
}

@Composable
internal fun <T> OptionDropdownMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    options: List<T>,
    selected: T,
    labelOf: (T) -> String,
    onPick: (T) -> Unit
) {
    // A pop-up menu can't blur what is behind it, so in the glass style it gets a solid dark
    // panel with the glass edge; glass container colours are see-through and the text would clash.
    val glass = isInsideGlass()
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        modifier = Modifier.heightIn(max = 380.dp).widthIn(min = 180.dp),
        shape = if (glass) RoundedCornerShape(16.dp) else MenuDefaults.shape,
        containerColor = if (glass) Color(0xFF1C1C22) else MenuDefaults.containerColor,
        tonalElevation = if (glass) 0.dp else MenuDefaults.TonalElevation,
        border = if (glass) BorderStroke(1.dp, Glass.Edge) else null
    ) {
        options.forEach { option ->
            val isSel = option == selected
            DropdownMenuItem(
                text = {
                    Text(
                        text = labelOf(option),
                        color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        fontWeight = if (isSel) FontWeight.SemiBold else FontWeight.Normal
                    )
                },
                trailingIcon = if (isSel) {
                    { Icon(Icons.Rounded.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                } else null,
                onClick = { onPick(option) }
            )
        }
    }
}
