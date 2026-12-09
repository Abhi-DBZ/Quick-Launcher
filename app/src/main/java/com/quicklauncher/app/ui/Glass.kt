package com.quicklauncher.app.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import android.view.Window
import android.view.WindowManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.quicklauncher.app.launcherApp
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * The "Glass" sheet style (Settings > Look > Sheet background): status sheets, the clock sheet,
 * the Home menu, the floating-button sheet and the drawer search bar become a dark frosted
 * panel with a light edge, drawn in one soft white instead of the accent, while Home blurs
 * behind them. Solid (the default) keeps the plain dark sheets.
 */
object Glass {
    /** The single colour used inside glass panels in place of the accent. */
    val Ink = Color(0xFFF2F2F5)
    private val Fill = Color(0xFF101016)
    val Edge = Color.White.copy(alpha = 0.16f)

    /** Home can blur behind panels on Android 12+; without blur the panel is darker. */
    val canBlur: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val fill: Color get() = Fill.copy(alpha = if (canBlur) 0.62f else 0.84f)

    /** How many glass panels are open; while any is, Home is blurred. */
    var openPanels by mutableIntStateOf(0)
        internal set
}

/** True when the user picked the Glass sheet style. */
@Composable
fun rememberSheetGlass(): Boolean {
    val settings = LocalContext.current.launcherApp.settings
    val glass by settings.sheetGlass.collectAsState()
    return glass
}

/** The solid colours outside the glass, so dialogs opened from a glass panel stay solid. */
private val LocalSolidColorScheme = staticCompositionLocalOf<ColorScheme?> { null }

/**
 * Glass colours for everything inside: one soft white for the accent roles, see-through
 * white for cards and tracks, white text. The accent stays reachable through [AccentTheme]
 * (the clock preview keeps it).
 */
@Composable
fun GlassTheme(content: @Composable () -> Unit) {
    val base = MaterialTheme.colorScheme
    val accent = LocalAccentColorScheme.current ?: base
    val scheme = remember(base) { glassColorScheme(base) }
    CompositionLocalProvider(
        LocalAccentColorScheme provides accent,
        LocalSolidColorScheme provides (LocalSolidColorScheme.current ?: base)
    ) {
        MaterialTheme(colorScheme = scheme, typography = MaterialTheme.typography, content = content)
    }
}

/**
 * The solid colours even inside a glass panel. App icons are coloured from this, so they look the
 * same in a glass pop-up or glass Settings as on Home (glass container colours are see-through white).
 */
@Composable
fun solidColorScheme(): ColorScheme = LocalSolidColorScheme.current ?: MaterialTheme.colorScheme

/** True inside a [GlassTheme] (glass colours in force), false in solid colours or under [NoGlass]. */
@Composable
fun isInsideGlass(): Boolean = LocalSolidColorScheme.current != null

/** Back to the solid colours: for dialogs and pickers opened from inside a glass panel. */
@Composable
fun NoGlass(content: @Composable () -> Unit) {
    val solid = LocalSolidColorScheme.current
    if (solid == null) {
        content()
    } else {
        CompositionLocalProvider(LocalSolidColorScheme provides null) {
            MaterialTheme(colorScheme = solid, typography = MaterialTheme.typography, content = content)
        }
    }
}

private fun glassColorScheme(b: ColorScheme): ColorScheme {
    val ink = Glass.Ink
    val dark = Color(0xFF141418)
    val w = Color.White
    return b.copy(
        primary = ink, onPrimary = dark,
        primaryContainer = w.copy(alpha = 0.18f), onPrimaryContainer = w,
        inversePrimary = ink,
        secondary = ink, onSecondary = dark,
        secondaryContainer = w.copy(alpha = 0.16f), onSecondaryContainer = w,
        tertiary = ink, onTertiary = dark,
        tertiaryContainer = w.copy(alpha = 0.16f), onTertiaryContainer = w,
        background = Color.Transparent, onBackground = w.copy(alpha = 0.95f),
        surface = Color.Transparent, onSurface = w.copy(alpha = 0.95f),
        surfaceVariant = w.copy(alpha = 0.10f), onSurfaceVariant = w.copy(alpha = 0.64f),
        surfaceTint = Color.Transparent,
        surfaceBright = w.copy(alpha = 0.14f), surfaceDim = Color.Transparent,
        surfaceContainerLowest = w.copy(alpha = 0.04f),
        surfaceContainerLow = w.copy(alpha = 0.06f),
        surfaceContainer = w.copy(alpha = 0.08f),
        surfaceContainerHigh = w.copy(alpha = 0.10f),
        surfaceContainerHighest = w.copy(alpha = 0.13f),
        outline = w.copy(alpha = 0.36f), outlineVariant = w.copy(alpha = 0.16f)
    )
}

