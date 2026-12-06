package com.quicklauncher.app.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.view.HapticFeedbackConstants
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quicklauncher.app.core.AppFilter
import com.quicklauncher.app.core.IconLoader
import com.quicklauncher.app.core.QuickCalculator
import com.quicklauncher.app.data.AppEntry
import com.quicklauncher.app.data.SettingsStore
import com.quicklauncher.app.service.NotificationStore
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt

@Composable
fun AppDrawerScreen(
    settings: SettingsStore,
    visibleApps: List<AppEntry>,
    iconLoader: IconLoader,
    focusSearchOnOpen: Boolean,
    onLaunchApp: (AppEntry) -> Unit,
    onAppLongPress: (AppEntry) -> Unit,
    onWebSearch: (String) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val showIcons by settings.showDrawerIcons.collectAsState()
    val iconPackPackage by settings.iconPackPackage.collectAsState()
    val textSize by settings.textSize.collectAsState()
    val showBadges by settings.showNotificationBadges.collectAsState()
    val autoKeyboard by settings.autoKeyboardDrawer.collectAsState()
    val unreadCounts by NotificationStore.unreadPackages.collectAsState()

    var query by remember { mutableStateOf("") }
    val filteredApps = remember(visibleApps, query) {
        AppFilter.filterApps(visibleApps, query)
    }
    val calcResult = remember(query) {
        QuickCalculator.evaluate(query)
    }
    val sectionIndices = remember(visibleApps) {
        AppFilter.buildSectionIndices(visibleApps)
    }

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    val view = LocalView.current

    var activeLetter by remember { mutableStateOf<Char?>(null) }
    var pointerY by remember { mutableFloatStateOf(-1f) }

    LaunchedEffect(focusSearchOnOpen, autoKeyboard) {
        if (focusSearchOnOpen || autoKeyboard) {
            focusRequester.requestFocus()
            keyboard?.show()
        }
    }

    fun closeDrawer() {
        keyboard?.hide()
        onClose()
    }

    fun submitSearch() {
        val q = query.trim()
        if (q.isEmpty()) return
        if (filteredApps.size == 1) {
            keyboard?.hide()
            onLaunchApp(filteredApps.first())
            query = ""
        } else if (filteredApps.isEmpty()) {
            keyboard?.hide()
            onWebSearch(q)
            query = ""
        } else {
            keyboard?.hide()
            onLaunchApp(filteredApps.first())
            query = ""
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Minimal top header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { closeDrawer() }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back to home",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = "Apps",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f)
            )
            Spacer(Modifier.weight(1f))
            Surface(
                onClick = { settings.setShowDrawerIcons(!showIcons) },
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (showIcons) Icons.Rounded.Apps else Icons.Rounded.TextFields,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (showIcons) "Icons" else "Text",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = "${filteredApps.size}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                modifier = Modifier.padding(end = 8.dp)
            )
        }

        // Main list + Niagara-style wave A-Z scroller
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (filteredApps.isEmpty() && query.isNotBlank()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = if (calcResult != null) "Calculation result above" else "No matching app",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f)
                    )
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        onClick = {
                            keyboard?.hide()
                            onWebSearch(query.trim())
                            query = ""
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Public,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "Search web for \"${query.trim()}\"",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = if (query.isBlank()) 48.dp else 20.dp,
                        top = 4.dp,
                        bottom = 12.dp
                    ),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        items = filteredApps,
                        key = { it.componentKey }
                    ) { app ->
                        val unread = if (showBadges) (unreadCounts[app.packageName] ?: 0) else 0
                        DrawerAppRow(
                            app = app,
                            unreadCount = unread,
                            showIcon = showIcons,
                            iconLoader = iconLoader,
                            iconPackPackage = iconPackPackage,
                            fontSizeSp = 19f * textSize.multiplier,
                            onClick = {
                                keyboard?.hide()
                                onLaunchApp(app)
                            },
                            onLongPress = { onAppLongPress(app) }
                        )
                    }
                }
            }

            // Niagara-style wave A-Z fast scroller on the right edge
            if (query.isBlank() && visibleApps.isNotEmpty()) {
                WaveAlphabetScroller(
                    letters = AppFilter.ALPHABET,
                    activeLetter = activeLetter,
                    pointerY = pointerY,
                    onScrub = { letter, y ->
                        pointerY = y
                        if (letter != activeLetter) {
                            activeLetter = letter
                            val tick = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O_MR1) {
                                HapticFeedbackConstants.TEXT_HANDLE_MOVE
                            } else {
                                HapticFeedbackConstants.CLOCK_TICK
                            }
                            view.performHapticFeedback(tick)
                            val targetIdx = sectionIndices[letter] ?: 0
                            coroutineScope.launch {
                                listState.scrollToItem(targetIdx)
                            }
                        }
                    },
                    onRelease = {
                        activeLetter = null
                        pointerY = -1f
                    },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxHeight()
                        .padding(end = 4.dp, top = 8.dp, bottom = 8.dp)
                )
            }

            // Thumb-tracking floating letter pill
            val bubbleSizePx = with(LocalDensity.current) { 56.dp.roundToPx() }
            val bubbleOffsetX = with(LocalDensity.current) { 86.dp.roundToPx() }
            androidx.compose.animation.AnimatedVisibility(
                visible = activeLetter != null && pointerY >= 0f,
                enter = fadeIn(tween(90)) + scaleIn(tween(110), initialScale = 0.7f),
                exit = fadeOut(tween(130)) + scaleOut(tween(130), targetScale = 0.7f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset {
                        IntOffset(
                            x = -bubbleOffsetX,
                            y = (pointerY.roundToInt() - bubbleSizePx / 2).coerceAtLeast(0)
                        )
                    }
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    tonalElevation = 6.dp,
                    shadowElevation = 6.dp,
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = activeLetter?.toString().orEmpty(),
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }

        // Inline quick calculator / unit converter card
        AnimatedVisibility(
            visible = calcResult != null,
            enter = fadeIn(tween(120)),
            exit = fadeOut(tween(100))
        ) {
            calcResult?.let { value ->
                Surface(
                    onClick = {
                        val cm = context.getSystemService(ClipboardManager::class.java)
                        cm.setPrimaryClip(ClipData.newPlainText("Result", value))
                        Toast.makeText(context, "Copied $value", Toast.LENGTH_SHORT).show()
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Calculate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "= $value",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Bottom Search Bar (always in thumb reach)
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            singleLine = true,
            placeholder = {
                Text(
                    text = "Search apps, math, or web…",
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null
                )
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search"
                        )
                    }
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
            keyboardActions = KeyboardActions(onGo = { submitSearch() }),
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f),
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.86f),
                focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.75f),
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .focusRequester(focusRequester)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DrawerAppRow(
    app: AppEntry,
    unreadCount: Int,
    showIcon: Boolean,
    iconLoader: IconLoader,
    iconPackPackage: String,
    fontSizeSp: Float,
    onClick: () -> Unit,
    onLongPress: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = tween(durationMillis = 90),
        label = "drawer_row_press"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(10.dp))
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongPress
            )
            .padding(vertical = 10.dp, horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showIcon) {
            LazyAppIcon(
                app = app,
                iconLoader = iconLoader,
                packPackage = iconPackPackage,
                size = 24.dp
            )
            Spacer(Modifier.width(12.dp))
        }
        Text(
            text = app.displayLabel,
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = fontSizeSp.sp,
                fontWeight = FontWeight.Normal
            ),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
        if (app.isWorkProfile) {
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Work",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
            )
        }
        if (unreadCount > 0) {
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            )
        }
    }
}

