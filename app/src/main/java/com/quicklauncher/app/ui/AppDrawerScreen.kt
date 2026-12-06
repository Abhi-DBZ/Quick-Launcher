package com.quicklauncher.app.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.view.HapticFeedbackConstants
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quicklauncher.app.core.AppFilter
import com.quicklauncher.app.core.IconLoader
import com.quicklauncher.app.core.QuickCalculator
import com.quicklauncher.app.data.AppEntry
import com.quicklauncher.app.data.HomeButtonStyle
import com.quicklauncher.app.data.SettingsStore
import com.quicklauncher.app.service.NotificationStore
import kotlinx.coroutines.launch

@Composable
fun AppDrawerScreen(
    settings: SettingsStore,
    visibleApps: List<AppEntry>,
    iconLoader: IconLoader,
    focusSearchOnOpen: Boolean,
    initialSectionLetter: Char? = null,
    onLaunchApp: (AppEntry) -> Unit,
    onAppLongPress: (AppEntry) -> Unit,
    onWebSearch: (String) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val showIcons by settings.showDrawerIcons.collectAsState()
    val monochromeAppIcons by settings.monochromeAppIcons.collectAsState()
    val iconPackPackage by settings.iconPackPackage.collectAsState()
    val homeButtonStyle by settings.homeButtonStyle.collectAsState()
    val textSize by settings.textSize.collectAsState()
    val showBadges by settings.showNotificationBadges.collectAsState()
    val autoKeyboard by settings.autoKeyboardDrawer.collectAsState()
    val unreadCounts by NotificationStore.unreadPackages.collectAsState()

    var query by remember { mutableStateOf("") }
    var searchExpanded by remember { mutableStateOf(focusSearchOnOpen || autoKeyboard) }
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

    LaunchedEffect(initialSectionLetter) {
        if (initialSectionLetter != null) {
            val idx = sectionIndices[initialSectionLetter] ?: 0
            listState.scrollToItem(idx)
        }
    }

    LaunchedEffect(searchExpanded) {
        if (searchExpanded) {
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
                text = "All apps",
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

        // Main list + curved wave A-Z scroller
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
                        bottom = 88.dp
                    ),
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(
                        items = filteredApps,
                        key = { _, app -> app.componentKey }
                    ) { index, app ->
                        val bucket = AppFilter.indexBucketFor(app.displayLabel)
                        val prevBucket = if (index > 0) AppFilter.indexBucketFor(filteredApps[index - 1].displayLabel) else null
                        val showSectionHeader = query.isBlank() && bucket != prevBucket

                        if (showSectionHeader) {
                            val isActiveHeader = activeLetter == bucket
                            val headerScale by animateFloatAsState(
                                targetValue = if (isActiveHeader) 1.18f else 1f,
                                animationSpec = tween(110),
                                label = "drawer_header_scale_$bucket"
                            )
                            Text(
                                text = bucket.toString(),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (isActiveHeader) FontWeight.Bold else FontWeight.SemiBold,
                                    fontSize = 14.sp
                                ),
                                color = if (isActiveHeader) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
                                },
                                modifier = Modifier
                                    .padding(
                                        start = 6.dp,
                                        top = if (index == 0) 2.dp else 12.dp,
                                        bottom = 2.dp
                                    )
                                    .graphicsLayer {
                                        scaleX = headerScale
                                        scaleY = headerScale
                                    }
                            )
                        }

                        val unread = if (showBadges) (unreadCounts[app.packageName] ?: 0) else 0
                        DrawerAppRow(
                            app = app,
                            unreadCount = unread,
                            isHighlighted = activeLetter == bucket,
                            showIcon = showIcons,
                            iconLoader = iconLoader,
                            iconPackPackage = iconPackPackage,
                            monochromeTint = monochromeAppIcons,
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

            // Shared curved wave A-Z scroller (stops cleanly above bottom-right floating button)
            if (query.isBlank() && visibleApps.isNotEmpty()) {
                AlphabetWave(
                    letters = AppFilter.ALPHABET,
                    activeLetter = activeLetter,
                    pointerY = pointerY,
                    minimalIdle = false,
                    onScrub = { letter, y, isDrag ->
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
                                if (isDrag) {
                                    listState.scrollToItem(targetIdx)
                                } else {
                                    listState.animateScrollToItem(targetIdx)
                                }
                            }
                        }
                    },
                    onRelease = {
                        activeLetter = null
                        pointerY = -1f
                    },
                    modifier = Modifier.padding(top = 8.dp, bottom = 80.dp)
                )
            }

            // Bottom-right floating circle Search button -> expands into sleek pill search
            AnimatedContent(
                targetState = searchExpanded,
                transitionSpec = {
                    (fadeIn(tween(150)) + scaleIn(tween(150), initialScale = 0.85f)) togetherWith
                        (fadeOut(tween(120)) + scaleOut(tween(120), targetScale = 0.85f))
                },
                label = "drawer_search_fab_or_pill",
                modifier = Modifier.align(Alignment.BottomEnd)
            ) { expanded ->
                if (!expanded) {
                    val fabContainer = when (homeButtonStyle) {
                        HomeButtonStyle.ACCENT_FILLED -> MaterialTheme.colorScheme.primary
                        HomeButtonStyle.TONAL -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.94f)
                        HomeButtonStyle.SURFACE_GLASS -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.84f)
                        HomeButtonStyle.OUTLINED -> MaterialTheme.colorScheme.background.copy(alpha = 0.35f)
                        HomeButtonStyle.ICON_ONLY -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f)
                    }
                    val fabContent = when (homeButtonStyle) {
                        HomeButtonStyle.ACCENT_FILLED -> MaterialTheme.colorScheme.onPrimary
                        HomeButtonStyle.TONAL -> MaterialTheme.colorScheme.onPrimaryContainer
                        else -> MaterialTheme.colorScheme.primary
                    }
                    val fabBorder = when (homeButtonStyle) {
                        HomeButtonStyle.OUTLINED -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.78f))
                        HomeButtonStyle.SURFACE_GLASS -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                        else -> null
                    }

                    Surface(
                        onClick = { searchExpanded = true },
                        shape = CircleShape,
                        color = fabContainer,
                        border = fabBorder,
                        shadowElevation = 6.dp,
                        tonalElevation = 4.dp,
                        modifier = Modifier.padding(end = 22.dp, bottom = 14.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(50.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search apps",
                                tint = fabContent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        androidx.compose.animation.AnimatedVisibility(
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
                                    shape = RoundedCornerShape(999.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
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
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            },
                            trailingIcon = {
                                IconButton(
                                    onClick = {
                                        if (query.isNotEmpty()) {
                                            query = ""
                                        } else {
                                            keyboard?.hide()
                                            searchExpanded = false
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = if (query.isNotEmpty()) "Clear search" else "Collapse search"
                                    )
                                }
                            },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                            keyboardActions = KeyboardActions(onGo = { submitSearch() }),
                            shape = RoundedCornerShape(999.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.96f),
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f),
                                focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.75f),
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DrawerAppRow(
    app: AppEntry,
    unreadCount: Int,
    isHighlighted: Boolean,
    showIcon: Boolean,
    iconLoader: IconLoader,
    iconPackPackage: String,
    monochromeTint: Boolean = false,
    fontSizeSp: Float,
    onClick: () -> Unit,
    onLongPress: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = when {
            pressed -> 0.965f
            isHighlighted -> 1.03f
            else -> 1f
        },
        animationSpec = tween(durationMillis = 100),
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
                size = 24.dp,
                monochromeTint = monochromeTint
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