/** Dark frosted fill, a soft glow fading down from the top, and a thin light edge. */
@Composable
fun Modifier.glassPanel(shape: Shape): Modifier {
    val glowPx = with(LocalDensity.current) { 90.dp.toPx() }
    val fill = Glass.fill
    return this
        .clip(shape)
        .background(fill)
        .drawBehind {
            drawRect(
                Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.07f), Color.Transparent),
                    startY = 0f,
                    endY = glowPx
                )
            )
        }
        .border(1.dp, Glass.Edge, shape)
}

/** Glass for small round things (the floating button, the drawer search button). */
fun Modifier.glassButtonFill(): Modifier = this.background(
    Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.14f), Color.White.copy(alpha = 0.03f)))
)

/** Colours for the floating button's Glass style. */
object GlassButton {
    val container = Color(0xFF101016).copy(alpha = 0.55f)
    val content = Glass.Ink
    val border = Color.White.copy(alpha = 0.22f)
}

/** Blurs Home while this panel is shown (Glass style only). */
@Composable
fun RequestHomeBlur(enabled: Boolean = true) {
    DisposableEffect(enabled) {
        if (enabled) Glass.openPanels++
        onDispose { if (enabled) Glass.openPanels = (Glass.openPanels - 1).coerceAtLeast(0) }
    }
}

/** The sheet handle drawn inside a glass panel. */
@Composable
fun GlassDragHandle() {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 10.dp)
    ) {
        Box(
            Modifier
                .size(width = 32.dp, height = 4.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.42f))
        )
    }
}

/**
 * Blur for Home while a glass panel is open: animates in and out, applied in the layer only
 * (no redraw of Home's content). No effect before Android 12.
 */
@Composable
fun Modifier.homeGlassBlur(): Modifier {
    if (!Glass.canBlur) return this
    val radiusPx = with(LocalDensity.current) { 18.dp.toPx() }
    val anim = remember { Animatable(0f) }
    val open = Glass.openPanels > 0
    LaunchedEffect(open) { anim.animateTo(if (open) 1f else 0f, tween(if (open) 220 else 180)) }
    return this.graphicsLayer {
        val r = anim.value * radiusPx
        renderEffect = if (r > 0.5f) BlurEffect(r, r, TileMode.Decal) else null
    }
}

/** Glass colours inside when [glass], otherwise the content as it is. */
@Composable
fun MaybeGlass(glass: Boolean, content: @Composable () -> Unit) {
    if (glass) GlassTheme(content) else content()
}


/** Tint over the wallpaper behind Settings in the Glass style; darker where the wallpaper can't blur. */
val Glass.settingsBackdrop: Color
    get() = Color(0xFF0A0A0E).copy(alpha = if (canBlur) 0.60f else 0.86f)

/**
 * Blurs the wallpaper behind the whole window while [active] (Glass Settings), easing in and out.
 * Uses the window's blur-behind (Android 12+); phones that turn window blur off (for example in
 * battery saver) simply show the darker tint without blur.
 */
@Composable
fun WindowWallpaperBlur(active: Boolean) {
    if (!Glass.canBlur) return
    val window = LocalContext.current.findActivity()?.window ?: return
    val radiusPx = with(LocalDensity.current) { 30.dp.toPx() }
    val anim = remember { Animatable(0f) }
    LaunchedEffect(active) { anim.animateTo(if (active) 1f else 0f, tween(if (active) 240 else 180)) }
    LaunchedEffect(window) {
        snapshotFlow { (anim.value * radiusPx).roundToInt() }
            .distinctUntilChanged()
            .collect { setBlurBehind(window, it) }
    }
    DisposableEffect(window) { onDispose { setBlurBehind(window, 0) } }
}

private fun setBlurBehind(window: Window, radius: Int) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    runCatching {
        val lp = window.attributes
        val on = radius > 0
        val flags = if (on) lp.flags or WindowManager.LayoutParams.FLAG_BLUR_BEHIND
        else lp.flags and WindowManager.LayoutParams.FLAG_BLUR_BEHIND.inv()
        if (flags == lp.flags && lp.blurBehindRadius == radius) return
        lp.flags = flags
        lp.blurBehindRadius = radius
        window.attributes = lp
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
