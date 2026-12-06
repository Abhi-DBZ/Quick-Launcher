package com.quicklauncher.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.quicklauncher.app.core.AppRepository
import com.quicklauncher.app.core.IconLoader
import com.quicklauncher.app.data.AppEntry
import com.quicklauncher.app.data.AppShortcutItem
import com.quicklauncher.app.data.FolderShortcutRef
import com.quicklauncher.app.data.GestureActionType
import com.quicklauncher.app.data.GestureBinding
import com.quicklauncher.app.data.GestureTrigger
import com.quicklauncher.app.data.HomeButtonIcon
import com.quicklauncher.app.data.HomeButtonStyle
import com.quicklauncher.app.data.HomeFolder
import com.quicklauncher.app.data.IconShape
import com.quicklauncher.app.data.SettingsStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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
    iconLoader: IconLoader,
    iconPackPackage: String,
    iconShape: IconShape,
    monochromeTint: Boolean,
    unreadPackages: Map<String, Int>,
    onDismiss: () -> Unit,
    onLaunchApp: (AppEntry) -> Unit,
    onLaunchShortcut: (AppShortcutItem) -> Unit,
    onEditFolder: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val anim = remember { Animatable(0f) }
    LaunchedEffect(folder.id) {
        anim.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium))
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f * anim.value))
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Folder,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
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
                        onClick = { closeThen(onEditFolder) },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit folder",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                if (folderApps.isEmpty() && folder.shortcuts.isEmpty()) {
                    Text(
                        text = "This folder is empty. Tap the pencil button to add apps or shortcuts.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { closeThen(onEditFolder) }
                            .padding(vertical = 14.dp, horizontal = 4.dp)
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .heightIn(max = 380.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        folderApps.forEach { app ->
                            val unread = unreadPackages[app.packageName] ?: 0
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        closeThen { onLaunchApp(app) }
                                    }
                                    .padding(horizontal = 8.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                LazyAppIcon(
                                    app = app,
                                    iconLoader = iconLoader,
                                    packPackage = iconPackPackage,
                                    size = 30.dp,
                                    monochromeTint = monochromeTint,
                                    iconShape = iconShape
                                )
                                Spacer(Modifier.width(14.dp))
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

                        if (folder.shortcuts.isNotEmpty() && folderApps.isNotEmpty()) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                                modifier = Modifier.padding(vertical = 6.dp)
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
                                    .padding(horizontal = 8.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Bolt,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = sc.label,
                                        style = MaterialTheme.typography.bodyLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (!pkgLabel.isNullOrBlank()) {
                                        Text(
                                            text = pkgLabel,
                                            style = MaterialTheme.typography.bodySmall,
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
 * Full dialog to create or edit a Home folder (rename, pick multiple apps, pick app shortcuts, delete).
 */
@Composable
fun FolderEditorDialog(
    initialFolder: HomeFolder?,
    allApps: List<AppEntry>,
    appRepository: AppRepository,
    onDismiss: () -> Unit,
    onSave: (name: String, appKeys: List<String>, shortcuts: List<FolderShortcutRef>) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var name by remember(initialFolder?.id) { mutableStateOf(initialFolder?.name ?: "") }
    var selectedKeys by remember(initialFolder?.id) {
        mutableStateOf(initialFolder?.appKeys?.toSet() ?: emptySet())
    }
    var selectedShortcuts by remember(initialFolder?.id) {
        mutableStateOf(initialFolder?.shortcuts ?: emptyList())
    }
    var appFilter by remember { mutableStateOf("") }
    var shortcutAppPickerOpen by remember { mutableStateOf(false) }
    var shortcutSourceApp by remember { mutableStateOf<AppEntry?>(null) }

    val filteredApps = remember(allApps, appFilter) {
        if (appFilter.isBlank()) allApps
        else allApps.filter { it.displayLabel.contains(appFilter, ignoreCase = true) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialFolder == null) "Create Home folder" else "Edit folder") },
        text = {
            Column(modifier = Modifier.heightIn(max = 460.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    label = { Text("Folder name") },
                    placeholder = { Text("Work, Social, Tools…") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))

                // Shortcut actions section
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Shortcuts (${selectedShortcuts.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    TextButton(onClick = { shortcutAppPickerOpen = true }) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add shortcut")
                    }
                }
                if (selectedShortcuts.isNotEmpty()) {
                    selectedShortcuts.forEach { sc ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = sc.label,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            IconButton(
                                onClick = { selectedShortcuts = selectedShortcuts - sc },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Remove shortcut", modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = appFilter,
                    onValueChange = { appFilter = it },
                    singleLine = true,
                    placeholder = { Text("Filter apps (${selectedKeys.size} selected)…") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))

                LazyColumn(modifier = Modifier.heightIn(max = 220.dp)) {
                    items(filteredApps, key = { it.componentKey }) { app ->
                        val checked = selectedKeys.contains(app.componentKey)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedKeys = if (checked) {
                                        selectedKeys - app.componentKey
                                    } else {
                                        selectedKeys + app.componentKey
                                    }
                                }
                                .padding(vertical = 3.dp),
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
        },
        confirmButton = {
            Row {
                if (onDelete != null) {
                    TextButton(onClick = onDelete) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Delete")
                    }
                }
                TextButton(onClick = {
                    onSave(
                        name.trim().ifEmpty { "Folder" },
                        selectedKeys.toList(),
                        selectedShortcuts
                    )
                }) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Save")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )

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
}
