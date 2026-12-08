package com.quicklauncher.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.twotone.DirectionsWalk
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.FilterDrama
import androidx.compose.material.icons.outlined.Grain
import androidx.compose.material.icons.outlined.Thunderstorm
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.FilterDrama
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.twotone.AcUnit
import androidx.compose.material.icons.twotone.Cloud
import androidx.compose.material.icons.twotone.FilterDrama
import androidx.compose.material.icons.twotone.Grain
import androidx.compose.material.icons.twotone.Thunderstorm
import androidx.compose.material.icons.twotone.WaterDrop
import androidx.compose.material.icons.twotone.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

/** Shape behind a modern status icon. */
enum class ModernContainer { NONE, SQUIRCLE, CIRCLE, RING, SQUARE, OUTLINE_SQUARE, AURORA }

/** How the glyph inside is drawn: outlined, filled, or two-tone. */
enum class ModernGlyph { LINE, FILL, DUO }

/** Colour token: the theme accent, or the accent at low alpha. Other values are ARGB. */
private const val ACC = 1L
private const val ACC_SOFT = 2L

/**
 * The 20 "modern" status icon themes (codes 20-39, shared with WeatherIconPreset,
 * BatteryIconPreset, StepsIconPreset and StatusIconTheme). Each draws Weather, Battery and
 * Steps as a glyph inside a coloured tile, circle or ring.
 * inks / backgrounds: one entry for all three items, or three (weather, battery, steps).
 * With gradient = true the backgrounds are the two stops of one diagonal gradient.
 */
enum class ModernStatusStyle(
    val code: Int,
    val container: ModernContainer,
    val glyph: ModernGlyph,
    val inks: List<Long>,
    val backgrounds: List<Long> = emptyList(),
    val gradient: Boolean = false,
    val dot: Boolean = false,
    val raised: Boolean = false
) {
    GLASS_TILE(20, ModernContainer.SQUIRCLE, ModernGlyph.LINE, listOf(0xFFFFFFFF), listOf(0x1FFFFFFFL)),
    GRADIENT_ORB(21, ModernContainer.CIRCLE, ModernGlyph.FILL, listOf(0xFFFFFFFF), listOf(ACC, 0xFFFF8A65), gradient = true),
    OUTLINE_RING(22, ModernContainer.RING, ModernGlyph.LINE, listOf(0xFFECECF0)),
    DUOTONE_TILE(23, ModernContainer.SQUIRCLE, ModernGlyph.DUO, listOf(ACC), listOf(ACC_SOFT)),
    CANDY(24, ModernContainer.CIRCLE, ModernGlyph.FILL, listOf(0xFF3B2A00, 0xFF0D3B20, 0xFF3B0D2A), listOf(0xFFFFD66B, 0xFF8FF0B0, 0xFFFFB3D9)),
    MIDNIGHT(25, ModernContainer.CIRCLE, ModernGlyph.LINE, listOf(0xFF7DD3FC), listOf(0xFF0F1D3A)),
    SHARP_LINE(26, ModernContainer.NONE, ModernGlyph.LINE, listOf(ACC)),
    BUBBLE_POP(27, ModernContainer.CIRCLE, ModernGlyph.FILL, listOf(0xFFFFFFFF), listOf(0xFFFF9F1C, 0xFF2EC4B6, 0xFF3A86FF)),
    SOFT_RAISED(28, ModernContainer.SQUIRCLE, ModernGlyph.LINE, listOf(0xFFC9C9D1), listOf(0xFF26262C), raised = true),
    ACCENT_SOLID(29, ModernContainer.NONE, ModernGlyph.FILL, listOf(ACC)),
    EMBER(30, ModernContainer.SQUIRCLE, ModernGlyph.FILL, listOf(0xFFFFFFFF), listOf(0xFFFF512F, 0xFFF09819), gradient = true),
    MINT_FRESH(31, ModernContainer.SQUIRCLE, ModernGlyph.LINE, listOf(0xFF7AF0C0), listOf(0x227AF0C0L)),
    LAVENDER(32, ModernContainer.CIRCLE, ModernGlyph.DUO, listOf(0xFFC4B5FD), listOf(0x2AC4B5FDL)),
    OCEAN_GLASS(33, ModernContainer.SQUIRCLE, ModernGlyph.FILL, listOf(0xFFFFFFFF), listOf(0xFF0EA5E9, 0xFF6366F1), gradient = true),
    CARBON(34, ModernContainer.SQUIRCLE, ModernGlyph.LINE, listOf(0xFFFFFFFF), listOf(0xFF0A0A0A), dot = true),
    PAPER(35, ModernContainer.SQUIRCLE, ModernGlyph.FILL, listOf(0xFF18181B), listOf(0xFFF4F4F5)),
    OUTLINE_SQUARE(36, ModernContainer.OUTLINE_SQUARE, ModernGlyph.LINE, listOf(0xFFECECF0)),
    DOT_ACCENT(37, ModernContainer.NONE, ModernGlyph.LINE, listOf(0xFFECECF0), dot = true),
    SQUARE_TILE(38, ModernContainer.SQUARE, ModernGlyph.FILL, listOf(0xFFFFFFFF), listOf(ACC)),
    AURORA_RING(39, ModernContainer.AURORA, ModernGlyph.LINE, listOf(0xFFFFFFFF));

    companion object {
        fun forCode(code: Int): ModernStatusStyle? = entries.firstOrNull { it.code == code }
    }
}

