@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.quicklauncher.app.ui

import android.appwidget.AppWidgetProviderInfo
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapVert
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import com.quicklauncher.app.launcherApp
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
import androidx.compose.ui.draw.rotate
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
import androidx.compose.ui.platform.LocalConfiguration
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
import com.quicklauncher.app.core.IconPackInfo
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
import com.quicklauncher.app.data.WidgetPosition
import com.quicklauncher.app.widget.AppWidgetHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import androidx.activity.compose.BackHandler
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
    val halfScreenMaxDp = (LocalConfiguration.current.screenHeightDp * 0.54f).coerceAtLeast(320f).dp
    var sheetHeightPx by remember { mutableIntStateOf(600) }
    val glass = rememberSheetGlass()
    RequestHomeBlur(glass)
    val menuShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

    LaunchedEffect(Unit) {
        anim.animateTo(1f, spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMedium))
    }

    fun closeThen(action: (() -> Unit)? = null) {
        scope.launch {
            anim.animateTo(0f, tween(130))
            onDismiss()
            action?.invoke()
        }
    }
    // Back plays the same slide down as tapping outside (added after the Home back handlers,
    // so it runs first)
    BackHandler { closeThen() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = (if (glass) 0.30f else 0.44f) * anim.value))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { closeThen() }
            ),
        contentAlignment = Alignment.BottomCenter
    ) {
      MaybeGlass(glass) {
        Surface(
            shape = menuShape,
            color = if (glass) Color.Transparent else MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = if (glass) Glass.Ink else MaterialTheme.colorScheme.onSurface,
            tonalElevation = if (glass) 0.dp else 8.dp,
            shadowElevation = if (glass) 0.dp else 20.dp,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = halfScreenMaxDp)
                .onSizeChanged { sheetHeightPx = it.height.coerceAtLeast(1) }
                .graphicsLayer {
                    translationY = (1f - anim.value) * sheetHeightPx.toFloat()
                    alpha = anim.value.coerceIn(0f, 1f)
                }
                .then(if (glass) Modifier.glassPanel(menuShape) else Modifier)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(bottom = 12.dp)
                        .size(width = 36.dp, height = 4.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f))
                )
                Text(
                    text = "Customize Home",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                )
                Spacer(Modifier.height(6.dp))

                QuickMenuTile(
                    icon = Icons.Outlined.Widgets,
                    title = "Add Android widget",
                    subtitle = "Place above clock, below clock, or below apps",
                    onClick = { closeThen(onAddWidget) }
                )
                QuickMenuTile(
                    icon = Icons.Outlined.CreateNewFolder,
                    title = "Create Home folder",
                    subtitle = "Group apps or shortcuts with custom pack icons",
                    onClick = { closeThen(onCreateFolder) }
                )
                QuickMenuTile(
                    icon = Icons.Outlined.Palette,
                    title = "Look & Themes",
                    subtitle = "Colors, Monet, clock styles, icon packs & sizes",
                    onClick = { closeThen(onOpenLook) }
                )
                QuickMenuTile(
                    icon = Icons.Outlined.AutoAwesome,
                    title = "Features & Widgets",
                    subtitle = "Status bar, weather, notifications & widget layout",
                    onClick = { closeThen(onOpenFeatures) }
                )
                val updateState by androidx.compose.ui.platform.LocalContext.current.launcherApp.appUpdater.state.collectAsState()
                val updateReady = updateState is com.quicklauncher.app.core.UpdateState.Available ||
                    updateState is com.quicklauncher.app.core.UpdateState.Downloaded
                QuickMenuTile(
                    icon = Icons.Outlined.Settings,
                    title = "All settings",
                    subtitle = if (updateReady) "A new version of Vega is ready" else "Search & configure every launcher option",
                    badge = updateReady,
                    onClick = { closeThen(onOpenSettings) }
                )
                Spacer(Modifier.height(8.dp))
            }
        }
      }
    }
}

