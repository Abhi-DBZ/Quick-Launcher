package com.quicklauncher.app.ui

import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.quicklauncher.app.QuickLauncherApp
import com.quicklauncher.app.data.AppEntry
import com.quicklauncher.app.data.AppShortcutItem
import com.quicklauncher.app.data.GestureActionType
import com.quicklauncher.app.data.GestureBinding
import com.quicklauncher.app.data.GestureTrigger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * An app shortcut stored in a GestureBinding's appKey: package, user serial, label and id,
 * each Uri-encoded and joined by "|", so ids or labels containing "|" survive.
 */
object ShortcutBindingCodec {
    fun encode(s: AppShortcutItem): String =
        listOf(s.packageName, s.userSerialNumber.toString(), s.label, s.id).joinToString("|") { Uri.encode(it) }

    fun decode(key: String?): AppShortcutItem? {
        if (key.isNullOrBlank()) return null
        val parts = key.split("|")
        if (parts.size != 4) return null
        return runCatching {
            AppShortcutItem(
                id = Uri.decode(parts[3]),
                packageName = Uri.decode(parts[0]),
                label = Uri.decode(parts[2]),
                userSerialNumber = Uri.decode(parts[1]).toLong()
            )
        }.getOrNull()
    }
}

/** One-line description of what a gesture does, for settings rows. */
fun gestureBindingSummary(binding: GestureBinding, allApps: List<AppEntry>): String = when (binding.action) {
    GestureActionType.LAUNCH_APP -> {
        val name = allApps.firstOrNull { it.componentKey == binding.appKey }?.displayLabel ?: "Choose app"
        "Launch $name"
    }
    GestureActionType.APP_SHORTCUT -> {
        val sc = ShortcutBindingCodec.decode(binding.appKey)
        if (sc == null) {
            "Choose shortcut"
        } else {
            val appName = allApps.firstOrNull { it.packageName == sc.packageName }?.displayLabel
            if (appName != null) "$appName: ${sc.label}" else sc.label
        }
    }
    else -> binding.action.label
}

private enum class PickerStage { ACTION, APP_FOR_LAUNCH, APP_FOR_SHORTCUT, SHORTCUT }

/**
 * Choose what a gesture does: a plain action, an app to launch, or one app's shortcut
 * (pick the app, then one of its shortcuts).
 */
@Composable
fun GestureActionDialog(
    trigger: GestureTrigger,
    allApps: List<AppEntry>,
    onDismiss: () -> Unit,
    onSet: (GestureBinding) -> Unit
) {
    var stage by remember(trigger) { mutableStateOf(PickerStage.ACTION) }
    var shortcutApp by remember(trigger) { mutableStateOf<AppEntry?>(null) }

    when (stage) {
        PickerStage.ACTION -> AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(trigger.label) },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 420.dp)) {
                    items(GestureActionType.entries.toList(), key = { it.code }) { actionType ->
                        Text(
                            text = actionType.label,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    when (actionType) {
                                        GestureActionType.LAUNCH_APP -> stage = PickerStage.APP_FOR_LAUNCH
                                        GestureActionType.APP_SHORTCUT -> stage = PickerStage.APP_FOR_SHORTCUT
                                        else -> {
                                            onSet(GestureBinding(actionType))
                                            onDismiss()
                                        }
                                    }
                                }
                                .padding(vertical = 11.dp)
                        )
                    }
                }
            },
            confirmButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
        )

        PickerStage.APP_FOR_LAUNCH, PickerStage.APP_FOR_SHORTCUT -> AppPickerDialog(
            title = if (stage == PickerStage.APP_FOR_LAUNCH) "Pick app for ${trigger.label}" else "Shortcut from which app?",
            allApps = allApps,
            onDismiss = onDismiss,
            onPick = { app ->
                if (stage == PickerStage.APP_FOR_LAUNCH) {
                    onSet(GestureBinding(GestureActionType.LAUNCH_APP, app.componentKey))
                    onDismiss()
                } else {
                    shortcutApp = app
                    stage = PickerStage.SHORTCUT
                }
            }
        )

        PickerStage.SHORTCUT -> {
            val app = shortcutApp
            if (app == null) {
                stage = PickerStage.APP_FOR_SHORTCUT
            } else {
                ShortcutPickerDialog(
                    app = app,
                    onBack = { stage = PickerStage.APP_FOR_SHORTCUT },
                    onDismiss = onDismiss,
                    onPick = { sc ->
                        onSet(GestureBinding(GestureActionType.APP_SHORTCUT, ShortcutBindingCodec.encode(sc)))
                        onDismiss()
                    }
                )
            }
        }
    }
}

@Composable
private fun AppPickerDialog(
    title: String,
    allApps: List<AppEntry>,
    onDismiss: () -> Unit,
    onPick: (AppEntry) -> Unit
) {
    var q by remember { mutableStateOf("") }
    val filtered = remember(allApps, q) {
        if (q.isBlank()) allApps else allApps.filter { it.displayLabel.contains(q, ignoreCase = true) }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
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
                LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                    items(filtered, key = { it.componentKey }) { app ->
                        Text(
                            text = app.displayLabel,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onPick(app) }
                                .padding(vertical = 11.dp)
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun ShortcutPickerDialog(
    app: AppEntry,
    onBack: () -> Unit,
    onDismiss: () -> Unit,
    onPick: (AppShortcutItem) -> Unit
) {
    val context = LocalContext.current
    var shortcuts by remember(app.componentKey) { mutableStateOf<List<AppShortcutItem>?>(null) }
    LaunchedEffect(app.componentKey) {
        val repo = (context.applicationContext as QuickLauncherApp).appRepository
        shortcuts = withContext(Dispatchers.IO) { repo.getShortcuts(app) }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${app.displayLabel} shortcuts") },
        text = {
            val list = shortcuts
            when {
                list == null -> Text("Loading…")
                list.isEmpty() -> Text(
                    "This app offers no shortcuts, or Vega is not the default home app yet " +
                        "(Android only shares app shortcuts with the default launcher).",
                    style = MaterialTheme.typography.bodyMedium
                )
                else -> LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                    items(list, key = { it.id }) { sc ->
                        Text(
                            text = sc.label,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onPick(sc) }
                                .padding(vertical = 11.dp)
                        )
                    }
                }
            }
        },
        dismissButton = { TextButton(onClick = onBack) { Text("Back") } },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
