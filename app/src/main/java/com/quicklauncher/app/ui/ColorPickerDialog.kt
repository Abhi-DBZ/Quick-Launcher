package com.quicklauncher.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp

/** Rainbow sweep used for the "custom colour" swatch and the hue slider. */
val HUE_RAINBOW: List<Color> = (0..6).map { Color.hsv(it * 60f % 360f, 1f, 1f) }

private fun argbToHsv(argb: Int): FloatArray =
    FloatArray(3).also { android.graphics.Color.colorToHSV(argb, it) }

private fun hsvToArgb(h: Float, s: Float, v: Float): Int =
    android.graphics.Color.HSVToColor(floatArrayOf(h, s, v))

private fun argbToHex(argb: Int): String = String.format("%06X", argb and 0xFFFFFF)

/** Parses "RRGGBB" or "#RRGGBB" (3-digit "RGB" too) to an opaque ARGB int, or null. */
internal fun parseHexColor(text: String): Int? {
    var t = text.trim().removePrefix("#")
    if (t.length == 3) t = t.map { "$it$it" }.joinToString("")
    if (t.length != 6 || t.any { it.digitToIntOrNull(16) == null }) return null
    return (0xFF000000.toInt()) or t.toInt(16)
}

/**
 * Pick any accent colour: hue, saturation and brightness sliders with a live preview,
 * or type a hex code.
 */
@Composable
fun ColorPickerDialog(
    initialArgb: Int,
    onDismiss: () -> Unit,
    onPick: (Int) -> Unit
) {
    val start = remember(initialArgb) { argbToHsv(initialArgb) }
    var hue by remember { mutableFloatStateOf(start[0]) }
    // Start colourful even when the current theme is grey
    var sat by remember { mutableFloatStateOf(if (start[1] < 0.05f) 0.75f else start[1]) }
    var value by remember { mutableFloatStateOf(if (start[2] < 0.15f) 0.85f else start[2]) }
    val argb = hsvToArgb(hue, sat, value)
    var hexText by remember { mutableStateOf(argbToHex(argb)) }
    var hexError by remember { mutableStateOf(false) }

    fun syncHex() {
        hexText = argbToHex(hsvToArgb(hue, sat, value))
        hexError = false
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Custom color") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(argb))
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                    )
                    Spacer(Modifier.width(14.dp))
                    OutlinedTextField(
                        value = hexText,
                        onValueChange = { input ->
                            hexText = input.take(7)
                            val parsed = parseHexColor(hexText)
                            hexError = parsed == null
                            if (parsed != null) {
                                val hsv = argbToHsv(parsed)
                                hue = hsv[0]; sat = hsv[1]; value = hsv[2]
                            }
                        },
                        singleLine = true,
                        isError = hexError,
                        prefix = { Text("#") },
                        label = { Text("Hex") },
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(6.dp))
                GradientSlider(
                    label = "Hue",
                    value = hue,
                    range = 0f..360f,
                    brush = Brush.horizontalGradient(HUE_RAINBOW),
                    onChange = { hue = it; syncHex() }
                )
                GradientSlider(
                    label = "Saturation",
                    value = sat,
                    range = 0f..1f,
                    brush = Brush.horizontalGradient(listOf(Color(hsvToArgb(hue, 0f, value)), Color(hsvToArgb(hue, 1f, value)))),
                    onChange = { sat = it; syncHex() }
                )
                GradientSlider(
                    label = "Brightness",
                    value = value,
                    range = 0f..1f,
                    brush = Brush.horizontalGradient(listOf(Color.Black, Color(hsvToArgb(hue, sat, 1f)))),
                    onChange = { value = it; syncHex() }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onPick(argb); onDismiss() }) { Text("Use color") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun GradientSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    brush: Brush,
    onChange: (Float) -> Unit
) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp)
                    .height(12.dp)
                    .clip(CircleShape)
                    .background(brush)
            )
            Slider(
                value = value.coerceIn(range.start, range.endInclusive),
                onValueChange = onChange,
                valueRange = range,
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = Color.Transparent,
                    inactiveTrackColor = Color.Transparent,
                    activeTickColor = Color.Transparent,
                    inactiveTickColor = Color.Transparent
                )
            )
        }
    }
}