@Composable
private fun QuickMenuTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badge: Boolean = false,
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
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
            modifier = Modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (badge) {
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.error)
                    )
                }
            }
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
    onOpenGestureSettings: () -> Unit,
    onOpenLauncherSettings: () -> Unit
) {
    val homeButtonStyle by settings.homeButtonStyle.collectAsState()
    val homeButtonIcon by settings.homeButtonIcon.collectAsState()
    val gestures by settings.gestures.collectAsState()

    var editingTrigger by remember { mutableStateOf<GestureTrigger?>(null) }
    var tab by remember { mutableIntStateOf(lastButtonSheetTab) }
    val glass = rememberSheetGlass()
    RequestHomeBlur(glass)
    val cardShape = RoundedCornerShape(26.dp)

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

    // Back plays the same closing animation as tapping outside
    BackHandler(enabled = editingTrigger == null) { closeThen() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = (if (glass) 0.30f else 0.45f) * anim.value))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { closeThen() }
            )
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
      MaybeGlass(glass) {
        Surface(
            shape = cardShape,
            color = if (glass) Color.Transparent else MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = if (glass) Glass.Ink else MaterialTheme.colorScheme.onSurface,
            tonalElevation = if (glass) 0.dp else 8.dp,
            shadowElevation = if (glass) 0.dp else 16.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 28.dp)
                .graphicsLayer {
                    val s = 0.88f + 0.12f * anim.value
                    scaleX = s
                    scaleY = s
                    alpha = anim.value.coerceIn(0f, 1f)
                }
                .then(if (glass) Modifier.glassPanel(cardShape) else Modifier)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Header: the button itself, centred, in the current style and icon
                Box(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        HomeButtonSwatch(style = homeButtonStyle, icon = homeButtonIcon, size = 52.dp)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Floating button",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                    IconButton(
                        onClick = { closeThen() },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(32.dp)
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", modifier = Modifier.size(18.dp))
                    }
                }

                // Look / Actions tabs
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                        .padding(3.dp)
                ) {
                    listOf("Look", "Actions").forEachIndexed { index, label ->
                        val selected = tab == index
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                                .clickable {
                                    tab = index
                                    lastButtonSheetTab = index
                                }
                                .padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Same height on both tabs, so switching never makes the card jump
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(BUTTON_SHEET_PANE_HEIGHT)
                        .padding(top = 6.dp)
                ) {
                    if (tab == 0) {
                        ButtonSheetLabel("Style")
                        Row(modifier = Modifier.fillMaxWidth()) {
                            HomeButtonStyle.entries.forEach { style ->
                                val selected = style == homeButtonStyle
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { settings.setHomeButtonStyle(style) }
                                        .padding(vertical = 2.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .border(
                                                width = 2.dp,
                                                color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                shape = CircleShape
                                            )
                                            .padding(4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        HomeButtonSwatch(style = style, icon = homeButtonIcon, size = 32.dp)
                                    }
                                    Text(
                                        text = BUTTON_STYLE_SHORT_LABELS[style] ?: style.label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                        ),
                                        color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        ButtonSheetLabel("Icon")
                        HomeButtonIcon.entries.chunked(BUTTON_SHEET_ICONS_PER_ROW).forEach { rowIcons ->
                            Row(modifier = Modifier.fillMaxWidth()) {
                                rowIcons.forEach { icon ->
                                    val selected = icon == homeButtonIcon
                                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                        Box(
                                            modifier = Modifier
                                                .padding(vertical = 2.dp)
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (selected) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.surfaceContainerHighest
                                                )
                                                .clickable { settings.setHomeButtonIcon(icon) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            HomeButtonGlyph(
                                                icon = icon,
                                                tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                                size = 16.dp
                                            )
                                        }
                                    }
                                }
                                repeat(BUTTON_SHEET_ICONS_PER_ROW - rowIcons.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    } else {
                        val triggers = GestureTrigger.entries.filter { it.isHomeButton }
                        triggers.forEachIndexed { index, trigger ->
                            val binding = gestures[trigger] ?: GestureBinding(GestureActionType.NONE)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { editingTrigger = trigger }
                                    .padding(horizontal = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                                    contentAlignment = Alignment.Center
                                ) {
                                    ButtonGestureGlyph(trigger)
                                }
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = BUTTON_TRIGGER_SHORT_LABELS[trigger] ?: trigger.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 1
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = gestureBindingSummary(binding, allApps),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (index < triggers.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                            }
                        }
                    }
                }

                // Gestures + Settings, on both tabs
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ButtonSheetAction(
                        icon = Icons.Rounded.TouchApp,
                        label = "Gestures",
                        primary = false,
                        modifier = Modifier.weight(1f)
                    ) { closeThen(onOpenGestureSettings) }
                    ButtonSheetAction(
                        icon = Icons.Rounded.Settings,
                        label = "Settings",
                        primary = true,
                        modifier = Modifier.weight(1f)
                    ) { closeThen(onOpenLauncherSettings) }
                }
            }
        }
      }
    }

    editingTrigger?.let { trigger ->
        NoGlass { GestureActionDialog(
            trigger = trigger,
            allApps = allApps,
            onDismiss = { editingTrigger = null },
            onSet = { binding -> settings.setGesture(trigger, binding) }
        ) }
    }
}

