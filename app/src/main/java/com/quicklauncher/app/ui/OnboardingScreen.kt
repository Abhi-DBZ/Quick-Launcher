package com.quicklauncher.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwipeRight
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.quicklauncher.app.core.SystemActions
import com.quicklauncher.app.data.AppEntry
import com.quicklauncher.app.data.SettingsStore
import com.quicklauncher.app.service.LauncherAccessibilityService
import com.quicklauncher.app.service.NotificationStore
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(
    settings: SettingsStore,
    allApps: List<AppEntry>,
    isDefaultHome: Boolean,
    onRequestDefaultHome: () -> Unit,
    onFinish: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(pageCount = { 4 })

    BackHandler(enabled = pagerState.currentPage > 0) {
        scope.launch {
            pagerState.animateScrollToPage(pagerState.currentPage - 1)
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            // Top skip bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                if (pagerState.currentPage < 3) {
                    TextButton(onClick = onFinish) {
                        Text("Skip")
                    }
                } else {
                    Spacer(Modifier.height(40.dp))
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                when (page) {
                    0 -> WelcomePage()
                    1 -> PickFavoritesPage(settings = settings, allApps = allApps)
                    2 -> GesturesGuidePage()
                    else -> PermissionsSetupPage(
                        context = context,
                        isDefaultHome = isDefaultHome,
                        onRequestDefaultHome = onRequestDefaultHome
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Page dots + Next/Finish button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(4) { idx ->
                        val active = pagerState.currentPage == idx
                        val width by animateDpAsState(
                            targetValue = if (active) 24.dp else 8.dp,
                            animationSpec = tween(200, easing = FastOutSlowInEasing),
                            label = "dot_w_$idx"
                        )
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(width)
                                .clip(CircleShape)
                                .background(
                                    if (active) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.22f)
                                )
                        )
                    }
                }

                if (pagerState.currentPage < 3) {
                    Button(
                        onClick = {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        },
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text("Next")
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else {
                    Button(
                        onClick = onFinish,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text("Start Using Vega")
                    }
                }
            }
        }
    }
}

@Composable
private fun WelcomePage() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        VegaStarEmblem(modifier = Modifier.size(96.dp))
        Spacer(Modifier.height(24.dp))
        Text(
            text = "Welcome to Vega",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Vega means speed. A calm, one-handed home screen built for focus and instant flow.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(28.dp))
        HighlightPill(
            icon = Icons.Rounded.Waves,
            title = "Right-edge Alphabet Wave",
            subtitle = "Glide one thumb down the side to jump to any app"
        )
        Spacer(Modifier.height(10.dp))
        HighlightPill(
            icon = Icons.Rounded.Notifications,
            title = "Inline Notifications",
            subtitle = "See latest message previews right under your favorites"
        )
        Spacer(Modifier.height(10.dp))
        HighlightPill(
            icon = Icons.Rounded.Search,
            title = "Instant Search & Math",
            subtitle = "Launch apps, convert units, or search the web in one tap"
        )
    }
}

