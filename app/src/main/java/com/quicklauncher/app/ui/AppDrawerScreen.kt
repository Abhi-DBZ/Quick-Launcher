package com.quicklauncher.app.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.view.HapticFeedbackConstants
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quicklauncher.app.core.AppFilter
import com.quicklauncher.app.core.ContactHit
import com.quicklauncher.app.core.ContactSearch
import com.quicklauncher.app.core.IconLoader
import com.quicklauncher.app.core.QuickCalculator
import com.quicklauncher.app.core.SettingsSearch
import com.quicklauncher.app.core.UnitConverter
import androidx.compose.material.icons.rounded.Tune
import com.quicklauncher.app.data.AppEntry
import com.quicklauncher.app.data.HomeButtonStyle
import com.quicklauncher.app.data.IconShape
import com.quicklauncher.app.data.IconThemeStyle
import com.quicklauncher.app.data.SettingsStore
import com.quicklauncher.app.service.NotificationStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs

@Composable
fun AppDrawerScreen(
    settings: SettingsStore,
    visibleApps: List<AppEntry>,
    iconLoader: IconLoader,
    focusSearchOnOpen: Boolean,
    initialSectionLetter: Char? = null,
    onLaunchApp: (AppEntry) -> Unit,
    onAppLongPress: (AppEntry, Float?) -> Unit,
    onWebSearch: (String) -> Unit,
    onOpenVegaSettings: (SettingsCategory) -> Unit = {},
    onClose: () -> Unit,
    onSwipeBackHome: () -> Unit = onClose
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val showIcons by settings.showDrawerIcons.collectAsState()
    val monochromeAppIcons by settings.monochromeAppIcons.collectAsState()
    val iconThemeStyle by settings.iconThemeStyle.collectAsState()
    val iconShape by settings.iconShape.collectAsState()
    val iconSizeDp by settings.iconSizeDp.collectAsState()
    val iconPackPackage by settings.iconPackPackage.collectAsState()
    val homeButtonStyle by settings.homeButtonStyle.collectAsState()
    val drawerFontScale by settings.drawerFontScale.collectAsState()
    val showBadges by settings.showNotificationBadges.collectAsState()
    val autoKeyboard by settings.autoKeyboardDrawer.collectAsState()
    val unreadCounts by NotificationStore.unreadPackages.collectAsState()
    val markNewApps by settings.markNewApps.collectAsState()
    val searchContacts by settings.searchContacts.collectAsState()
    val searchSettings by settings.searchSettings.collectAsState()
    val nowMs = remember(visibleApps) { System.currentTimeMillis() }

    var query by remember { mutableStateOf("") }
    var searchExpanded by remember { mutableStateOf(focusSearchOnOpen || autoKeyboard) }
    val filteredApps = remember(visibleApps, query) {
        AppFilter.filterApps(visibleApps, query)
    }
    val settingsHits = remember(query, searchSettings) {
        if (searchSettings) SettingsSearch.search(query) else emptyList()
    }
    // Vega's own options ("pure black", "gestures"), opening the right Settings page
    val vegaHits = remember(query, searchSettings) {
        if (searchSettings) searchVegaSettings(query) else emptyList()
    }
    var contactHits by remember { mutableStateOf<List<ContactHit>>(emptyList()) }
    LaunchedEffect(query, searchContacts) {
        if (!searchContacts || query.trim().length < 2) {
            contactHits = emptyList()
            return@LaunchedEffect
        }
        delay(120) // let fast typing settle before querying the contacts provider
        contactHits = withContext(Dispatchers.IO) { ContactSearch.search(context, query) }
    }
    val hasExtraHits = query.isNotBlank() &&
        (vegaHits.isNotEmpty() || settingsHits.isNotEmpty() || contactHits.isNotEmpty())
    // Maths ("12*7") or a unit conversion ("5 km in miles")
    val calcResult = remember(query) {
        QuickCalculator.evaluate(query) ?: UnitConverter.convert(query)
    }
    val sectionIndices = remember(visibleApps) {
        AppFilter.buildSectionIndices(visibleApps)
    }
    val availableLetters = remember(sectionIndices) {
        AppFilter.ALPHABET.filter { it in sectionIndices }.ifEmpty { AppFilter.ALPHABET }
    }

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    val view = LocalView.current

    var activeLetter by remember { mutableStateOf<Char?>(null) }
    var pointerY by remember { mutableFloatStateOf(-1f) }

    val swipeBackThresholdPx = with(density) { 56.dp.toPx() }
    val rightEdgeReservePx = with(density) { 54.dp.toPx() }
    var rawSwipeRightPx by remember { mutableFloatStateOf(0f) }
    val animSwipeRightPx by animateFloatAsState(
        targetValue = rawSwipeRightPx,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium),
        label = "drawer_swipe_right_x"
    )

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

    fun submitSearch() {
        val q = query.trim()
        if (q.isEmpty()) return
        if (filteredApps.size == 1) {
            keyboard?.hide()
            onLaunchApp(filteredApps.first())
            query = ""
        } else if (filteredApps.isEmpty()) {
            keyboard?.hide()
            val vega = vegaHits.firstOrNull()
            val page = settingsHits.firstOrNull()
            val contact = contactHits.firstOrNull()
            when {
                vega != null -> onOpenVegaSettings(vega.category)
                page != null -> SettingsSearch.open(context, page)
                contact != null -> ContactSearch.open(context, contact)
                else -> onWebSearch(q)
            }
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
            .graphicsLayer {
                translationX = animSwipeRightPx
                val dragFactor = (animSwipeRightPx / 260f).coerceIn(0f, 0.25f)
                alpha = 1f - dragFactor
            }
            .pointerInput(swipeBackThresholdPx, touchSlop, searchExpanded, query) {
                if (searchExpanded) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    // Do not intercept right-edge alphabet wave scrubbing
                    if (query.isBlank() && down.position.x > size.width - rightEdgeReservePx) {
                        return@awaitEachGesture
                    }
                    var totalDx = 0f
                    var totalDy = 0f
                    var lastPos = down.position
                    var claimingRight = false
                    var triggered = false

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) {
                            rawSwipeRightPx = 0f
                            break
                        }
                        val delta = change.position - lastPos
                        lastPos = change.position
                        totalDx += delta.x
                        totalDy += delta.y

                        if (!claimingRight) {
                            if (totalDx < -touchSlop || abs(totalDy) > touchSlop * 1.15f) {
                                rawSwipeRightPx = 0f
                                break
                            }
                            if (totalDx > touchSlop && totalDx > abs(totalDy) * 1.25f) {
                                claimingRight = true
                            }
                        }

                        if (claimingRight) {
                            change.consume()
                            rawSwipeRightPx = (totalDx * 0.45f).coerceAtLeast(0f)
                            if (!triggered && totalDx >= swipeBackThresholdPx) {
                                triggered = true
                                rawSwipeRightPx = 0f
                                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                onSwipeBackHome()
                                break
                            }
                        }
                    }
                }
            }
    ) {
        // Top Search Bar appears cleanly at the top when searching or typing (frosted with Glass sheets)
        val glassSearch = rememberSheetGlass()
        AnimatedVisibility(
            visible = searchExpanded,
            enter = fadeIn(tween(150)) + expandVertically(
                spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMedium)
            ),
            exit = fadeOut(tween(110)) + shrinkVertically(tween(130))
        ) {
          MaybeGlass(glassSearch) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (glassSearch) Color.Transparent else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.94f),
                    contentColor = if (glassSearch) Glass.Ink else MaterialTheme.colorScheme.onSurface,
                    tonalElevation = if (glassSearch) 0.dp else 6.dp,
                    shadowElevation = if (glassSearch) 0.dp else 8.dp,
                    border = if (glassSearch) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (glassSearch) Modifier.glassPanel(RoundedCornerShape(999.dp)) else Modifier)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                if (focusSearchOnOpen) {
                                    keyboard?.hide()
                                    onClose()
                                } else {
                                    query = ""
                                    keyboard?.hide()
                                    searchExpanded = false
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Close search",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                            keyboardActions = KeyboardActions(onGo = { submitSearch() }),
                            modifier = Modifier
                                .weight(1f)
                                .focusRequester(focusRequester),
                            decorationBox = { innerTextField ->
                                Box(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    if (query.isEmpty()) {
                                        Text(
                                            text = "Search apps, math, or web…",
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                                        )
                                    }
                                    innerTextField()
                                }
                            }
                        )

                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            IconButton(onClick = { settings.setShowDrawerIcons(!showIcons) }) {
                                Icon(
                                    imageVector = if (showIcons) Icons.Rounded.Apps else Icons.Rounded.TextFields,
                                    contentDescription = "Toggle icons",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // Quick Calculator result right below top search bar
                AnimatedVisibility(
                    visible = calcResult != null,
                    enter = fadeIn(tween(120)) + expandVertically(tween(120)),
                    exit = fadeOut(tween(100)) + shrinkVertically(tween(100))
                ) {
                    calcResult?.let { value ->
                        Surface(
                            onClick = {
                                val cm = context.getSystemService(ClipboardManager::class.java)
                                cm.setPrimaryClip(ClipData.newPlainText("Result", value))
                                Toast.makeText(context, "Copied $value", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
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
            }
                  }
}

        // Main App List + Curved Wave + Bottom-Right Floating Search Circle
        var listBoxHeightPx by remember { androidx.compose.runtime.mutableIntStateOf(0) }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .onSizeChanged { listBoxHeightPx = it.height }
        ) {
            if (filteredApps.isEmpty() && query.isNotBlank() && !hasExtraHits) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 28.dp),
                    verticalArrangement = Arrangement.Top,
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = if (calcResult != null) "Result shown above" else "No matching app",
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
                val isolatedWaveActive = query.isBlank() && activeLetter != null
                val activeBucketApps = remember(visibleApps, activeLetter) {
                    val letter = activeLetter ?: return@remember emptyList()
                    visibleApps.filter { AppFilter.indexBucketFor(it.displayLabel) == letter }
                }

                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(
                        start = 24.dp,
                        end = if (query.isBlank()) alphabetWaveGutter() else 24.dp,
                        top = if (searchExpanded) 4.dp else 14.dp,
                        bottom = if (searchExpanded) 24.dp else 128.dp
                    ),
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = if (isolatedWaveActive) 0f else 1f }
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
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = if (isActiveHeader) FontWeight.Bold else FontWeight.SemiBold
                                ),
                                color = if (isActiveHeader) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
                                },
                                modifier = Modifier
                                    .padding(
                                        start = 6.dp,
                                        top = if (index == 0) 4.dp else 14.dp,
                                        bottom = 4.dp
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
                            iconThemeStyle = iconThemeStyle,
                            iconShape = iconShape,
                            iconSizeDp = iconSizeDp,
                            fontSizeSp = 19f * drawerFontScale,
                            isNew = markNewApps && app.isRecentlyInstalled(nowMs),
                            onClick = {
                                keyboard?.hide()
                                onLaunchApp(app)
                            },
                            onLongPress = { anchorY -> onAppLongPress(app, anchorY) }
                        )
                    }

                    if (query.isNotBlank() && vegaHits.isNotEmpty()) {
                        item(key = "hdr_vega") { SearchSectionHeader("Vega settings") }
                        items(vegaHits, key = { "vega_${it.title}" }) { hit ->
                            SearchExtraRow(
                                icon = Icons.Rounded.Tune,
                                label = hit.title,
                                fontSizeSp = 17f * drawerFontScale,
                                onClick = {
                                    keyboard?.hide()
                                    onOpenVegaSettings(hit.category)
                                    query = ""
                                }
                            )
                        }
                    }
                    if (query.isNotBlank() && settingsHits.isNotEmpty()) {
                        item(key = "hdr_settings") { SearchSectionHeader("Phone settings") }
                        items(settingsHits, key = { "set_${it.title}" }) { page ->
                            SearchExtraRow(
                                icon = Icons.Rounded.Settings,
                                label = page.title,
                                fontSizeSp = 17f * drawerFontScale,
                                onClick = {
                                    keyboard?.hide()
                                    SettingsSearch.open(context, page)
                                    query = ""
                                }
                            )
                        }
                    }
                    if (query.isNotBlank() && contactHits.isNotEmpty()) {
                        item(key = "hdr_contacts") { SearchSectionHeader("Contacts") }
                        items(contactHits, key = { "con_${it.id}" }) { hit ->
                            SearchExtraRow(
                                icon = Icons.Rounded.Person,
                                label = hit.name,
                                fontSizeSp = 17f * drawerFontScale,
                                onClick = {
                                    keyboard?.hide()
                                    ContactSearch.open(context, hit)
                                    query = ""
                                }
                            )
                        }
                    }
                    // "Search the web" is always the last result
                    if (query.isNotBlank()) {
                        item(key = "web_search") {
                            SearchExtraRow(
                                icon = Icons.Rounded.Public,
                                label = "Search web for \"${query.trim()}\"",
                                fontSizeSp = 15f * drawerFontScale,
                                onClick = {
                                    keyboard?.hide()
                                    onWebSearch(query.trim())
                                    query = ""
                                }
                            )
                        }
                    }
                }

                // Clean focused single-letter list while scrubbing A-Z wave
                androidx.compose.animation.AnimatedVisibility(
                    visible = isolatedWaveActive,
                    enter = fadeIn(tween(90)),
                    exit = fadeOut(tween(110)),
                    modifier = Modifier.fillMaxSize()
                ) {
                    val letter = activeLetter
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 28.dp, end = 16.dp + alphabetWaveGutter(), top = 16.dp, bottom = 32.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (letter != null) {
                                Text(
                                    text = letter.toString(),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(start = 6.dp, bottom = 10.dp)
                                )
                            }
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 460.dp)
                            ) {
                                itemsIndexed(
                                    items = activeBucketApps,
                                    key = { _, app -> "wave_${app.componentKey}" }
                                ) { _, app ->
                                    val unread = if (showBadges) (unreadCounts[app.packageName] ?: 0) else 0
                                    DrawerAppRow(
                                        app = app,
                                        unreadCount = unread,
                                        isHighlighted = false,
                                        showIcon = showIcons,
                                        iconLoader = iconLoader,
                                        iconPackPackage = iconPackPackage,
                                        monochromeTint = monochromeAppIcons,
                                        iconThemeStyle = iconThemeStyle,
                                        iconShape = iconShape,
                                        iconSizeDp = iconSizeDp,
                                        fontSizeSp = 20f * drawerFontScale,
                                        isNew = markNewApps && app.isRecentlyInstalled(nowMs),
                                        onClick = {},
                                        onLongPress = {}
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Subtle top-right Icons/Text quick switch when search bar is collapsed
            if (query.isBlank() && !searchExpanded && activeLetter == null) {
                Surface(
                    onClick = { settings.setShowDrawerIcons(!showIcons) },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.45f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 8.dp, end = alphabetWaveGutter())
                ) {
                    Box(
                        modifier = Modifier.size(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (showIcons) Icons.Rounded.Apps else Icons.Rounded.TextFields,
                            contentDescription = if (showIcons) "Switch to text-only" else "Show app icons",
                            tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.74f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Curved wave A-Z scroller (stops cleanly above bigger bottom-right floating circle)
            if (query.isBlank() && visibleApps.isNotEmpty()) {
                AlphabetWave(
                    letters = availableLetters,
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
                    // Same spot as on Home: the rail ends ALPHABET_WAVE_BOTTOM_GAP above the bottom
                    topOffset = with(LocalDensity.current) {
                        (listBoxHeightPx.toDp() - ALPHABET_WAVE_BOTTOM_GAP - alphabetWaveRailHeight())
                            .coerceAtLeast(12.dp)
                    }
                )
            }

            // Bigger floating circular Search button at bottom-right when collapsed
            androidx.compose.animation.AnimatedVisibility(
                visible = !searchExpanded && activeLetter == null,
                enter = fadeIn(tween(150)) + scaleIn(tween(150), initialScale = 0.8f),
                exit = fadeOut(tween(100)) + scaleOut(tween(100), targetScale = 0.8f),
                modifier = Modifier.align(Alignment.BottomEnd)
            ) {
                val fabContainer = when (homeButtonStyle) {
                    HomeButtonStyle.ACCENT_FILLED -> MaterialTheme.colorScheme.primary
                    HomeButtonStyle.TONAL -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.94f)
                    HomeButtonStyle.SURFACE_GLASS -> GlassButton.container
                    HomeButtonStyle.OUTLINED -> MaterialTheme.colorScheme.background.copy(alpha = 0.35f)
                    HomeButtonStyle.ICON_ONLY -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f)
                }
                val fabContent = when (homeButtonStyle) {
                    HomeButtonStyle.ACCENT_FILLED -> MaterialTheme.colorScheme.onPrimary
                    HomeButtonStyle.TONAL -> MaterialTheme.colorScheme.onPrimaryContainer
                    HomeButtonStyle.SURFACE_GLASS -> GlassButton.content
                    else -> MaterialTheme.colorScheme.primary
                }
                val fabBorder = when (homeButtonStyle) {
                    HomeButtonStyle.OUTLINED -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.78f))
                    HomeButtonStyle.SURFACE_GLASS -> BorderStroke(1.dp, GlassButton.border)
                    else -> null
                }

                Surface(
                    onClick = { searchExpanded = true },
                    shape = CircleShape,
                    color = fabContainer,
                    border = fabBorder,
                    shadowElevation = 6.dp,
                    tonalElevation = if (homeButtonStyle == HomeButtonStyle.SURFACE_GLASS) 0.dp else 4.dp,
                    modifier = Modifier.padding(end = 24.dp, bottom = 52.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .then(if (homeButtonStyle == HomeButtonStyle.SURFACE_GLASS) Modifier.glassButtonFill() else Modifier),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search apps",
                            tint = fabContent,
                            modifier = Modifier.size(26.dp)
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
    iconThemeStyle: IconThemeStyle = IconThemeStyle.ORIGINAL,
    iconShape: IconShape = IconShape.DEFAULT,
    iconSizeDp: Int = 28,
    fontSizeSp: Float,
    isNew: Boolean = false,
    onClick: () -> Unit,
    onLongPress: (Float?) -> Unit
) {
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    var rowCenterY by remember { mutableFloatStateOf(-1f) }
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
            .onGloballyPositioned { coords ->
                rowCenterY = coords.boundsInWindow().center.y
            }
            .launchOrigin(app.componentKey)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(10.dp))
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = {
                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                    onLongPress(rowCenterY.takeIf { it >= 0f })
                }
            )
            .padding(vertical = 10.dp, horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showIcon) {
            LazyAppIcon(
                app = app,
                iconLoader = iconLoader,
                packPackage = iconPackPackage,
                size = iconSizeDp.dp,
                monochromeTint = monochromeTint,
                iconThemeStyle = iconThemeStyle,
                iconShape = iconShape
            )
            Spacer(Modifier.width(14.dp))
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
        if (isNew) {
            // Recently installed (2 days): a small dot in the tertiary colour, so it reads
            // differently from the primary-coloured unread dot
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.tertiary)
            )
        }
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
private fun SearchSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 6.dp, top = 16.dp, bottom = 4.dp)
    )
}

@Composable
private fun SearchExtraRow(
    icon: ImageVector,
    label: String,
    fontSizeSp: Float,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(Modifier.width(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = fontSizeSp.sp, fontWeight = FontWeight.Normal),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