/** Tab the floating-button sheet opened on last (kept while Vega runs). */
private var lastButtonSheetTab = 0
private val BUTTON_SHEET_PANE_HEIGHT = 208.dp
private const val BUTTON_SHEET_ICONS_PER_ROW = 5

private val BUTTON_STYLE_SHORT_LABELS = mapOf(
    HomeButtonStyle.ACCENT_FILLED to "Accent",
    HomeButtonStyle.TONAL to "Soft tonal",
    HomeButtonStyle.SURFACE_GLASS to "Glass",
    HomeButtonStyle.OUTLINED to "Outline",
    HomeButtonStyle.ICON_ONLY to "Icon only"
)

private val BUTTON_TRIGGER_SHORT_LABELS = mapOf(
    GestureTrigger.BUTTON_TAP to "Tap",
    GestureTrigger.BUTTON_DOUBLE_TAP to "Double tap",
    GestureTrigger.BUTTON_SWIPE_UP to "Swipe up",
    GestureTrigger.BUTTON_SWIPE_DOWN to "Swipe down",
    GestureTrigger.BUTTON_SWIPE_LEFT to "Swipe left",
    GestureTrigger.BUTTON_SWIPE_RIGHT to "Swipe right"
)

@Composable
private fun ButtonSheetLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 6.dp, bottom = 5.dp)
    )
}

/** The floating button drawn small, in a given style and icon (same colours as on Home). */
@Composable
private fun HomeButtonSwatch(style: HomeButtonStyle, icon: HomeButtonIcon, size: androidx.compose.ui.unit.Dp) = AccentTheme {
    // In the accent colours even inside a grey or glass sheet: it shows the real button
    val bg = when (style) {
        HomeButtonStyle.ACCENT_FILLED -> MaterialTheme.colorScheme.primary
        HomeButtonStyle.TONAL -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.94f)
        HomeButtonStyle.SURFACE_GLASS -> GlassButton.container
        HomeButtonStyle.OUTLINED, HomeButtonStyle.ICON_ONLY -> Color.Transparent
    }
    val fg = when (style) {
        HomeButtonStyle.ACCENT_FILLED -> MaterialTheme.colorScheme.onPrimary
        HomeButtonStyle.TONAL -> MaterialTheme.colorScheme.onPrimaryContainer
        HomeButtonStyle.SURFACE_GLASS -> GlassButton.content
        else -> MaterialTheme.colorScheme.primary
    }
    val border = when (style) {
        HomeButtonStyle.SURFACE_GLASS -> BorderStroke(1.dp, GlassButton.border)
        HomeButtonStyle.OUTLINED -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.8f))
        else -> null
    }
    Surface(shape = CircleShape, color = bg, border = border, modifier = Modifier.size(size)) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize().then(if (style == HomeButtonStyle.SURFACE_GLASS) Modifier.glassButtonFill() else Modifier)
        ) {
            HomeButtonGlyph(icon = icon, tint = fg, size = size * 0.46f)
        }
    }
}

@Composable
private fun HomeButtonGlyph(icon: HomeButtonIcon, tint: Color, size: androidx.compose.ui.unit.Dp) {
    when (icon) {
        HomeButtonIcon.VEGA_STAR -> VegaStarGlyph(tint = tint, modifier = Modifier.size(size * 1.08f))
        HomeButtonIcon.ARROW -> ArrowGlyph(tint = tint, modifier = Modifier.size(size))
        else -> {
            val vector = when (icon) {
                HomeButtonIcon.SEARCH -> Icons.Rounded.Search
                HomeButtonIcon.APPS -> Icons.Rounded.Apps
                HomeButtonIcon.SPARKLE -> Icons.Rounded.AutoAwesome
                HomeButtonIcon.BOLT -> Icons.Rounded.Bolt
                HomeButtonIcon.COMPASS -> Icons.Rounded.Explore
                HomeButtonIcon.ADD -> Icons.Rounded.Add
                else -> Icons.Rounded.TouchApp // Match action: follows the tap action on Home
            }
            Icon(vector, contentDescription = icon.label, tint = tint, modifier = Modifier.size(size))
        }
    }
}

