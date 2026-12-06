package com.quicklauncher.app.ui

import android.appwidget.AppWidgetProviderInfo
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.quicklauncher.app.core.AppRepository
import com.quicklauncher.app.core.IconLoader
import com.quicklauncher.app.data.AppEntry
import com.quicklauncher.app.data.AppShortcutItem
import com.quicklauncher.app.data.FolderIconGlyph
import com.quicklauncher.app.data.FolderShortcutRef
import com.quicklauncher.app.data.GestureActionType
import com.quicklauncher.app.data.GestureBinding
import com.quicklauncher.app.data.GestureTrigger
import com.quicklauncher.app.data.HomeButtonIcon
import com.quicklauncher.app.data.HomeButtonStyle
import com.quicklauncher.app.data.HomeFolder
import com.quicklauncher.app.data.IconShape
import com.quicklauncher.app.data.IconThemeStyle
import com.quicklauncher.app.data.SettingsStore
import com.quicklauncher.app.data.WidgetEntry
import com.quicklauncher.app.widget.AppWidgetHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

internal fun folderGlyphVector(glyph: FolderIconGlyph): ImageVector = when (glyph) {
    FolderIconGlyph.FOLDER -> Icons.Rounded.Folder
    FolderIconGlyph.STAR -> Icons.Rounded.Star
    FolderIconGlyph.WORK -> Icons.Rounded.Work
    FolderIconGlyph.HEART -> Icons.Rounded.Favorite
    FolderIconGlyph.CHAT -> Icons.Rounded.Forum
    FolderIconGlyph.MUSIC -> Icons.Rounded.MusicNote
    FolderIconGlyph.GAME -> Icons.Rounded.SportsEsports
    FolderIconGlyph.SHOP -> Icons.Rounded.ShoppingBag
    FolderIconGlyph.CAMERA -> Icons.Rounded.PhotoCamera
    FolderIconGlyph.BOOK -> Icons.Rounded.MenuBook
    FolderIconGlyph.TOOLS -> Icons.Rounded.Build
    FolderIconGlyph.SHIELD -> Icons.Rounded.Security
    FolderIconGlyph.BOLT -> Icons.Rounded.Bolt
    FolderIconGlyph.SPARKLE -> Icons.Rounded.AutoAwesome
    FolderIconGlyph.TRAVEL -> Icons.Rounded.Flight
    FolderIconGlyph.FINANCE -> Icons.Rounded.AccountBalanceWallet
}

/**
 * Animated floating Home Customize Menu triggered by long-pressing empty space on Home.
 */
@Composable
fun HomeQuickMenuDialog(
    onDismiss: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenLook: () -> Unit,
    onOpenFeatures: () -> Unit,
    onAddWidget: () -> Unit,
    onCreateFolder: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val anim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        anim.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium))
    }

    fun closeThen(action: (() -> Unit)? = null) {
        scope.launch {
            anim.animateTo(0f, tween(110))
            onDismiss()
            action?.invoke()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.44f * anim.value))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { closeThen() }
            )
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 8.dp,
            shadowElevation = 16.dp,
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    val s = 0.86f + 0.14f * anim.value
                    scaleX = s
                    scaleY = s
                    alpha = anim.value.coerceIn(0f, 1f)
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Vega Home",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                )
                Spacer(Modifier.height(10.dp))

                QuickMenuTile(
                    icon = Icons.Rounded.Widgets,
                    title = "Add Android widget",
                    subtitle = "Place a widget in the open space above or below apps",
                    onClick = { closeThen(onAddWidget) }
                )
                QuickMenuTile(
                    icon = Icons.Rounded.CreateNewFolder,
                    title = "Create Home folder",
                    subtitle = "Group multiple apps or app shortcuts on Home",
                    onClick = { closeThen(onCreateFolder) }
                )
                QuickMenuTile(
                    icon = Icons.Rounded.Palette,
                    title = "Theme, Icon packs & Shapes",
                    subtitle = "Customize colors, shapes, sizes, and floating button",
                    onClick = { closeThen(onOpenLook) }
                )
                QuickMenuTile(
                    icon = Icons.Rounded.AutoAwesome,
                    title = "Clock, Weather & Extra stats",
                    subtitle = "Clock position, battery %, daily steps & notifications",
                    onClick = { closeThen(onOpenFeatures) }
                )
                QuickMenuTile(
                    icon = Icons.Rounded.Settings,
                    title = "All settings",
                    subtitle = "Open full categorized settings hub",
                    onClick = { closeThen(onOpenSettings) }
                )
            }
        }
    }
}

@Composable
private fun QuickMenuTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
            modifier = Modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Quick customization sheet opened immediately on long-pressing the Home floating circle button.
 */
