package com.quicklauncher.app.ui

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.OverscrollEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import kotlin.math.abs

/**
 * iOS-style bounce at the top and bottom of a scrolling list, in place of Android's stretch.
 * Dragging past an end pulls the content with growing resistance; letting go springs it
 * back, and a fling that hits an end overshoots a little and settles.
 *
 * Use: `Modifier.verticalScroll(state, overscrollEffect = b).bounceOffset(b)`.
 * The offset goes after verticalScroll: it moves only the content, so the scroll container
 * stays put under the finger. Moving the container itself changes where the finger lands
 * every frame, and the pull at the top then judders.
 */
class BounceOverscrollEffect(private val maxPx: Float) : OverscrollEffect {
    var offset by mutableFloatStateOf(0f)
        private set

    override val isInProgress: Boolean get() = offset != 0f

    override fun applyToScroll(
        delta: Offset,
        source: NestedScrollSource,
        performScroll: (Offset) -> Offset
    ): Offset {
        var dy = delta.y
        var takenByBounce = 0f
        // Pulled past an end and now moving back: undo the pull before scrolling the list.
        if ((offset > 0f && dy < 0f) || (offset < 0f && dy > 0f)) {
            val next = if (offset > 0f) (offset + dy).coerceAtLeast(0f) else (offset + dy).coerceAtMost(0f)
            takenByBounce = next - offset
            offset = next
            dy -= takenByBounce
        }
        val consumed = performScroll(Offset(delta.x, dy))
        val left = dy - consumed.y
        if (left != 0f && source == NestedScrollSource.UserInput) {
            val resistance = 1f - (abs(offset) / maxPx).coerceIn(0f, 1f)
            offset = (offset + left * 0.5f * resistance).coerceIn(-maxPx, maxPx)
            takenByBounce += left
        }
        return Offset(consumed.x, consumed.y + takenByBounce)
    }

    override suspend fun applyToFling(
        velocity: Velocity,
        performFling: suspend (Velocity) -> Velocity
    ) {
        if (offset != 0f) {
            settle(0f)
            return
        }
        val left = performFling(velocity)
        if (abs(left.y) > 50f) {
            // The fling ran into an end: overshoot a little, then settle.
            animate(
                initialValue = 0f,
                targetValue = 0f,
                initialVelocity = (left.y * 0.30f).coerceIn(-maxPx * 14f, maxPx * 14f),
                animationSpec = spring(dampingRatio = 0.62f, stiffness = 260f)
            ) { value, _ -> offset = value.coerceIn(-maxPx, maxPx) }
            offset = 0f
        }
    }

    private suspend fun settle(initialVelocity: Float) {
        animate(
            initialValue = offset,
            targetValue = 0f,
            initialVelocity = initialVelocity,
            animationSpec = spring(dampingRatio = 0.78f, stiffness = 340f)
        ) { value, _ -> offset = value }
        offset = 0f
    }
}

@Composable
fun rememberBounceOverscroll(): BounceOverscrollEffect {
    val maxPx = with(LocalDensity.current) { 110.dp.toPx() }
    return remember(maxPx) { BounceOverscrollEffect(maxPx) }
}

/** Moves the scrolled content with the bounce. Put it after verticalScroll. */
fun Modifier.bounceOffset(effect: BounceOverscrollEffect): Modifier =
    this.graphicsLayer { translationY = effect.offset }