/** Small picture of a button gesture: one dot, two dots, or an arrow. */
@Composable
private fun ButtonGestureGlyph(trigger: GestureTrigger) {
    val tint = MaterialTheme.colorScheme.onSurface
    when (trigger) {
        GestureTrigger.BUTTON_TAP -> Box(Modifier.size(7.dp).clip(CircleShape).background(tint))
        GestureTrigger.BUTTON_DOUBLE_TAP -> Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            Box(Modifier.size(6.dp).clip(CircleShape).background(tint))
            Box(Modifier.size(6.dp).clip(CircleShape).background(tint))
        }
        else -> {
            val degrees = when (trigger) {
                GestureTrigger.BUTTON_SWIPE_DOWN -> 180f
                GestureTrigger.BUTTON_SWIPE_LEFT -> -90f
                GestureTrigger.BUTTON_SWIPE_RIGHT -> 90f
                else -> 0f
            }
            Icon(
                Icons.Rounded.ArrowUpward,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(14.dp).rotate(degrees)
            )
        }
    }
}

@Composable
private fun ButtonSheetAction(
    icon: ImageVector,
    label: String,
    primary: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bg = if (primary) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest
    val fg = if (primary) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    Row(
        modifier = modifier
            .height(38.dp)
            .clip(CircleShape)
            .background(bg)
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = fg,
            maxLines = 1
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
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Bolt,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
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
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (iconLoader != null) {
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
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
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
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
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

    if (packIconPickerOpen && iconLoader != null) {
        IconPackDrawablePickerDialog(
            title = "Choose folder icon",
            defaultPackPackage = iconPackPackage,
            iconLoader = iconLoader,
            selectedSpec = iconPackDrawable,
            iconShape = iconShape,
            monochromeTint = monochromeTint,
            iconThemeStyle = iconThemeStyle,
            onSelect = { spec ->
                iconPackDrawable = spec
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
internal fun IconPackDrawablePickerDialog(
    title: String = "Choose icon from pack",
    defaultPackPackage: String,
    iconLoader: IconLoader,
    selectedSpec: String,
    iconShape: IconShape,
    monochromeTint: Boolean,
    iconThemeStyle: IconThemeStyle,
    onSelect: (String) -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit
) {
    val installedPacks = remember(iconLoader) { iconLoader.detectIconPacks() }
    val initialPack = remember(selectedSpec, defaultPackPackage, installedPacks) {
        val specPkg = selectedSpec.substringBefore(':', "").takeIf { selectedSpec.contains(':') }
        specPkg?.takeIf { p -> installedPacks.any { it.packageName == p } }
            ?: defaultPackPackage.takeIf { it.isNotBlank() }
            ?: installedPacks.firstOrNull()?.packageName.orEmpty()
    }
    var activePack by remember(initialPack) { mutableStateOf(initialPack) }
    var query by remember { mutableStateOf("") }
    var allNames by remember(activePack) { mutableStateOf<List<String>?>(null) }

    LaunchedEffect(activePack) {
        allNames = if (activePack.isNotBlank()) {
            iconLoader.listPackDrawables(activePack)
        } else {
            emptyList()
        }
    }

    val selectedNameOnly = remember(selectedSpec) {
        selectedSpec.substringAfter(':', selectedSpec)
    }

    val filtered = remember(allNames, query) {
        val list = allNames.orEmpty()
        val q = query.trim()
        val matching = if (q.isEmpty()) list else list.filter { it.contains(q, ignoreCase = true) }
        matching.take(180)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (installedPacks.isEmpty()) {
                    Text(
                        "No icon packs installed. Install any ADW/Nova/Lawnchair-compatible icon pack from Play Store to pick custom icons.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    if (installedPacks.size > 1) {
                        val packNow = installedPacks.firstOrNull { it.packageName == activePack } ?: installedPacks.first()
                        AdaptiveChoiceRow(
                            title = "Icon pack",
                            options = installedPacks,
                            selected = packNow,
                            labelOf = { it.label },
                            onSelect = { activePack = it.packageName },
                            horizontalPadding = 0.dp,
                            chipShape = CircleShape
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        placeholder = { Text("Search icons (e.g. phone, camera, mail)…") },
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
                                    .heightIn(max = 310.dp)
                            ) {
                                gridItems(filtered, key = { "$activePack:$it" }) { name ->
                                    val isSelected = name == selectedNameOnly &&
                                        (!selectedSpec.contains(':') || selectedSpec.startsWith("$activePack:"))
                                    Surface(
                                        onClick = { onSelect("$activePack:$name") },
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
                                                packPackage = activePack,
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
            }
        },
        dismissButton = {
            if (selectedSpec.isNotBlank()) {
                TextButton(onClick = onClear) { Text("Reset icon") }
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
 * Bottom sheet to move/resize, toggle Replace Clock With Widget, toggle Fill Screen, or remove a Home widget.
 */
@Composable
fun WidgetActionSheet(
    widget: WidgetEntry,
    widgetTitle: String,
    totalWidgets: Int,
    widgetIndex: Int,
    currentPosition: WidgetPosition = WidgetPosition.TOP_ABOVE_CLOCK,
    replaceClockWithWidget: Boolean = false,
    onSetPosition: (WidgetPosition) -> Unit = {},
    onToggleReplaceClock: (Boolean) -> Unit = {},
    onToggleFillScreen: (Boolean) -> Unit = {},
    onResize: (Int) -> Unit,
    onMove: (Int) -> Unit,
    onAddAnother: () -> Unit,
    onRemove: () -> Unit,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val anim = remember { Animatable(0f) }
    var sheetHeightPx by remember { mutableIntStateOf(700) }
    var moveResizeExpanded by remember { mutableStateOf(true) }

    LaunchedEffect(widget.appWidgetId) {
        anim.animateTo(1f, spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMedium))
    }

    fun closeAnimated(after: (() -> Unit)? = null) {
        scope.launch {
            anim.animateTo(0f, tween(120))
            onDismiss()
            after?.invoke()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.44f * anim.value))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { closeAnimated() }
            ),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 8.dp,
            shadowElevation = 20.dp,
            modifier = Modifier
                .fillMaxWidth()
                .onSizeChanged { sheetHeightPx = it.height.coerceAtLeast(1) }
                .graphicsLayer {
                    translationY = (1f - anim.value) * sheetHeightPx.toFloat()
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
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .size(width = 36.dp, height = 4.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f))
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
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
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { closeAnimated() }) {
                        Text("Done")
                    }
                }

                // Move and Resize card (matching clean modern card aesthetic)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { moveResizeExpanded = !moveResizeExpanded },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Crop,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Move and Resize",
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${currentPosition.label} · ${widget.heightDp} dp",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (moveResizeExpanded) {
                            Spacer(Modifier.height(10.dp))
                            AdaptiveChoiceRow(
                                title = "Position",
                                options = WidgetPosition.entries,
                                selected = currentPosition,
                                labelOf = { it.label },
                                onSelect = onSetPosition,
                                horizontalPadding = 0.dp,
                                chipShape = CircleShape
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Height",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${widget.heightDp} dp",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Slider(
                                value = widget.heightDp.toFloat(),
                                onValueChange = { onResize(it.roundToInt()) },
                                valueRange = 80f..560f
                            )
                        }
                    }
                }

                // Replace Clock With Widget toggle card
                Surface(
                    onClick = { onToggleReplaceClock(!replaceClockWithWidget) },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.SwapVert,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "Replace Clock With Widget",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = replaceClockWithWidget,
                            onCheckedChange = onToggleReplaceClock
                        )
                    }
                }

                // Fill Screen toggle card
                Surface(
                    onClick = { onToggleFillScreen(!widget.fillScreen) },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.OpenWith,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "Fill Screen",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = widget.fillScreen,
                            onCheckedChange = onToggleFillScreen
                        )
                    }
                }

                // Quick action chips row
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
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
                Spacer(Modifier.height(6.dp))
            }
        }
    }
}