/** True for the modern tile presets, which are drawn square (battery included). */
internal fun isModernStatusPreset(code: Int): Boolean = ModernStatusStyle.forCode(code) != null

internal enum class StatusGlyphKind { WEATHER, BATTERY, STEPS }

@Composable
internal fun ModernStatusIcon(
    style: ModernStatusStyle,
    kind: StatusGlyphKind,
    modifier: Modifier = Modifier,
    weatherCode: Int = 0,
    percent: Int = 70
) {
    val accent = MaterialTheme.colorScheme.primary
    fun color(v: Long): Color = when (v) {
        ACC -> accent
        ACC_SOFT -> accent.copy(alpha = 0.22f)
        else -> Color(v)
    }
    val i = kind.ordinal
    val ink = color(style.inks.getOrElse(i) { style.inks.first() })

    val shape: Shape = when (style.container) {
        ModernContainer.SQUIRCLE -> RoundedCornerShape(30)
        ModernContainer.SQUARE, ModernContainer.OUTLINE_SQUARE -> RoundedCornerShape(22)
        else -> CircleShape
    }
    var m = modifier
    when (style.container) {
        ModernContainer.NONE -> Unit
        ModernContainer.RING -> m = m.border(1.5.dp, ink.copy(alpha = 0.65f), shape)
        ModernContainer.OUTLINE_SQUARE -> m = m.border(1.5.dp, ink.copy(alpha = 0.65f), shape)
        ModernContainer.AURORA -> m = m
            .clip(shape)
            .background(Brush.sweepGradient(listOf(Color(0xFF22D3EE), Color(0xFFA78BFA), Color(0xFFF472B6), Color(0xFFFBBF24), Color(0xFF22D3EE))))
            .padding(2.dp)
            .background(Color(0xFF15151A), shape)
        else -> {
            if (style.raised) m = m.shadow(3.dp, shape)
            m = if (style.gradient && style.backgrounds.size >= 2) {
                m.clip(shape).background(Brush.linearGradient(listOf(color(style.backgrounds[0]), color(style.backgrounds[1]))))
            } else {
                m.clip(shape).background(color(style.backgrounds.getOrElse(i) { style.backgrounds.firstOrNull() ?: 0x22FFFFFFL }))
            }
        }
    }
    val glyphFraction = if (style.container == ModernContainer.NONE) 0.92f else 0.58f

    Box(modifier = m, contentAlignment = Alignment.Center) {
        val glyphMod = Modifier.fillMaxSize(glyphFraction)
        when (kind) {
            StatusGlyphKind.WEATHER -> Icon(weatherVector(weatherCode, style.glyph), contentDescription = null, tint = ink, modifier = glyphMod)
            StatusGlyphKind.STEPS -> Icon(
                when (style.glyph) {
                    ModernGlyph.LINE -> Icons.AutoMirrored.Outlined.DirectionsWalk
                    ModernGlyph.FILL -> Icons.AutoMirrored.Rounded.DirectionsWalk
                    ModernGlyph.DUO -> Icons.AutoMirrored.TwoTone.DirectionsWalk
                },
                contentDescription = null, tint = ink, modifier = glyphMod
            )
            StatusGlyphKind.BATTERY -> HorizontalBatteryGlyph(percent, ink, style.glyph, glyphMod)
        }
        if (style.dot) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(if (style.container == ModernContainer.NONE) 0.dp else 2.dp)
                    .fillMaxSize(0.24f)
                    .background(accent, CircleShape)
            )
        }
    }
}

