package com.quicklauncher.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.roundToInt

/**
 * Shared Niagara-style right-edge Alphabet Wave rail + thumb-tracking letter bubble.
 * When [minimalIdle] is true (used on the Home screen), idle letters render subtly
 * and bloom into the full spring-animated bell-curve wave on touch.
 */
@Composable
fun BoxScope.NiagaraAlphabetWave(
    letters: List<Char>,
    activeLetter: Char?,
    pointerY: Float,
    minimalIdle: Boolean = false,
    onScrub: (Char, Float) -> Unit,
    onRelease: () -> Unit,
    modifier: Modifier = Modifier
) {
    var railHeightPx by remember { mutableIntStateOf(1) }
    val density = LocalDensity.current
    val waveSigmaPx = with(density) { 46.dp.toPx() }
    val waveCutoffPx = with(density) { 128.dp.toPx() }
    val maxBulgePx = with(density) { 54.dp.toPx() }
    val bubbleSizePx = with(density) { 58.dp.toPx() }
    val bubbleOffsetX = with(density) { 104.dp.toPx() }

    val isScrubbing = pointerY >= 0f && activeLetter != null
    val railAlpha by animateFloatAsState(
        targetValue = if (isScrubbing) 1f else if (minimalIdle) 0.42f else 0.72f,
        animationSpec = tween(durationMillis = 140),
        label = "wave_rail_alpha"
    )

    Column(
        modifier = modifier
            .align(Alignment.CenterEnd)
            .fillMaxHeight()
            .width(36.dp)
            .onSizeChanged { railHeightPx = it.height.coerceAtLeast(1) }
            .pointerInput(letters, railHeightPx) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    fun pickAt(y: Float) {
                        val clampedY = y.coerceIn(0f, railHeightPx.toFloat())
                        val fraction = (clampedY / railHeightPx.toFloat()).coerceIn(0f, 0.9999f)
                        val idx = (fraction * letters.size).toInt().coerceIn(0, letters.lastIndex)
                        onScrub(letters[idx], clampedY)
                    }
                    down.consume()
                    pickAt(down.position.y)
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) {
                            onRelease()
                            break
                        }
                        change.consume()
                        pickAt(change.position.y)
                    }
                }
            },
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val step = railHeightPx.toFloat() / letters.size.coerceAtLeast(1)
        letters.forEachIndexed { index, letter ->
            val selected = letter == activeLetter
            val centerY = (index + 0.5f) * step
            val targetInfluence = if (isScrubbing) {
                val dist = abs(centerY - pointerY)
                if (dist < waveCutoffPx) {
                    val norm = dist / waveSigmaPx
                    exp(-0.5f * norm * norm)
                } else {
                    0f
                }
            } else {
                0f
            }

            val smoothInfluence by animateFloatAsState(
                targetValue = targetInfluence,
                animationSpec = spring(
                    dampingRatio = 0.72f,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "wave_letter_$letter"
            )

            val showLetterText = !minimalIdle || isScrubbing || index % 2 == 0
            Text(
                text = if (showLetterText) letter.toString() else "·",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onBackground.copy(
                        alpha = (railAlpha * (0.65f + smoothInfluence * 0.5f)).coerceIn(0.22f, 1f)
                    )
                },
                modifier = Modifier.graphicsLayer {
                    translationX = -maxBulgePx * smoothInfluence
                    val s = 1f + smoothInfluence * 0.75f
                    scaleX = s
                    scaleY = s
                }
            )
        }
    }

    // Floating thumb-tracking letter badge at the peak of the wave
    androidx.compose.animation.AnimatedVisibility(
        visible = isScrubbing,
        enter = fadeIn(tween(80)) + scaleIn(
            spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
            initialScale = 0.65f
        ),
        exit = fadeOut(tween(120)) + scaleOut(tween(120), targetScale = 0.65f),
        modifier = Modifier
            .align(Alignment.TopEnd)
            .offset {
                IntOffset(
                    x = -bubbleOffsetX.roundToInt(),
                    y = (pointerY.roundToInt() - bubbleSizePx.roundToInt() / 2).coerceAtLeast(0)
                )
            }
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary,
            tonalElevation = 6.dp,
            shadowElevation = 8.dp,
            modifier = Modifier.size(58.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = activeLetter?.toString().orEmpty(),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}
