package com.quicklauncher.app.ui

import android.graphics.Rect
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import com.quicklauncher.app.core.LaunchOrigin
import com.quicklauncher.app.data.CloseAnimation

/** Remembers this row's on-screen bounds as the launch origin whenever it is touched. */
internal fun Modifier.launchOrigin(appKey: String?): Modifier = composed {
    val bounds = remember { Rect() }
    this
        .onGloballyPositioned { coords ->
            val b = coords.boundsInWindow()
            bounds.set(b.left.toInt(), b.top.toInt(), b.right.toInt(), b.bottom.toInt())
        }
        .pointerInput(appKey) {
            awaitEachGesture {
                // Initial pass and no consuming: the row's own click handling is untouched
                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                if (!bounds.isEmpty) LaunchOrigin.recordTap(Rect(bounds), appKey)
            }
        }
}

/** A short highlight on the Home row an app was opened from, as Home comes back ("Back to app"). */
internal fun Modifier.returnGlow(appKey: String, color: Color): Modifier = composed {
    val glow = remember { Animatable(0f) }
    val tick = LaunchOrigin.glowTick
    LaunchedEffect(tick) {
        if (tick > 0 && LaunchOrigin.glowKey == appKey) {
            glow.snapTo(0.38f)
            glow.animateTo(0f, tween(durationMillis = 900))
        }
    }
    drawBehind {
        val a = glow.value
        if (a > 0f) drawRoundRect(color.copy(alpha = a), cornerRadius = CornerRadius(10.dp.toPx()))
    }
}

/**
 * Vega's own motion as Home comes back after an app closes. The closing app window itself is
 * animated by the system; this only moves Vega's content underneath it.
 */
@Composable
internal fun Modifier.homeReturnAnimation(style: CloseAnimation): Modifier {
    val progress = remember { Animatable(1f) }
    val tick = LaunchOrigin.returnTick
    LaunchedEffect(tick) {
        if (tick > 0 && style != CloseAnimation.SYSTEM) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = if (style == CloseAnimation.SPRING) {
                    spring(dampingRatio = 0.45f, stiffness = 380f)
                } else {
                    tween(durationMillis = 420, easing = FastOutSlowInEasing)
                }
            )
        }
    }
    if (style == CloseAnimation.SYSTEM) return this
    return this.graphicsLayer { applyHomeReturn(style, progress.value) }
}

/** One frame of the return motion; p runs 0 → 1 (a spring may overshoot past 1). */
private fun GraphicsLayerScope.applyHomeReturn(style: CloseAnimation, p: Float) {
    val fadeIn = (0.4f + 0.6f * p).coerceIn(0f, 1f)
    when (style) {
        CloseAnimation.BACK_TO_APP -> {
            val s = 0.84f + 0.16f * p
            scaleX = s
            scaleY = s
            alpha = fadeIn
            val origin = LaunchOrigin.lastBounds
            transformOrigin = if (origin != null && size.width > 0f && size.height > 0f) {
                TransformOrigin(
                    (origin.exactCenterX() / size.width).coerceIn(0f, 1f),
                    (origin.exactCenterY() / size.height).coerceIn(0f, 1f)
                )
            } else {
                TransformOrigin.Center
            }
        }
        CloseAnimation.ZOOM_IN -> {
            val s = 0.92f + 0.08f * p
            scaleX = s
            scaleY = s
            alpha = fadeIn
        }
        CloseAnimation.ZOOM_OUT -> {
            val s = 1.08f - 0.08f * p
            scaleX = s
            scaleY = s
            alpha = fadeIn
        }
        CloseAnimation.SLIDE_UP -> {
            translationY = (1f - p) * 26.dp.toPx()
            alpha = p.coerceIn(0f, 1f)
        }
        CloseAnimation.FADE -> alpha = p.coerceIn(0f, 1f)
        CloseAnimation.SPRING -> {
            val s = 0.93f + 0.07f * p
            scaleX = s
            scaleY = s
            alpha = (0.5f + 0.5f * p).coerceIn(0f, 1f)
        }
        CloseAnimation.SYSTEM -> Unit
    }
}