@Composable
private fun WaveAlphabetScroller(
    letters: List<Char>,
    activeLetter: Char?,
    pointerY: Float,
    onScrub: (Char, Float) -> Unit,
    onRelease: () -> Unit,
    modifier: Modifier = Modifier
) {
    var railHeightPx by remember { mutableIntStateOf(1) }
    val waveRadiusPx = with(LocalDensity.current) { 92.dp.toPx() }
    val maxBulgePx = with(LocalDensity.current) { 26.dp.toPx() }

    Column(
        modifier = modifier
            .width(34.dp)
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
            val targetInfluence = if (pointerY >= 0f) {
                val dist = abs(centerY - pointerY)
                if (dist < waveRadiusPx) {
                    0.5f * (1f + cos(PI * dist / waveRadiusPx).toFloat())
                } else {
                    0f
                }
            } else {
                0f
            }

            val smoothInfluence by animateFloatAsState(
                targetValue = targetInfluence,
                animationSpec = tween(durationMillis = 80, easing = FastOutSlowInEasing),
                label = "wave_$letter"
            )

            Text(
                text = letter.toString(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onBackground.copy(alpha = 0.52f + smoothInfluence * 0.45f)
                },
                modifier = Modifier.graphicsLayer {
                    translationX = -maxBulgePx * smoothInfluence
                    val s = 1f + smoothInfluence * 0.45f
                    scaleX = s
                    scaleY = s
                }
            )
        }
    }
}