private fun weatherVector(code: Int, glyph: ModernGlyph): ImageVector {
    val type = when (code) {
        0, 1 -> 0
        2 -> 1
        3, 45, 48 -> 2
        51, 53, 55, 56, 57 -> 3
        61, 63, 65, 66, 67, 80, 81, 82 -> 4
        71, 73, 75, 77, 85, 86 -> 5
        95, 96, 99 -> 6
        else -> 2
    }
    return when (glyph) {
        ModernGlyph.LINE -> listOf(Icons.Outlined.WbSunny, Icons.Outlined.FilterDrama, Icons.Outlined.Cloud, Icons.Outlined.Grain, Icons.Outlined.WaterDrop, Icons.Outlined.AcUnit, Icons.Outlined.Thunderstorm)[type]
        ModernGlyph.FILL -> listOf(Icons.Rounded.WbSunny, Icons.Rounded.FilterDrama, Icons.Rounded.Cloud, Icons.Rounded.Grain, Icons.Rounded.WaterDrop, Icons.Rounded.AcUnit, Icons.Rounded.Thunderstorm)[type]
        ModernGlyph.DUO -> listOf(Icons.TwoTone.WbSunny, Icons.TwoTone.FilterDrama, Icons.TwoTone.Cloud, Icons.TwoTone.Grain, Icons.TwoTone.WaterDrop, Icons.TwoTone.AcUnit, Icons.TwoTone.Thunderstorm)[type]
    }
}

/** A sideways battery: outline, level bar and tip, sized to the glyph box. */
@Composable
private fun HorizontalBatteryGlyph(percent: Int, ink: Color, glyph: ModernGlyph, modifier: Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val bodyH = h * 0.56f
        val top = (h - bodyH) / 2f
        val tipW = w * 0.08f
        val bodyW = w - tipW - w * 0.04f
        val sw = (h * if (glyph == ModernGlyph.FILL) 0.10f else 0.08f).coerceAtLeast(1.2f)
        val r = bodyH * 0.30f
        if (glyph == ModernGlyph.DUO) {
            drawRoundRect(ink.copy(alpha = 0.30f), Offset(0f, top), Size(bodyW, bodyH), CornerRadius(r, r))
        }
        drawRoundRect(ink, Offset(sw / 2f, top + sw / 2f), Size(bodyW - sw, bodyH - sw), CornerRadius(r, r), style = Stroke(sw))
        drawRoundRect(ink, Offset(bodyW + w * 0.02f, top + bodyH * 0.30f), Size(tipW, bodyH * 0.40f), CornerRadius(tipW / 2f, tipW / 2f))
        val pad = sw * 1.9f
        val level = percent.coerceIn(5, 100) / 100f
        drawRoundRect(
            ink,
            Offset(pad, top + pad),
            Size(((bodyW - 2 * pad) * level).coerceAtLeast(1f), (bodyH - 2 * pad).coerceAtLeast(1f)),
            CornerRadius(r * 0.5f, r * 0.5f)
        )
    }
}