@Composable
private fun PickFavoritesPage(
    settings: SettingsStore,
    allApps: List<AppEntry>
) {
    val favorites by settings.favorites.collectAsState()
    var filter by remember { mutableStateOf("") }
    val filtered = remember(allApps, filter) {
        if (filter.isBlank()) allApps
        else allApps.filter { it.displayLabel.contains(filter.trim(), ignoreCase = true) }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Pick your favorites",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "${favorites.size} selected — 5 to 8 apps keep your home screen clean.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = filter,
            onValueChange = { filter = it },
            singleLine = true,
            placeholder = { Text("Filter installed apps…") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        LazyColumn(
            contentPadding = PaddingValues(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(filtered, key = { it.componentKey }) { app ->
                val selected = favorites.contains(app.componentKey)
                Surface(
                    onClick = { settings.toggleFavorite(app.componentKey) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = app.displayLabel,
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GesturesGuidePage() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "One-handed gestures",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold)
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Everything is designed around thumb reach. Every gesture can also be remapped in Settings.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(20.dp))
        HighlightPill(
            icon = Icons.Rounded.Waves,
            title = "Scrub right edge",
            subtitle = "Bloom the Alphabet Wave to browse A–Z right on Home"
        )
        Spacer(Modifier.height(10.dp))
        HighlightPill(
            icon = Icons.Rounded.SwipeRight,
            title = "Swipe right or long-press an app",
            subtitle = "Opens pop-up card with shortcuts, notifications & options"
        )
        Spacer(Modifier.height(10.dp))
        HighlightPill(
            icon = Icons.Rounded.TouchApp,
            title = "Swipe gestures & floating button",
            subtitle = "Swipe up: App search · Left: App drawer · Down: Notifications"
        )
        Spacer(Modifier.height(10.dp))
        HighlightPill(
            icon = Icons.Rounded.Bolt,
            title = "Long-press & customize",
            subtitle = "Long-press Home for Settings/Widgets/Folders · Long-press search circle for actions"
        )
    }
}

@Composable
private fun PermissionsSetupPage(
    context: android.content.Context,
    isDefaultHome: Boolean,
    onRequestDefaultHome: () -> Unit
) {
    val notifGranted = NotificationStore.isAccessGranted(context)
    val lockGranted = LauncherAccessibilityService.isEnabled(context)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Quick setup",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold)
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "You can enable these now or anytime later from Settings → Permissions.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(20.dp))
        SetupActionCard(
            icon = Icons.Rounded.Home,
            title = "Set as Default Home",
            subtitle = "Makes Vega open whenever you tap the Home button or gesture",
            granted = isDefaultHome,
            onClick = onRequestDefaultHome
        )
        Spacer(Modifier.height(10.dp))
        SetupActionCard(
            icon = Icons.Rounded.Notifications,
            title = "Notification Access (optional)",
            subtitle = "On-device only — powers unread dots, inline previews & music controls",
            granted = notifGranted,
            onClick = { SystemActions.openNotificationListenerSettings(context) }
        )
        Spacer(Modifier.height(10.dp))
        SetupActionCard(
            icon = Icons.Rounded.Lock,
            title = "Double-Tap Screen Lock (optional)",
            subtitle = "Optional Accessibility service used solely to turn off the screen",
            granted = lockGranted,
            onClick = { SystemActions.openAccessibilitySettings(context) }
        )
    }
}

@Composable
private fun HighlightPill(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                modifier = Modifier.size(40.dp)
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
                Text(text = title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SetupActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    granted: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(10.dp))
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (granted) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Text(
                    text = if (granted) "Done" else "Enable",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (granted) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun VegaStarEmblem(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val radius = w * 0.24f

        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF090D16), Color(0xFF1A1F3C)),
                start = Offset.Zero,
                end = Offset(w, h)
            ),
            cornerRadius = CornerRadius(radius, radius)
        )

        // Slipstream trails
        fun sx(x: Float) = x / 108f * w
        fun sy(y: Float) = y / 108f * h

        val trail1 = Path().apply {
            moveTo(sx(22f), sy(40f))
            lineTo(sx(54f), sy(40f))
            lineTo(sx(50f), sy(44f))
            lineTo(sx(25f), sy(44f))
            close()
        }
        drawPath(trail1, Color(0xFF64B5F6).copy(alpha = 0.55f))

        val trail2 = Path().apply {
            moveTo(sx(19f), sy(52f))
            lineTo(sx(56f), sy(52f))
            lineTo(sx(53f), sy(56f))
            lineTo(sx(22f), sy(56f))
            close()
        }
        drawPath(trail2, Color(0xFF90CAF9).copy(alpha = 0.85f))

        val trail3 = Path().apply {
            moveTo(sx(27f), sy(64f))
            lineTo(sx(51f), sy(64f))
            lineTo(sx(48f), sy(68f))
            lineTo(sx(30f), sy(68f))
            close()
        }
        drawPath(trail3, Color(0xFF64B5F6).copy(alpha = 0.45f))

        // 4-point Vega star
        val star = Path().apply {
            moveTo(sx(68f), sy(26f))
            cubicTo(sx(69f), sy(43f), sx(72f), sy(49f), sx(88f), sy(54f))
            cubicTo(sx(72f), sy(59f), sx(69f), sy(65f), sx(68f), sy(82f))
            cubicTo(sx(67f), sy(65f), sx(64f), sy(59f), sx(48f), sy(54f))
            cubicTo(sx(64f), sy(49f), sx(67f), sy(43f), sx(68f), sy(26f))
            close()
        }
        drawPath(star, Color.White)
    }
}
