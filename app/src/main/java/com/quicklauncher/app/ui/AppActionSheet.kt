package com.quicklauncher.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quicklauncher.app.core.AppRepository
import com.quicklauncher.app.core.IconLoader
import com.quicklauncher.app.data.AppEntry
import com.quicklauncher.app.data.AppShortcutItem
import com.quicklauncher.app.data.HomeFolder
import com.quicklauncher.app.data.IconShape
import com.quicklauncher.app.data.IconThemeStyle
import com.quicklauncher.app.service.NotificationStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

/**
 * Spring-animated floating app pop-up card anchored directly beside the touched app row.
 * Shortcuts remain collapsed by default and expand on tap to keep the card clean.
 */
@Composable
fun AppActionSheet(
    app: AppEntry,
    isFavorite: Boolean,
    isHidden: Boolean,
    anchorWindowY: Float? = null,
    folders: List<HomeFolder> = emptyList(),
    iconLoader: IconLoader,
    iconPackPackage: String,
    iconShape: IconShape = IconShape.DEFAULT,
    monochromeTint: Boolean = false,
    iconThemeStyle: IconThemeStyle = IconThemeStyle.ORIGINAL,
    currentCustomIconSpec: String = "",
    appRepository: AppRepository,
    canMoveUp: Boolean = false,
    canMoveDown: Boolean = false,
    onMoveUp: () -> Unit = {},
    onMoveDown: () -> Unit = {},
    onDismiss: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleHidden: () -> Unit,
    onRename: (String?) -> Unit,
    onSetCustomIcon: (String?) -> Unit = {},
    onLaunchShortcut: (AppShortcutItem) -> Unit,
    onAddToFolder: (HomeFolder) -> Unit = {},
    onCreateFolderWithApp: (String) -> Unit = {},
    onAppInfo: () -> Unit,
    onUninstall: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val glass = rememberSheetGlass()
    RequestHomeBlur(glass)

    var showRenameDialog by remember { mutableStateOf(false) }
    var showFolderDialog by remember { mutableStateOf(false) }
    var showIconPickerDialog by remember { mutableStateOf(false) }
    var shortcutsExpanded by remember { mutableStateOf(false) }

    val animProgress = remember(app.componentKey) { Animatable(0f) }
    LaunchedEffect(app.componentKey) {
        animProgress.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium)
        )
    }

    fun dismissAnimated(after: (() -> Unit)? = null) {
        scope.launch {
            animProgress.animateTo(0f, tween(115))
            onDismiss()
            after?.invoke()
        }
    }

    val shortcuts by produceState<List<AppShortcutItem>>(initialValue = emptyList(), app.componentKey) {
        value = withContext(Dispatchers.IO) { appRepository.getShortcuts(app) }
    }
    val previews by NotificationStore.previews.collectAsState()
    val appNotif = remember(previews, app.packageName) {
        previews.firstOrNull { it.packageName == app.packageName }
    }

    var containerTopY by remember { mutableFloatStateOf(0f) }
    var containerHeightPx by remember { mutableIntStateOf(0) }
    var cardHeightPx by remember { mutableIntStateOf(0) }

    val marginPx = with(density) { 16.dp.toPx() }
    val gapPx = with(density) { 10.dp.toPx() }
    val openAboveAnchor = if (anchorWindowY != null && containerHeightPx > 0) {
        (anchorWindowY - containerTopY) > containerHeightPx * 0.52f
    } else false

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
        ((containerHeightPx - cardHeightPx) / 2f).coerceAtLeast(marginPx)
    } else {
        0f
    }

    // Glass colours for the card only; the dialogs below stay solid
    MaybeGlass(glass) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = (if (glass) 0.30f else 0.44f) * animProgress.value))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { dismissAnimated() }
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
            shape = RoundedCornerShape(24.dp),
            color = if (glass) Color.Transparent else MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
            tonalElevation = if (glass) 0.dp else 8.dp,
            shadowElevation = if (glass) 0.dp else 16.dp,
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(0, targetOffsetY.roundToInt()) }
                .onSizeChanged { cardHeightPx = it.height }
                .graphicsLayer {
                    val p = animProgress.value.coerceIn(0f, 1.1f)
                    val s = 0.84f + 0.16f * p
                    scaleX = s
                    scaleY = s
                    alpha = animProgress.value.coerceIn(0f, 1f)
                    transformOrigin = when {
                        anchorWindowY == null -> TransformOrigin(0.5f, 0.5f)
                        openAboveAnchor -> TransformOrigin(0.35f, 1f)
                        else -> TransformOrigin(0.35f, 0f)
                    }
                }
                .then(if (glass) Modifier.glassPanel(RoundedCornerShape(24.dp)) else Modifier)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(modifier = Modifier.padding(vertical = 14.dp)) {
                // App Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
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
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = app.displayLabel,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (app.displayLabel != app.originalLabel) {
                            Text(
                                text = app.originalLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    // Edit (icon + name) next to the heart; tinted when the app has a custom icon
                    IconButton(
                        onClick = { showRenameDialog = true },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = (if (glass) Icons.Outlined.Edit else Icons.Rounded.Edit),
                            contentDescription = "Edit icon and name",
                            tint = if (currentCustomIconSpec.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            onToggleFavorite()
                            dismissAnimated()
                        },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else (if (glass) Icons.Outlined.FavoriteBorder else Icons.Rounded.FavoriteBorder),
                            contentDescription = if (isFavorite) "Remove from Favorites" else "Add to Favorites",
                            tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                // Active Notification preview inside pop-up (with Dismiss button)
                appNotif?.let { notif ->
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        onClick = {
                            dismissAnimated {
                                if (!NotificationStore.openPreview(notif)) {
                                    appRepository.launchApp(app)
                                }
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (glass) Color.White.copy(alpha = 0.08f) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.58f),
                        border = if (glass) androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = (if (glass) Icons.Outlined.Notifications else Icons.Rounded.Notifications),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                if (notif.title.isNotBlank()) {
                                    Text(
                                        text = notif.title,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (notif.text.isNotBlank()) {
                                    Text(
                                        text = notif.text,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            IconButton(
                                onClick = { NotificationStore.dismissNotification(notif.key) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Dismiss notification",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                // Expandable App Shortcuts (collapsed by default)
                if (shortcuts.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    val chevronRotation by animateFloatAsState(
                        targetValue = if (shortcutsExpanded) 180f else 0f,
                        animationSpec = tween(180),
                        label = "shortcuts_chevron"
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { shortcutsExpanded = !shortcutsExpanded }
                            .padding(horizontal = 18.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = (if (glass) Icons.Outlined.Bolt else Icons.Rounded.Bolt),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "App shortcuts (${shortcuts.size})",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = if (shortcutsExpanded) "Collapse shortcuts" else "Expand shortcuts",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .size(20.dp)
                                .graphicsLayer { rotationZ = chevronRotation }
                        )
                    }

                    AnimatedVisibility(
                        visible = shortcutsExpanded,
                        enter = fadeIn(tween(150)) + expandVertically(
                            spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium)
                        ),
                        exit = fadeOut(tween(110)) + shrinkVertically(tween(120))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 4.dp)
                        ) {
                            shortcuts.forEach { shortcut ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            dismissAnimated { onLaunchShortcut(shortcut) }
                                        }
                                        .padding(horizontal = 24.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.65f))
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text = shortcut.label,
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                // One row of actions (favourite and edit live in the header; uninstall last, away from the thumb's first tap)
                val quickActions = buildList {
                    if (isFavorite && canMoveUp) add(QuickActionSpec((if (glass) Icons.Outlined.ArrowUpward else Icons.Rounded.ArrowUpward), "Up", onClick = onMoveUp))
                    if (isFavorite && canMoveDown) add(QuickActionSpec((if (glass) Icons.Outlined.ArrowDownward else Icons.Rounded.ArrowDownward), "Down", onClick = onMoveDown))
                    add(QuickActionSpec((if (glass) Icons.Outlined.CreateNewFolder else Icons.Rounded.CreateNewFolder), "Folder") { showFolderDialog = true })
                    add(
                        QuickActionSpec(
                            icon = if (isHidden) (if (glass) Icons.Outlined.Visibility else Icons.Rounded.Visibility) else (if (glass) Icons.Outlined.VisibilityOff else Icons.Rounded.VisibilityOff),
                            label = if (isHidden) "Show" else "Hide"
                        ) {
                            onToggleHidden()
                            dismissAnimated()
                        }
                    )
                    add(QuickActionSpec((if (glass) Icons.Outlined.Info else Icons.Rounded.Info), "Info") { dismissAnimated { onAppInfo() } })
                    add(QuickActionSpec((if (glass) Icons.Outlined.DeleteOutline else Icons.Rounded.DeleteOutline), "Uninstall") { dismissAnimated { onUninstall() } })
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp)
                ) {
                    quickActions.forEach { action ->
                        PopupQuickAction(
                            icon = action.icon,
                            label = action.label,
                            highlighted = action.highlighted,
                            glass = glass,
                            onClick = action.onClick,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
    }

    if (showRenameDialog) {
        // Edit app: icon and name in one place
        var nameInput by remember(app.componentKey) { mutableStateOf(app.displayLabel) }
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("Edit app") },
            text = {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LazyAppIcon(
                            app = app,
                            iconLoader = iconLoader,
                            packPackage = iconPackPackage,
                            size = 58.dp,
                            monochromeTint = monochromeTint,
                            iconThemeStyle = iconThemeStyle,
                            iconShape = iconShape
                        )
                        Spacer(Modifier.width(16.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(onClick = { showIconPickerDialog = true }) { Text("Change icon") }
                            if (currentCustomIconSpec.isNotBlank()) {
                                TextButton(onClick = { onSetCustomIcon(null) }) { Text("Reset icon") }
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        singleLine = true,
                        label = { Text("Name") },
                        supportingText = { Text("Leave empty to use \"${app.originalLabel}\"") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onRename(nameInput.trim().ifEmpty { null })
                    showRenameDialog = false
                    dismissAnimated()
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showFolderDialog) {
        var newFolderName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showFolderDialog = false },
            title = { Text("Add to Home folder") },
            text = {
                Column(modifier = Modifier.heightIn(max = 360.dp)) {
                    folders.forEach { folder ->
                        val alreadyIn = folder.appKeys.contains(app.componentKey)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onAddToFolder(folder)
                                    showFolderDialog = false
                                    dismissAnimated()
                                }
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Folder,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = folder.name,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f)
                            )
                            if (alreadyIn) {
                                Text(
                                    text = "Added",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                    if (folders.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = newFolderName,
                            onValueChange = { newFolderName = it },
                            singleLine = true,
                            label = { Text("New folder name") },
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                val title = newFolderName.trim().ifEmpty { "Apps" }
                                onCreateFolderWithApp(title)
                                showFolderDialog = false
                                dismissAnimated()
                            }
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Create folder")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showFolderDialog = false }) { Text("Close") }
            }
        )
    }

    if (showIconPickerDialog) {
        IconPackDrawablePickerDialog(
            title = "Icon for ${app.displayLabel}",
            defaultPackPackage = iconPackPackage,
            iconLoader = iconLoader,
            selectedSpec = currentCustomIconSpec,
            iconShape = iconShape,
            monochromeTint = monochromeTint,
            iconThemeStyle = iconThemeStyle,
            onSelect = { spec ->
                onSetCustomIcon(spec)
                showIconPickerDialog = false
                if (!showRenameDialog) dismissAnimated()
            },
            onClear = {
                onSetCustomIcon(null)
                showIconPickerDialog = false
                if (!showRenameDialog) dismissAnimated()
            },
            onDismiss = { showIconPickerDialog = false }
        )
    }
}

@Composable
private fun PopupQuickAction(
    icon: ImageVector,
    label: String,
    highlighted: Boolean = false,
    glass: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 2.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = CircleShape,
            color = if (highlighted) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerHighest
            },
            border = if (glass) androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)) else null,
            modifier = Modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = when {
                        highlighted -> MaterialTheme.colorScheme.primary
                        glass -> Glass.Ink
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private class QuickActionSpec(
    val icon: ImageVector,
    val label: String,
    val highlighted: Boolean = false,
    val onClick: () -> Unit
)
