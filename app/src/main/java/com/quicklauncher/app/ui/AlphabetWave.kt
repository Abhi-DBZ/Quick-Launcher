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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.roundToInt

/** Gap between the A-Z letters and the screen edge: about 4% of the screen width. */
@Composable
fun alphabetWaveEdgeInset(): Dp = (LocalConfiguration.current.screenWidthDp * 0.04f).dp

/** Fixed A-Z rail length, identical on Home and in the App Drawer whatever the favourites count. */
@Composable
fun alphabetWaveRailHeight(): Dp =
    (LocalConfiguration.current.screenHeightDp * 0.58f).coerceIn(300f, 520f).dp

/** Space kept between the bottom of the A-Z rail and the bottom of the screen (Home and App Drawer). */
val ALPHABET_WAVE_BOTTOM_GAP: Dp = 124.dp

/** Horizontal space lists must leave free on the right for the rail. */
@Composable
fun alphabetWaveGutter(): Dp = 48.dp + alphabetWaveEdgeInset()

/**
 * Shared right-edge Alphabet Wave rail + thumb-tracking letter bubble.
 * Touching anywhere along the right strip maps directly to a letter, distorts neighboring
 * letters along a spring-animated Gaussian bell curve, and surfaces a thumb-offset HUD badge.
 */
@Composable
fun BoxScope.AlphabetWave(
    letters: List<Char>,
    activeLetter: Char?,
    pointerY: Float,
    minimalIdle: Boolean = false,
    idleAlpha: Float = 0.72f,
    topOffset: Dp = 0.dp,
    onScrub: (letter: Char, y: Float, isDrag: Boolean) -> Unit,
    onRelease: () -> Unit,
    modifier: Modifier = Modifier
) {
    var railHeightPx by remember { mutableIntStateOf(1) }
    val density = LocalDensity.current
    val waveSigmaPx = with(density) { 44.dp.toPx() }
    val waveCutoffPx = with(density) { 130.dp.toPx() }
    val maxBulgePx = with(density) { 56.dp.toPx() }
    val bubbleSizePx = with(density) { 62.dp.toPx() }
    val edgeInset = alphabetWaveEdgeInset()
    val railHeight = alphabetWaveRailHeight()
    val bubbleOffsetX = with(density) { (112.dp + edgeInset).toPx() }
    val topOffsetPx = with(density) { topOffset.toPx() }

    val isScrubbing = pointerY >= 0f && activeLetter != null
    val railAlpha by animateFloatAsState(
        targetValue = if (isScrubbing) 1f else if (minimalIdle) 0.44f else idleAlpha,
        animationSpec = tween(durationMillis = 140),
        label = "wave_rail_alpha"
    )

    Column(
        modifier = modifier
            .align(Alignment.TopEnd)
            .padding(top = topOffset)
            .height(railHeight)
            // Touch area runs from the letters all the way to the screen edge
            .width(46.dp + edgeInset)
            .onSizeChanged { railHeightPx = it.height.coerceAtLeast(1) }
            .pointerInput(letters, railHeightPx) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    var moved = false
                    fun pickAt(y: Float, isDrag: Boolean) {
                        val clampedY = y.coerceIn(0f, railHeightPx.toFloat())
                        val fraction = (clampedY / railHeightPx.toFloat()).coerceIn(0f, 0.9999f)
                        val idx = (fraction * letters.size).toInt().coerceIn(0, letters.lastIndex)
                        onScrub(letters[idx], clampedY, isDrag)
                    }
                    down.consume()
                    pickAt(down.position.y, isDrag = false)
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) {
                            onRelease()
                            break
                        }
                        if (abs(change.position.y - down.position.y) > 6f) {
                            moved = true
                        }
                        change.consume()
                        pickAt(change.position.y, isDrag = moved)
                    }
                }
            },
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.End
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
                    dampingRatio = 0.68f,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "wave_letter_$letter"
            )

            val showLetterText = !minimalIdle || isScrubbing || index % 2 == 0
            Text(
                text = if (showLetterText) letter.toString() else "·",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
                ),
                color = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onBackground.copy(
                        alpha = (railAlpha * (0.65f + smoothInfluence * 0.5f)).coerceIn(0.24f, 1f)
                    )
                },
                modifier = Modifier
                    .padding(end = 10.dp + edgeInset)
                    .graphicsLayer {
                        translationX = -maxBulgePx * smoothInfluence
                        val s = 1f + smoothInfluence * 0.95f
                        scaleX = s
                        scaleY = s
                    }
            )
        }
    }

    // Floating thumb-offset letter badge so finger never hides selected letter
    AnimatedVisibility(
        visible = isScrubbing,
        enter = fadeIn(tween(75)) + scaleIn(
            spring(dampingRatio = 0.64f, stiffness = Spring.StiffnessMedium),
            initialScale = 0.65f
        ),
        exit = fadeOut(tween(120)) + scaleOut(tween(120), targetScale = 0.65f),
        modifier = Modifier
            .align(Alignment.TopEnd)
            .offset {
                IntOffset(
                    x = -bubbleOffsetX.roundToInt(),
                    y = ((topOffsetPx + pointerY).roundToInt() - bubbleSizePx.roundToInt() / 2).coerceAtLeast(0)
                )
            }
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary,
            tonalElevation = 8.dp,
            shadowElevation = 10.dp,
            modifier = Modifier.size(62.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = activeLetter?.toString().orEmpty(),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}
