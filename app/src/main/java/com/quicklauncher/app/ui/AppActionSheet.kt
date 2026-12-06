package com.quicklauncher.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.quicklauncher.app.core.AppRepository
import com.quicklauncher.app.core.IconLoader
import com.quicklauncher.app.data.AppEntry
import com.quicklauncher.app.data.AppShortcutItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppActionSheet(
    app: AppEntry,
    isFavorite: Boolean,
    isHidden: Boolean,
    iconLoader: IconLoader,
    iconPackPackage: String,
    appRepository: AppRepository,
    onDismiss: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleHidden: () -> Unit,
    onRename: (String?) -> Unit,
    onLaunchShortcut: (AppShortcutItem) -> Unit,
    onAppInfo: () -> Unit,
    onUninstall: () -> Unit
) {
    var showRenameDialog by remember { mutableStateOf(false) }

    val shortcuts by produceState<List<AppShortcutItem>>(initialValue = emptyList(), app.componentKey) {
        value = withContext(Dispatchers.IO) { appRepository.getShortcuts(app) }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LazyAppIcon(
                    app = app,
                    iconLoader = iconLoader,
                    packPackage = iconPackPackage,
                    size = 34.dp
                )
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.displayLabel,
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (app.displayLabel != app.originalLabel) {
                        Text(
                            text = app.originalLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (shortcuts.isNotEmpty()) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                Text(
                    text = "Shortcuts",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                )
                shortcuts.forEach { shortcut ->
                    ActionSheetRow(
                        icon = Icons.Rounded.Bolt,
                        label = shortcut.label,
                        onClick = {
                            onDismiss()
                            onLaunchShortcut(shortcut)
                        }
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            ActionSheetRow(
                icon = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                label = if (isFavorite) "Remove from favorites" else "Add to favorites",
                onClick = {
                    onToggleFavorite()
                    onDismiss()
                }
            )
            ActionSheetRow(
                icon = Icons.Rounded.Edit,
                label = "Rename app",
                onClick = { showRenameDialog = true }
            )
            ActionSheetRow(
                icon = if (isHidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                label = if (isHidden) "Unhide app" else "Hide app",
                onClick = {
                    onToggleHidden()
                    onDismiss()
                }
            )
            ActionSheetRow(
                icon = Icons.Rounded.Info,
                label = "App info",
                onClick = {
                    onDismiss()
                    onAppInfo()
                }
            )
            ActionSheetRow(
                icon = Icons.Rounded.DeleteOutline,
                label = "Uninstall",
                onClick = {
                    onDismiss()
                    onUninstall()
                }
            )
        }
    }

    if (showRenameDialog) {
        var nameInput by remember(app.componentKey) { mutableStateOf(app.displayLabel) }
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("Rename app") },
            text = {
                Column {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        singleLine = true,
                        label = { Text("Display name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (app.displayLabel != app.originalLabel) {
                        Spacer(Modifier.height(6.dp))
                        TextButton(onClick = {
                            onRename(null)
                            showRenameDialog = false
                            onDismiss()
                        }) {
                            Text("Reset to \"${app.originalLabel}\"")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onRename(nameInput.trim().ifEmpty { null })
                    showRenameDialog = false
                    onDismiss()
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
}

@Composable
private fun ActionSheetRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(16.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