@Composable
fun HomeButtonCustomizeSheet(
    settings: SettingsStore,
    allApps: List<AppEntry>,
    onDismiss: () -> Unit,
    onOpenGestureSettings: () -> Unit
) {
    val homeButtonStyle by settings.homeButtonStyle.collectAsState()
    val homeButtonIcon by settings.homeButtonIcon.collectAsState()
    val gestures by settings.gestures.collectAsState()

    var editingTrigger by remember { mutableStateOf<GestureTrigger?>(null) }
    var pickingAppForTrigger by remember { mutableStateOf<GestureTrigger?>(null) }

    val scope = rememberCoroutineScope()
    val anim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        anim.animateTo(1f, spring(dampingRatio = 0.74f, stiffness = Spring.StiffnessMedium))
    }

    fun closeThen(after: (() -> Unit)? = null) {
        scope.launch {
            anim.animateTo(0f, tween(110))
            onDismiss()
            after?.invoke()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f * anim.value))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { closeThen() }
            )
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 8.dp,
            shadowElevation = 16.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 28.dp)
                .graphicsLayer {
                    val s = 0.88f + 0.12f * anim.value
                    scaleX = s
                    scaleY = s
                    alpha = anim.value.coerceIn(0f, 1f)
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Customize Floating Button",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    IconButton(onClick = { closeThen() }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", modifier = Modifier.size(18.dp))
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text("Theme", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HomeButtonStyle.entries.forEach { style ->
                        FilterChip(
                            selected = style == homeButtonStyle,
                            onClick = { settings.setHomeButtonStyle(style) },
                            label = { Text(style.label) }
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Text("Icon", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HomeButtonIcon.entries.forEach { icon ->
                        FilterChip(
                            selected = icon == homeButtonIcon,
                            onClick = { settings.setHomeButtonIcon(icon) },
                            label = { Text(icon.label) }
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text("Actions", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(4.dp))
                GestureTrigger.entries.filter { it.isHomeButton }.forEach { trigger ->
                    val binding = gestures[trigger] ?: GestureBinding(GestureActionType.NONE)
                    val summary = if (binding.action == GestureActionType.LAUNCH_APP) {
                        val name = allApps.firstOrNull { it.componentKey == binding.appKey }?.displayLabel ?: "Choose app"
                        "Launch $name"
                    } else {
                        binding.action.label
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { editingTrigger = trigger }
                            .padding(horizontal = 6.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(trigger.label, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = { closeThen(onOpenGestureSettings) }) {
                        Icon(Icons.Rounded.TouchApp, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("All gesture settings")
                    }
                }
            }
        }
    }

    editingTrigger?.let { trigger ->
        AlertDialog(
            onDismissRequest = { editingTrigger = null },
            title = { Text(trigger.label) },
            text = {
                Column {
                    GestureActionType.entries.forEach { actionType ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (actionType == GestureActionType.LAUNCH_APP) {
                                        editingTrigger = null
                                        pickingAppForTrigger = trigger
                                    } else {
                                        settings.setGesture(trigger, GestureBinding(actionType))
                                        editingTrigger = null
                                    }
                                }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(actionType.label)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { editingTrigger = null }) { Text("Cancel") }
            }
        )
    }

    pickingAppForTrigger?.let { trigger ->
        var q by remember { mutableStateOf("") }
        val filtered = remember(allApps, q) {
            if (q.isBlank()) allApps else allApps.filter { it.displayLabel.contains(q, ignoreCase = true) }
        }
        AlertDialog(
            onDismissRequest = { pickingAppForTrigger = null },
            title = { Text("Pick app for ${trigger.label}") },
            text = {
                Column {
                    OutlinedTextField(
                        value = q,
                        onValueChange = { q = it },
                        singleLine = true,
                        placeholder = { Text("Search apps…") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                        items(filtered, key = { it.componentKey }) { app ->
                            Text(
                                text = app.displayLabel,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        settings.setGesture(trigger, GestureBinding(GestureActionType.LAUNCH_APP, app.componentKey))
                                        pickingAppForTrigger = null
                                    }
                                    .padding(vertical = 10.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pickingAppForTrigger = null }) { Text("Cancel") }
            }
        )
    }
}

/**
 * Animated pop-up card displaying a HomeFolder's pinned apps and app shortcuts.
 */
@Composable
fun FolderPopupDialog(
    folder: HomeFolder,
    allApps: List<AppEntry>,
    anchorWindowY: Float? = null,
    iconLoader: IconLoader,
    iconPackPackage: String,
    iconShape: IconShape,
    monochromeTint: Boolean,
    iconThemeStyle: IconThemeStyle = IconThemeStyle.ORIGINAL,
    unreadPackages: Map<String, Int>,
    onDismiss: () -> Unit,
    onLaunchApp: (AppEntry) -> Unit,
    onLaunchShortcut: (AppShortcutItem) -> Unit,
    onUpdateFolder: (HomeFolder) -> Unit = {},
    onEditFolder: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val anim = remember { Animatable(0f) }
    LaunchedEffect(folder.id) {
        anim.animateTo(1f, spring(dampingRatio = 0.74f, stiffness = Spring.StiffnessMedium))
    }

    fun closeThen(after: (() -> Unit)? = null) {
        scope.launch {
            anim.animateTo(0f, tween(110))
            onDismiss()
            after?.invoke()
        }
    }

    val byKey = remember(allApps) { allApps.associateBy { it.componentKey } }
    val folderApps = remember(folder.appKeys, byKey) {
        folder.appKeys.mapNotNull { byKey[it] }
    }
    val palette = rememberIconBadgePalette(iconThemeStyle, monochromeTint)
    val badgeShape = iconShapeToComposeShape(iconShape)

    var containerTopY by remember { mutableFloatStateOf(0f) }
    var containerHeightPx by remember { mutableIntStateOf(0) }
    var cardHeightPx by remember { mutableIntStateOf(0) }

    val marginPx = with(density) { 18.dp.toPx() }
    val gapPx = with(density) { 12.dp.toPx() }
    val openAboveAnchor = if (anchorWindowY != null && containerHeightPx > 0) {
        (anchorWindowY - containerTopY) > containerHeightPx * 0.48f
    } else true

    val targetOffsetY = if (anchorWindowY != null && containerHeightPx > 0 && cardHeightPx > 0) {
        val localY = (anchorWindowY - containerTopY).coerceIn(0f, containerHeightPx.toFloat())
        val raw = if (openAboveAnchor) {
            localY - cardHeightPx - gapPx
        } else {
            localY + gapPx
        }
        raw.coerceIn(
            marginPx,
            (containerHeightPx - cardHeightPx - marginPx).coerceAtLeast(marginPx)
        )
    } else if (containerHeightPx > 0 && cardHeightPx > 0) {
        // Default toward bottom-center for comfortable one-handed thumb reach
        (containerHeightPx - cardHeightPx - marginPx * 2f).coerceAtLeast(marginPx)
    } else {
        0f
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.46f * anim.value))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { closeThen() }
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .onGloballyPositioned { coords ->
                containerTopY = coords.positionInWindow().y
                containerHeightPx = coords.size.height
            }
            .padding(horizontal = 20.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 8.dp,
            shadowElevation = 18.dp,
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(0, targetOffsetY.roundToInt()) }
                .onSizeChanged { cardHeightPx = it.height }
                .graphicsLayer {
                    val p = anim.value.coerceIn(0f, 1.08f)
                    val s = 0.86f + 0.14f * p
                    scaleX = s
                    scaleY = s
                    alpha = anim.value.coerceIn(0f, 1f)
                    transformOrigin = if (openAboveAnchor) TransformOrigin(0.5f, 1f) else TransformOrigin(0.5f, 0f)
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LazyFolderIcon(
                        folder = folder,
                        iconLoader = iconLoader,
                        packPackage = iconPackPackage,
                        size = 30.dp,
                        monochromeTint = monochromeTint,
                        iconThemeStyle = iconThemeStyle,
                        iconShape = iconShape
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = folder.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    IconButton(
                        onClick = { onUpdateFolder(folder.copy(useGrid = !folder.useGrid)) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (folder.useGrid) Icons.Rounded.ViewAgenda else Icons.Rounded.GridView,
                            contentDescription = if (folder.useGrid) "Switch to list" else "Switch to grid",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = { onUpdateFolder(folder.copy(hideLabels = !folder.hideLabels)) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VisibilityOff,
                            contentDescription = if (folder.hideLabels) "Show labels" else "Hide labels",
                            tint = if (folder.hideLabels) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    IconButton(
                        onClick = { closeThen(onEditFolder) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit folder",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                if (folderApps.isEmpty() && folder.shortcuts.isEmpty()) {
                    Text(
                        text = "Empty folder — tap pencil to add apps or shortcuts.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { closeThen(onEditFolder) }
                            .padding(vertical = 12.dp, horizontal = 4.dp)
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .heightIn(max = 360.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        if (folder.useGrid && folderApps.isNotEmpty()) {
                            val cols = folder.gridColumns.coerceIn(2, 5)
                            val chunked = folderApps.chunked(cols)
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                chunked.forEach { rowApps ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        rowApps.forEach { app ->
                                            val unread = unreadPackages[app.packageName] ?: 0
                                            Column(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .clickable { closeThen { onLaunchApp(app) } }
                                                    .padding(vertical = 8.dp, horizontal = 4.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Box {
                                                    LazyAppIcon(
                                                        app = app,
                                                        iconLoader = iconLoader,
                                                        packPackage = iconPackPackage,
                                                        size = 42.dp,
                                                        monochromeTint = monochromeTint,
                                                        iconThemeStyle = iconThemeStyle,
                                                        iconShape = iconShape
                                                    )
                                                    if (unread > 0) {
                                                        Box(
                                                            modifier = Modifier
                                                                .align(Alignment.TopEnd)
                                                                .size(8.dp)
                                                                .clip(CircleShape)
                                                                .background(MaterialTheme.colorScheme.primary)
                                                        )
                                                    }
                                                }
                                                if (!folder.hideLabels) {
                                                    Spacer(Modifier.height(5.dp))
                                                    Text(
                                                        text = app.displayLabel,
                                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                                        textAlign = TextAlign.Center,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                        repeat(cols - rowApps.size) {
                                            Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        } else if (folderApps.isNotEmpty()) {
                            if (folder.hideLabels) {
                                // Icon-only wrapped strip in list mode when labels hidden
                                val chunked = folderApps.chunked(5)
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    chunked.forEach { rowApps ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            rowApps.forEach { app ->
                                                val unread = unreadPackages[app.packageName] ?: 0
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .clickable { closeThen { onLaunchApp(app) } }
                                                        .padding(6.dp)
                                                ) {
                                                    LazyAppIcon(
                                                        app = app,
                                                        iconLoader = iconLoader,
                                                        packPackage = iconPackPackage,
                                                        size = 38.dp,
                                                        monochromeTint = monochromeTint,
                                                        iconThemeStyle = iconThemeStyle,
                                                        iconShape = iconShape
                                                    )
                                                    if (unread > 0) {
                                                        Box(
                                                            modifier = Modifier
                                                                .align(Alignment.TopEnd)
                                                                .size(7.dp)
                                                                .clip(CircleShape)
                                                                .background(MaterialTheme.colorScheme.primary)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            } else {
                                folderApps.forEach { app ->
                                    val unread = unreadPackages[app.packageName] ?: 0
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { closeThen { onLaunchApp(app) } }
                                            .padding(horizontal = 6.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        LazyAppIcon(
                                            app = app,
                                            iconLoader = iconLoader,
                                            packPackage = iconPackPackage,
                                            size = 30.dp,
                                            monochromeTint = monochromeTint,
                                            iconThemeStyle = iconThemeStyle,
                                            iconShape = iconShape
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Text(
                                            text = app.displayLabel,
                                            style = MaterialTheme.typography.bodyLarge,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (unread > 0) {
                                            Box(
                                                modifier = Modifier
                                                    .size(7.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.primary)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (folder.shortcuts.isNotEmpty() && folderApps.isNotEmpty()) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }

                        folder.shortcuts.forEach { sc ->
                            val pkgLabel = allApps.firstOrNull { it.packageName == sc.packageName }?.displayLabel
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        closeThen {
                                            onLaunchShortcut(
                                                AppShortcutItem(
                                                    id = sc.shortcutId,
                                                    packageName = sc.packageName,
                                                    label = sc.label,
                                                    userSerialNumber = sc.userSerialNumber
                                                )
                                            )
                                        }
                                    }
                                    .padding(horizontal = 6.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = badgeShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Bolt,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = sc.label,
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (!pkgLabel.isNullOrBlank()) {
                                        Text(
                                            text = pkgLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Compact bottom-anchored sheet to create or edit a Home folder (layout, columns, labels, apps, shortcuts).
 */
@Composable
fun FolderEditorDialog(
    initialFolder: HomeFolder?,
    allApps: List<AppEntry>,
    appRepository: AppRepository,
    iconLoader: IconLoader? = null,
    iconPackPackage: String = "",
    iconShape: IconShape = IconShape.DEFAULT,
    monochromeTint: Boolean = false,
    iconThemeStyle: IconThemeStyle = IconThemeStyle.ORIGINAL,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        appKeys: List<String>,
        shortcuts: List<FolderShortcutRef>,
        useGrid: Boolean,
        gridColumns: Int,
        hideLabels: Boolean,
        iconGlyph: FolderIconGlyph,
        iconPackDrawable: String
    ) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var name by remember(initialFolder?.id) { mutableStateOf(initialFolder?.name ?: "") }
    var selectedKeys by remember(initialFolder?.id) {
        mutableStateOf(initialFolder?.appKeys?.toSet() ?: emptySet())
    }
    var selectedShortcuts by remember(initialFolder?.id) {
        mutableStateOf(initialFolder?.shortcuts ?: emptyList())
    }
    var useGrid by remember(initialFolder?.id) { mutableStateOf(initialFolder?.useGrid ?: false) }
    var gridColumns by remember(initialFolder?.id) { mutableIntStateOf(initialFolder?.gridColumns ?: 3) }
    var hideLabels by remember(initialFolder?.id) { mutableStateOf(initialFolder?.hideLabels ?: false) }
    var iconGlyph by remember(initialFolder?.id) {
        mutableStateOf(initialFolder?.iconGlyph ?: FolderIconGlyph.FOLDER)
    }
    var iconPackDrawable by remember(initialFolder?.id) {
        mutableStateOf(initialFolder?.iconPackDrawable ?: "")
    }

    var appFilter by remember { mutableStateOf("") }
    var shortcutAppPickerOpen by remember { mutableStateOf(false) }
    var shortcutSourceApp by remember { mutableStateOf<AppEntry?>(null) }
    var packIconPickerOpen by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val anim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        anim.animateTo(1f, spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium))
    }

    fun closeThen(after: (() -> Unit)? = null) {
        scope.launch {
            anim.animateTo(0f, tween(110))
            onDismiss()
            after?.invoke()
        }
    }

    val filteredApps = remember(allApps, appFilter, selectedKeys) {
        val base = if (appFilter.isBlank()) allApps else allApps.filter {
            it.displayLabel.contains(appFilter, ignoreCase = true)
        }
        // Keep checked apps pinned at top so editing is effortless
        base.sortedByDescending { selectedKeys.contains(it.componentKey) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.46f * anim.value))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { closeThen() }
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 8.dp,
            shadowElevation = 18.dp,
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    translationY = (1f - anim.value) * 60f
                    alpha = anim.value.coerceIn(0f, 1f)
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Compact top bar with Delete & Save pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (initialFolder == null) "New folder" else "Edit folder",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        modifier = Modifier.weight(1f)
                    )
                    if (onDelete != null) {
                        IconButton(
                            onClick = { closeThen(onDelete) },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete folder",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(6.dp))
                    Surface(
                        onClick = {
                            val cleanName = name.trim().ifEmpty { "Folder" }
                            val keys = selectedKeys.toList()
                            val scs = selectedShortcuts
                            val g = useGrid
                            val cols = gridColumns
                            val hl = hideLabels
                            val glyph = iconGlyph
                            val packDrawable = iconPackDrawable
                            scope.launch {
                                anim.animateTo(0f, tween(110))
                                onSave(cleanName, keys, scs, g, cols, hl, glyph, packDrawable)
                            }
                        },
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Text(
                            text = "Save",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    placeholder = { Text("Folder name (e.g. Work, Social)") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(8.dp))

                // Compact folder icon selector strip: Icon Pack option (when active) + 16 fixed glyphs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (iconPackPackage.isNotBlank() && iconLoader != null) {
                        val packSelected = iconPackDrawable.isNotBlank()
                        Surface(
                            onClick = { packIconPickerOpen = true },
                            shape = RoundedCornerShape(999.dp),
                            color = if (packSelected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.72f)
                            },
                            border = if (packSelected) {
                                BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary)
                            } else null
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (packSelected) {
                                    LazyPackDrawableIcon(
                                        drawableName = iconPackDrawable,
                                        iconLoader = iconLoader,
                                        packPackage = iconPackPackage,
                                        size = 20.dp,
                                        monochromeTint = monochromeTint,
                                        iconThemeStyle = iconThemeStyle,
                                        iconShape = iconShape
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Palette,
                                        contentDescription = "Choose from icon pack",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = if (packSelected) "Pack icon" else "From pack",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (packSelected) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            }
                        }
                    }

                    FolderIconGlyph.entries.forEach { glyph ->
                        val selected = glyph == iconGlyph && iconPackDrawable.isBlank()
                        Surface(
                            onClick = {
                                iconGlyph = glyph
                                iconPackDrawable = ""
                            },
                            shape = iconShapeToComposeShape(iconShape),
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.72f)
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = folderGlyphVector(glyph),
                                    contentDescription = glyph.label,
                                    tint = if (selected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))

                // Single compact row for List/Grid, Columns, Hide names, and + Shortcut
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = !useGrid,
                        onClick = { useGrid = false },
                        leadingIcon = { Icon(Icons.Rounded.ViewAgenda, null, modifier = Modifier.size(15.dp)) },
                        label = { Text("List") }
                    )
                    FilterChip(
                        selected = useGrid,
                        onClick = { useGrid = true },
                        leadingIcon = { Icon(Icons.Rounded.GridView, null, modifier = Modifier.size(15.dp)) },
                        label = { Text("Grid") }
                    )
                    if (useGrid) {
                        (2..5).forEach { col ->
                            FilterChip(
                                selected = gridColumns == col,
                                onClick = { gridColumns = col },
                                label = { Text("${col}×") }
                            )
                        }
                    }
                    FilterChip(
                        selected = hideLabels,
                        onClick = { hideLabels = !hideLabels },
                        leadingIcon = { Icon(Icons.Rounded.VisibilityOff, null, modifier = Modifier.size(15.dp)) },
                        label = { Text("Hide names") }
                    )
                    FilterChip(
                        selected = selectedShortcuts.isNotEmpty(),
                        onClick = { shortcutAppPickerOpen = true },
                        leadingIcon = { Icon(Icons.Rounded.Bolt, null, modifier = Modifier.size(15.dp)) },
                        label = {
                            Text(if (selectedShortcuts.isEmpty()) "+ Shortcut" else "Shortcuts (${selectedShortcuts.size})")
                        }
                    )
                }

                if (selectedShortcuts.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        selectedShortcuts.forEach { sc ->
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(start = 10.dp, end = 6.dp, top = 4.dp, bottom = 4.dp)
                                ) {
                                    Text(
                                        text = sc.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = "Remove shortcut",
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clickable { selectedShortcuts = selectedShortcuts - sc }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = appFilter,
                    onValueChange = { appFilter = it },
                    singleLine = true,
                    placeholder = { Text("Search apps (${selectedKeys.size} selected)…") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(6.dp))

                LazyColumn(modifier = Modifier.heightIn(max = 220.dp)) {
                    items(filteredApps, key = { it.componentKey }) { app ->
                        val checked = selectedKeys.contains(app.componentKey)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    selectedKeys = if (checked) {
                                        selectedKeys - app.componentKey
                                    } else {
                                        selectedKeys + app.componentKey
                                    }
                                }
                                .padding(vertical = 4.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { nowChecked ->
                                    selectedKeys = if (nowChecked) {
                                        selectedKeys + app.componentKey
                                    } else {
                                        selectedKeys - app.componentKey
                                    }
                                }
                            )
                            if (iconLoader != null) {
                                LazyAppIcon(
                                    app = app,
                                    iconLoader = iconLoader,
                                    packPackage = iconPackPackage,
                                    size = 24.dp,
                                    monochromeTint = monochromeTint,
                                    iconThemeStyle = iconThemeStyle,
                                    iconShape = iconShape
                                )
                                Spacer(Modifier.width(10.dp))
                            }
                            Text(
                                text = app.displayLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }

    if (shortcutAppPickerOpen) {
        var q by remember { mutableStateOf("") }
        val filtered = remember(allApps, q) {
            if (q.isBlank()) allApps else allApps.filter { it.displayLabel.contains(q, ignoreCase = true) }
        }
        AlertDialog(
            onDismissRequest = { shortcutAppPickerOpen = false },
            title = { Text("Pick app for shortcuts") },
            text = {
                Column {
                    OutlinedTextField(
                        value = q,
                        onValueChange = { q = it },
                        singleLine = true,
                        placeholder = { Text("Search apps…") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(modifier = Modifier.heightIn(max = 280.dp)) {
                        items(filtered, key = { it.componentKey }) { app ->
                            Text(
                                text = app.displayLabel,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        shortcutAppPickerOpen = false
                                        shortcutSourceApp = app
                                    }
                                    .padding(vertical = 10.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { shortcutAppPickerOpen = false }) { Text("Cancel") }
            }
        )
    }

    shortcutSourceApp?.let { sourceApp ->
        var loadedShortcuts by remember(sourceApp.componentKey) { mutableStateOf<List<AppShortcutItem>?>(null) }
        LaunchedEffect(sourceApp.componentKey) {
            loadedShortcuts = withContext(Dispatchers.IO) { appRepository.getShortcuts(sourceApp) }
        }
        AlertDialog(
            onDismissRequest = { shortcutSourceApp = null },
            title = { Text("${sourceApp.displayLabel} shortcuts") },
            text = {
                val list = loadedShortcuts
                when {
                    list == null -> Text("Loading shortcuts…")
                    list.isEmpty() -> Text("No dynamic shortcuts exposed by ${sourceApp.displayLabel}.")
                    else -> Column {
                        list.forEach { sc ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        val ref = FolderShortcutRef(
                                            packageName = sc.packageName,
                                            shortcutId = sc.id,
                                            label = sc.label,
                                            userSerialNumber = sc.userSerialNumber
                                        )
                                        if (selectedShortcuts.none { it.shortcutId == ref.shortcutId && it.packageName == ref.packageName }) {
                                            selectedShortcuts = selectedShortcuts + ref
                                        }
                                        shortcutSourceApp = null
                                    }
                                    .padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Bolt, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(10.dp))
                                Text(sc.label, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { shortcutSourceApp = null }) { Text("Close") }
            }
        )
    }

    if (packIconPickerOpen && iconLoader != null && iconPackPackage.isNotBlank()) {
        IconPackDrawablePickerDialog(
            packPackage = iconPackPackage,
            iconLoader = iconLoader,
            selectedDrawable = iconPackDrawable,
            iconShape = iconShape,
            monochromeTint = monochromeTint,
            iconThemeStyle = iconThemeStyle,
            onSelect = { drawableName ->
                iconPackDrawable = drawableName
                packIconPickerOpen = false
            },
            onClear = {
                iconPackDrawable = ""
                packIconPickerOpen = false
            },
            onDismiss = { packIconPickerOpen = false }
        )
    }
}

@Composable
private fun IconPackDrawablePickerDialog(
    packPackage: String,
    iconLoader: IconLoader,
    selectedDrawable: String,
    iconShape: IconShape,
    monochromeTint: Boolean,
    iconThemeStyle: IconThemeStyle,
    onSelect: (String) -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var allNames by remember(packPackage) { mutableStateOf<List<String>?>(null) }

    LaunchedEffect(packPackage) {
        allNames = iconLoader.listPackDrawables(packPackage)
    }

    val filtered = remember(allNames, query) {
        val list = allNames.orEmpty()
        val q = query.trim()
        val matching = if (q.isEmpty()) list else list.filter { it.contains(q, ignoreCase = true) }
        matching.take(180)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Choose folder icon from pack") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    placeholder = { Text("Search icons (e.g. folder, star, camera)…") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                when {
                    allNames == null -> {
                        Text(
                            "Loading icon pack drawables…",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 18.dp)
                        )
                    }
                    filtered.isEmpty() -> {
                        Text(
                            "No matching icons in this pack.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 18.dp)
                        )
                    }
                    else -> {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            contentPadding = PaddingValues(4.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 320.dp)
                        ) {
                            gridItems(filtered, key = { it }) { name ->
                                val isSelected = name == selectedDrawable
                                Surface(
                                    onClick = { onSelect(name) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerLow
                                    },
                                    border = if (isSelected) {
                                        BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                                    } else null
                                ) {
                                    Box(
                                        modifier = Modifier.padding(8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        LazyPackDrawableIcon(
                                            drawableName = name,
                                            iconLoader = iconLoader,
                                            packPackage = packPackage,
                                            size = 36.dp,
                                            monochromeTint = monochromeTint,
                                            iconThemeStyle = iconThemeStyle,
                                            iconShape = iconShape
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        dismissButton = {
            if (selectedDrawable.isNotBlank()) {
                TextButton(onClick = onClear) { Text("Use built-in") }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

/**
 * Clean custom in-app Android widget picker grouped by app with preview & dimensions.
 * Replaces system ACTION_APPWIDGET_PICK which is restricted on modern Android/OEM ROMs.
 */
@Composable
fun WidgetPickerSheet(
    widgetHelper: AppWidgetHelper,
    onSelectProvider: (AppWidgetProviderInfo) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val pm = context.packageManager
    val scope = rememberCoroutineScope()
    val anim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        anim.animateTo(1f, spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium))
    }

    fun closeAnimated(after: (() -> Unit)? = null) {
        scope.launch {
            anim.animateTo(0f, tween(110))
            onDismiss()
            after?.invoke()
        }
    }

    var query by remember { mutableStateOf("") }
    var providers by remember { mutableStateOf<List<AppWidgetProviderInfo>?>(null) }

    LaunchedEffect(Unit) {
        providers = withContext(Dispatchers.IO) { widgetHelper.getInstalledProviders() }
    }

    val grouped = remember(providers, query) {
        val list = providers.orEmpty()
        val q = query.trim().lowercase()
        val withNames = list.map { info ->
            val pkg = info.provider?.packageName ?: ""
            val appName = runCatching {
                val ai = pm.getApplicationInfo(pkg, 0)
                pm.getApplicationLabel(ai).toString()
            }.getOrDefault(pkg)
            val widgetName = info.loadLabel(pm) ?: appName
            Triple(appName, widgetName, info)
        }.filter { (appName, widgetName, _) ->
            q.isEmpty() || appName.lowercase().contains(q) || widgetName.lowercase().contains(q)
        }
        withNames.groupBy { it.first }.entries.sortedBy { it.key.lowercase() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.48f * anim.value))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { closeAnimated() }
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 8.dp,
            shadowElevation = 18.dp,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 580.dp)
                .graphicsLayer {
                    translationY = (1f - anim.value) * 70f
                    alpha = anim.value.coerceIn(0f, 1f)
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Widgets,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Add Home Widget",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { closeAnimated() }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }

                Spacer(Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.85f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (query.isEmpty()) {
                                Text(
                                    "Search widgets by app or name…",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
                                )
                            }
                            androidx.compose.foundation.text.BasicTextField(
                                value = query,
                                onValueChange = { query = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                cursorBrush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (query.isNotEmpty()) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickable { query = "" }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                when {
                    providers == null -> {
                        Text(
                            "Loading installed widgets…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 24.dp)
                        )
                    }
                    grouped.isEmpty() -> {
                        Text(
                            "No matching widgets found on device.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 24.dp)
                        )
                    }
                    else -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            grouped.forEach { (appName, items) ->
                                item(key = "hdr_$appName") {
                                    Text(
                                        text = appName,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                                items(items, key = { it.third.provider.flattenToString() }) { (_, widgetLabel, info) ->
                                    WidgetProviderCard(
                                        info = info,
                                        label = widgetLabel,
                                        heightEstimateDp = widgetHelper.estimateDefaultHeightDp(info),
                                        onClick = {
                                            closeAnimated { onSelectProvider(info) }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WidgetProviderCard(
    info: AppWidgetProviderInfo,
    label: String,
    heightEstimateDp: Int,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val previewBmp by produceState<ImageBitmap?>(initialValue = null, info.provider) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val d = info.loadPreviewImage(context, 0) ?: info.loadIcon(context, 0)
                d?.toBitmap(
                    width = d.intrinsicWidth.coerceIn(64, 320),
                    height = d.intrinsicHeight.coerceIn(64, 200)
                )?.asImageBitmap()
            }.getOrNull()
        }
    }

    val spanHint = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S &&
        info.targetCellWidth > 0 && info.targetCellHeight > 0
    ) {
        "${info.targetCellWidth}×${info.targetCellHeight}"
    } else {
        "${heightEstimateDp} dp"
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f),
                modifier = Modifier.size(width = 76.dp, height = 56.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(6.dp)) {
                    previewBmp?.let { bmp ->
                        Image(
                            bitmap = bmp,
                            contentDescription = label,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    } ?: Icon(
                        imageVector = Icons.Rounded.Widgets,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Size $spanHint · Tap to pin",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Add",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

/**
 * Floating sheet to live-resize, reorder, or remove a Home widget on long-press.
 */
@Composable
fun WidgetActionSheet(
    widget: WidgetEntry,
    widgetTitle: String,
    totalWidgets: Int,
    widgetIndex: Int,
    onResize: (Int) -> Unit,
    onMove: (Int) -> Unit,
    onAddAnother: () -> Unit,
    onRemove: () -> Unit,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val anim = remember { Animatable(0f) }
    LaunchedEffect(widget.appWidgetId) {
        anim.animateTo(1f, spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium))
    }

    fun closeAnimated(after: (() -> Unit)? = null) {
        scope.launch {
            anim.animateTo(0f, tween(110))
            onDismiss()
            after?.invoke()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.42f * anim.value))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { closeAnimated() }
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 22.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 8.dp,
            shadowElevation = 18.dp,
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    translationY = (1f - anim.value) * 60f
                    alpha = anim.value.coerceIn(0f, 1f)
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Widgets,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = widgetTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { closeAnimated() }) {
                        Text("Done")
                    }
                }

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "Widget height: ${widget.heightDp} dp",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                )
                Slider(
                    value = widget.heightDp.toFloat(),
                    onValueChange = { onResize(it.roundToInt()) },
                    valueRange = 80f..420f
                )

                Spacer(Modifier.height(6.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (totalWidgets > 1 && widgetIndex > 0) {
                        FilterChip(
                            selected = false,
                            onClick = { onMove(-1) },
                            leadingIcon = { Icon(Icons.Rounded.ArrowUpward, null, modifier = Modifier.size(16.dp)) },
                            label = { Text("Move earlier") }
                        )
                    }
                    if (totalWidgets > 1 && widgetIndex in 0 until (totalWidgets - 1)) {
                        FilterChip(
                            selected = false,
                            onClick = { onMove(1) },
                            leadingIcon = { Icon(Icons.Rounded.ArrowDownward, null, modifier = Modifier.size(16.dp)) },
                            label = { Text("Move later") }
                        )
                    }
                    FilterChip(
                        selected = false,
                        onClick = { closeAnimated { onAddAnother() } },
                        leadingIcon = { Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp)) },
                        label = { Text("Add widget") }
                    )
                    FilterChip(
                        selected = false,
                        onClick = { closeAnimated { onRemove() } },
                        leadingIcon = {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text("Remove", color = MaterialTheme.colorScheme.error) }
                    )
                }
            }
        }
    }
}
