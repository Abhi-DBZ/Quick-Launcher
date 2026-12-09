package com.quicklauncher.app.ui

import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Typography
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamicColorScheme
import com.quicklauncher.app.core.IconLoader
import com.quicklauncher.app.data.AppEntry
import com.quicklauncher.app.data.AppFontFamily
import com.quicklauncher.app.data.HomeFolder
import com.quicklauncher.app.data.SettingsStore
import com.quicklauncher.app.data.ThemeMode
import com.quicklauncher.app.launcherApp

const val MONO_SEED = 0xFF808080.toInt()
/** Second monochrome option: soft silver-grey accents instead of pure black / white. */
const val MONO_SILVER_SEED = 0xFF8A8A90.toInt()
const val OXYGEN_RED_SEED = 0xFFEB0028.toInt()

fun isMonoSeed(seed: Int): Boolean = seed == MONO_SEED || seed == MONO_SILVER_SEED

val PRESET_COLORS = listOf(
    "Monochrome" to MONO_SEED,
    "Silver Mono" to MONO_SILVER_SEED,
    "OxygenOS Red" to OXYGEN_RED_SEED,
    "Crimson" to 0xFFD32F2F.toInt(),
    "Sunset" to 0xFFFF6D00.toInt(),
    "Amber Gold" to 0xFFFFB300.toInt(),
    "Sage" to 0xFF689F38.toInt(),
    "Emerald" to 0xFF2E7D32.toInt(),
    "Teal" to 0xFF00897B.toInt(),
    "Cyan" to 0xFF00ACC1.toInt(),
    "Cobalt Blue" to 0xFF1E88E5.toInt(),
    "Indigo" to 0xFF3F51B5.toInt(),
    "Purple" to 0xFF8E24AA.toInt(),
    "Rose" to 0xFFD81B60.toInt(),
    "Slate" to 0xFF546E7A.toInt(),
    "Coral" to 0xFFFF7043.toInt(),
    "Lime" to 0xFFC0CA33.toInt(),
    "Mint" to 0xFF4DB6AC.toInt(),
    "Turquoise" to 0xFF00BFA5.toInt(),
    "Sky Blue" to 0xFF29B6F6.toInt(),
    "Navy" to 0xFF283593.toInt(),
    "Lavender" to 0xFF9575CD.toInt(),
    "Plum" to 0xFF6A1B9A.toInt(),
    "Magenta" to 0xFFE91E63.toInt(),
    "Maroon" to 0xFF8E2430.toInt(),
    "Mocha" to 0xFF795548.toInt(),
    "Olive" to 0xFF827717.toInt()
)

val LocalCustomAppIcons = staticCompositionLocalOf<Map<String, String>> { emptyMap() }

private fun ColorScheme.withPureBlack(): ColorScheme = copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF0A0A0C),
    surfaceContainer = Color(0xFF121215),
    surfaceContainerHigh = Color(0xFF1B1B20),
    surfaceContainerHighest = Color(0xFF24242A)
)

/**
 * Uses the picked accent colour exactly as chosen (no Material tonal softening) on neutral,
 * untinted surfaces, so e.g. OxygenOS Red stays a true red instead of a pastel pink.
 */
/** White or near-black, whichever reads better on [bg]. */
private fun readableOn(bg: Color): Color {
    val dark = Color(0xFF141417)
    val l = bg.luminance()
    val vsWhite = 1.05f / (l + 0.05f)
    val vsDark = (l + 0.05f) / (dark.luminance() + 0.05f)
    return if (vsWhite >= vsDark) Color.White else dark
}

private fun exactAccentScheme(accent: Color, dark: Boolean): ColorScheme {
    val neutral = dynamicColorScheme(
        seedColor = Color(0xFF808080),
        isDark = dark,
        isAmoled = false,
        style = PaletteStyle.Monochrome
    )
    val onAccent = readableOn(accent)
    val container = accent.copy(alpha = if (dark) 0.34f else 0.22f).compositeOver(neutral.surface)
    val onContainer = if (dark) Color(0xFFF4F4F6) else Color(0xFF141417)
    return neutral.copy(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = container,
        onPrimaryContainer = onContainer,
        inversePrimary = accent,
        secondary = accent,
        onSecondary = onAccent,
        secondaryContainer = container,
        onSecondaryContainer = onContainer,
        tertiary = accent,
        onTertiary = onAccent,
        surfaceTint = Color.Transparent
    )
}

/** The full-colour scheme, kept for clock and icon previews shown inside monochrome menus. */
val LocalAccentColorScheme = staticCompositionLocalOf<ColorScheme?> { null }

private fun Color.toGrey(): Color {
    val g = 0.299f * red + 0.587f * green + 0.114f * blue
    return Color(g, g, g, alpha)
}

/** The scheme with every accent and tinted surface swapped for neutral greys. */
private fun ColorScheme.monochrome(dark: Boolean): ColorScheme {
    val neutral = copy(
        background = background.toGrey(),
        surface = surface.toGrey(),
        surfaceVariant = surfaceVariant.toGrey(),
        surfaceBright = surfaceBright.toGrey(),
        surfaceDim = surfaceDim.toGrey(),
        surfaceContainerLowest = surfaceContainerLowest.toGrey(),
        surfaceContainerLow = surfaceContainerLow.toGrey(),
        surfaceContainer = surfaceContainer.toGrey(),
        surfaceContainerHigh = surfaceContainerHigh.toGrey(),
        surfaceContainerHighest = surfaceContainerHighest.toGrey(),
        onSurface = onSurface.toGrey(),
        onSurfaceVariant = onSurfaceVariant.toGrey(),
        onBackground = onBackground.toGrey(),
        outline = outline.toGrey(),
        outlineVariant = outlineVariant.toGrey(),
        inverseSurface = inverseSurface.toGrey(),
        inverseOnSurface = inverseOnSurface.toGrey(),
        surfaceTint = Color.Transparent
    )
    return if (dark) {
        neutral.copy(
            primary = Color(0xFFF3F3F6),
            onPrimary = Color(0xFF121215),
            primaryContainer = Color(0xFF34343A),
            onPrimaryContainer = Color(0xFFF3F3F6),
            inversePrimary = Color(0xFF3A3A40),
            secondary = Color(0xFFD0D0D6),
            onSecondary = Color(0xFF1A1A1E),
            secondaryContainer = Color(0xFF34343A),
            onSecondaryContainer = Color(0xFFF3F3F6),
            tertiary = Color(0xFFD0D0D6),
            onTertiary = Color(0xFF1A1A1E),
            tertiaryContainer = Color(0xFF34343A),
            onTertiaryContainer = Color(0xFFF3F3F6)
        )
    } else {
        neutral.copy(
            primary = Color(0xFF18181B),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFE4E4E8),
            onPrimaryContainer = Color(0xFF18181B),
            inversePrimary = Color(0xFFD0D0D6),
            secondary = Color(0xFF3A3A40),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFE4E4E8),
            onSecondaryContainer = Color(0xFF18181B),
            tertiary = Color(0xFF3A3A40),
            onTertiary = Color.White,
            tertiaryContainer = Color(0xFFE4E4E8),
            onTertiaryContainer = Color(0xFF18181B)
        )
    }
}

/**
 * Wraps Settings and pop-up menus: in greys when "Monochrome menus" is on, otherwise unchanged.
 * Previews of the clock and status icons inside use [AccentTheme] to keep the real colours.
 */
@Composable
fun MenuTheme(content: @Composable () -> Unit) {
    val settings = LocalContext.current.launcherApp.settings
    val mono by settings.monochromeMenus.collectAsState()
    if (!mono || LocalAccentColorScheme.current != null) {
        content()
        return
    }
    val base = MaterialTheme.colorScheme
    val dark = base.surface.luminance() < 0.5f
    CompositionLocalProvider(LocalAccentColorScheme provides base) {
        // Built once per colour change, not on every redraw: a new colour scheme object makes
        // everything inside (all of Settings) redraw
        val monoScheme = remember(base, dark) { base.monochrome(dark) }
        MaterialTheme(colorScheme = monoScheme, typography = MaterialTheme.typography, content = content)
    }
}

/** Restores the accent colours inside a monochrome menu (clock and icon previews). */
@Composable
fun AccentTheme(content: @Composable () -> Unit) {
    val accent = LocalAccentColorScheme.current
    if (accent == null) {
        content()
    } else {
        MaterialTheme(colorScheme = accent, typography = MaterialTheme.typography, content = content)
    }
}

fun AppFontFamily.toComposeFontFamily(): FontFamily = when (this) {
    AppFontFamily.SYSTEM -> FontFamily.Default
    AppFontFamily.SANS -> FontFamily.SansSerif
    AppFontFamily.SERIF -> FontFamily.Serif
    AppFontFamily.MONO -> FontFamily.Monospace
}

private fun Typography.withFontFamily(fontFamily: FontFamily): Typography = copy(
    displayLarge = displayLarge.copy(fontFamily = fontFamily),
    displayMedium = displayMedium.copy(fontFamily = fontFamily),
    displaySmall = displaySmall.copy(fontFamily = fontFamily),
    headlineLarge = headlineLarge.copy(fontFamily = fontFamily),
    headlineMedium = headlineMedium.copy(fontFamily = fontFamily),
    headlineSmall = headlineSmall.copy(fontFamily = fontFamily),
    titleLarge = titleLarge.copy(fontFamily = fontFamily),
    titleMedium = titleMedium.copy(fontFamily = fontFamily),
    titleSmall = titleSmall.copy(fontFamily = fontFamily),
    bodyLarge = bodyLarge.copy(fontFamily = fontFamily),
    bodyMedium = bodyMedium.copy(fontFamily = fontFamily),
    bodySmall = bodySmall.copy(fontFamily = fontFamily),
    labelLarge = labelLarge.copy(fontFamily = fontFamily),
    labelMedium = labelMedium.copy(fontFamily = fontFamily),
    labelSmall = labelSmall.copy(fontFamily = fontFamily)
)

@Composable
fun rememberIsDarkTheme(settings: SettingsStore): Boolean {
    val mode by settings.themeMode.collectAsState()
    return when (mode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
}

@Composable
fun QuickLauncherTheme(
    settings: SettingsStore,
    content: @Composable () -> Unit
) {
    val ctx = LocalContext.current
    val dark = rememberIsDarkTheme(settings)
    val dynamic by settings.dynamicColor.collectAsState()
    val seed by settings.seedColor.collectAsState()
    val exactAccent by settings.exactAccentColors.collectAsState()
    val pureBlack by settings.pureBlack.collectAsState()
    val fontChoice by settings.fontFamily.collectAsState()
    val customAppIcons by settings.customAppIcons.collectAsState()

    var scheme = when {
        dynamic && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (dark) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        }
        else -> {
            val base = dynamicColorScheme(
                seedColor = Color(seed),
                isDark = dark,
                isAmoled = false,
                style = if (isMonoSeed(seed)) PaletteStyle.Monochrome else PaletteStyle.TonalSpot
            )
            if (exactAccent && !isMonoSeed(seed)) {
                exactAccentScheme(Color(seed), dark)
            } else if (seed == MONO_SILVER_SEED) {
                if (dark) {
                    base.copy(
                        primary = Color(0xFFB9B9C0),
                        onPrimary = Color(0xFF1A1A1E),
                        primaryContainer = Color(0xFF34343A),
                        onPrimaryContainer = Color(0xFFE6E6EA),
                        secondary = Color(0xFF9E9EA6),
                        onSecondary = Color(0xFF1A1A1E)
                    )
                } else {
                    base.copy(
                        primary = Color(0xFF5E5E66),
                        onPrimary = Color.White,
                        primaryContainer = Color(0xFFE8E8EC),
                        onPrimaryContainer = Color(0xFF2A2A30),
                        secondary = Color(0xFF75757D),
                        onSecondary = Color.White
                    )
                }
            } else if (seed == MONO_SEED) {
                if (dark) {
                    base.copy(
                        primary = Color(0xFFF3F3F6),
                        onPrimary = Color(0xFF121215),
                        primaryContainer = Color(0xFF2B2B30),
                        onPrimaryContainer = Color(0xFFF3F3F6),
                        secondary = Color(0xFFD0D0D6),
                        onSecondary = Color(0xFF1A1A1E)
                    )
                } else {
                    base.copy(
                        primary = Color(0xFF18181B),
                        onPrimary = Color.White,
                        primaryContainer = Color(0xFFE4E4E8),
                        onPrimaryContainer = Color(0xFF18181B),
                        secondary = Color(0xFF3A3A40),
                        onSecondary = Color.White
                    )
                }
            } else {
                base
            }
        }
    }
    if (dark && pureBlack) {
        scheme = scheme.withPureBlack()
    }

    val typography = MaterialTheme.typography.withFontFamily(fontChoice.toComposeFontFamily())

    CompositionLocalProvider(LocalCustomAppIcons provides customAppIcons) {
        MaterialTheme(
            colorScheme = scheme,
            typography = typography,
            content = content
        )
    }
}

data class IconBadgePalette(
    val themed: Boolean,
    val badgeColor: Color,
    val glyphColor: Color,
    val badgeArgb: Int,
    val glyphArgb: Int
)

@Composable
fun rememberIconBadgePalette(
    iconThemeStyle: com.quicklauncher.app.data.IconThemeStyle,
    legacyMonochrome: Boolean = false
): IconBadgePalette {
    val effective = if (iconThemeStyle != com.quicklauncher.app.data.IconThemeStyle.ORIGINAL) {
        iconThemeStyle
    } else if (legacyMonochrome) {
        com.quicklauncher.app.data.IconThemeStyle.PASTEL
    } else {
        com.quicklauncher.app.data.IconThemeStyle.ORIGINAL
    }

    val cs = MaterialTheme.colorScheme
    val (badgeColor, glyphColor) = when (effective) {
        com.quicklauncher.app.data.IconThemeStyle.ORIGINAL -> cs.surfaceContainerHigh.copy(alpha = 0.78f) to cs.primary
        com.quicklauncher.app.data.IconThemeStyle.PASTEL -> cs.primaryContainer to cs.onPrimaryContainer
        com.quicklauncher.app.data.IconThemeStyle.VIVID -> cs.primary to cs.onPrimary
        com.quicklauncher.app.data.IconThemeStyle.DARK_SLATE -> Color(0xFF1D202A) to cs.primary
        com.quicklauncher.app.data.IconThemeStyle.FROSTED -> cs.surfaceVariant.copy(alpha = 0.62f) to cs.onSurface
        com.quicklauncher.app.data.IconThemeStyle.GLYPH_ONLY -> Color.Transparent to cs.onBackground.copy(alpha = 0.92f)
    }

    return IconBadgePalette(
        themed = effective != com.quicklauncher.app.data.IconThemeStyle.ORIGINAL,
        badgeColor = badgeColor,
        glyphColor = glyphColor,
        badgeArgb = if (badgeColor == Color.Transparent) android.graphics.Color.TRANSPARENT else badgeColor.toArgb(),
        glyphArgb = glyphColor.toArgb()
    )
}

fun iconShapeToComposeShape(iconShape: com.quicklauncher.app.data.IconShape): androidx.compose.ui.graphics.Shape =
    when (iconShape) {
        com.quicklauncher.app.data.IconShape.CIRCLE -> androidx.compose.foundation.shape.CircleShape
        com.quicklauncher.app.data.IconShape.SQUARE -> androidx.compose.foundation.shape.RoundedCornerShape(20)
        com.quicklauncher.app.data.IconShape.TEARDROP -> androidx.compose.foundation.shape.RoundedCornerShape(
            topStartPercent = 50,
            topEndPercent = 50,
            bottomStartPercent = 50,
            bottomEndPercent = 16
        )
        com.quicklauncher.app.data.IconShape.PEBBLE -> androidx.compose.foundation.shape.RoundedCornerShape(
            topStartPercent = 48,
            topEndPercent = 34,
            bottomStartPercent = 24,
            bottomEndPercent = 46
        )
        com.quicklauncher.app.data.IconShape.HEXAGON -> androidx.compose.foundation.shape.GenericShape { size, _ ->
            val cx = size.width / 2f
            val cy = size.height / 2f
            val rad = size.minDimension * 0.48f
            for (i in 0 until 6) {
                val angle = Math.toRadians((60 * i - 30).toDouble())
                val px = cx + (rad * kotlin.math.cos(angle)).toFloat()
                val py = cy + (rad * kotlin.math.sin(angle)).toFloat()
                if (i == 0) moveTo(px, py) else lineTo(px, py)
            }
            close()
        }
        com.quicklauncher.app.data.IconShape.DIAMOND -> androidx.compose.foundation.shape.GenericShape { size, _ ->
            val cx = size.width / 2f
            val cy = size.height / 2f
            val m = size.minDimension * 0.04f
            moveTo(cx, m)
            lineTo(size.width - m, cy)
            lineTo(cx, size.height - m)
            lineTo(m, cy)
            close()
        }
        else -> androidx.compose.foundation.shape.RoundedCornerShape(28)
    }

@Composable
fun LazyAppIcon(
    app: AppEntry,
    iconLoader: IconLoader,
    packPackage: String,
    size: Dp,
    modifier: Modifier = Modifier,
    monochromeTint: Boolean = false,
    iconThemeStyle: com.quicklauncher.app.data.IconThemeStyle = com.quicklauncher.app.data.IconThemeStyle.ORIGINAL,
    iconShape: com.quicklauncher.app.data.IconShape = com.quicklauncher.app.data.IconShape.DEFAULT
) {
    val px = with(LocalDensity.current) { size.roundToPx() }.coerceIn(32, 160)
    val palette = rememberIconBadgePalette(iconThemeStyle, monochromeTint)
    val surfaceArgb = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.86f).toArgb()
    val customSpec = LocalCustomAppIcons.current[app.componentKey].orEmpty()

    val bitmap by produceState<ImageBitmap?>(
        initialValue = if (palette.themed || iconShape != com.quicklauncher.app.data.IconShape.DEFAULT) {
            iconLoader.peekStyled(
                app.componentKey, packPackage, iconShape, palette.themed, palette.badgeArgb, palette.glyphArgb, surfaceArgb, customSpec
            )
        } else {
            iconLoader.peek(app.componentKey, packPackage, customSpec)
        },
        key1 = app.componentKey,
        key2 = "$packPackage|$customSpec",
        key3 = "$px|${palette.themed}|${iconShape.code}|${palette.badgeArgb}|${palette.glyphArgb}|$surfaceArgb"
    ) {
        value = iconLoader.loadStyledIcon(
            entry = app,
            packPackage = packPackage,
            shape = iconShape,
            monochrome = palette.themed,
            badgeArgb = palette.badgeArgb,
            glyphArgb = palette.glyphArgb,
            surfaceArgb = surfaceArgb,
            sizePx = px,
            customSpec = customSpec
        )
    }

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        bitmap?.let { bmp ->
            Image(
                bitmap = bmp,
                contentDescription = null,
                modifier = Modifier.size(size)
            )
        }
    }
}

@Composable
fun LazyPackDrawableIcon(
    drawableName: String,
    iconLoader: IconLoader,
    packPackage: String,
    size: Dp,
    modifier: Modifier = Modifier,
    monochromeTint: Boolean = false,
    iconThemeStyle: com.quicklauncher.app.data.IconThemeStyle = com.quicklauncher.app.data.IconThemeStyle.ORIGINAL,
    iconShape: com.quicklauncher.app.data.IconShape = com.quicklauncher.app.data.IconShape.DEFAULT
): Boolean {
    val px = with(LocalDensity.current) { size.roundToPx() }.coerceIn(32, 160)
    val palette = rememberIconBadgePalette(iconThemeStyle, monochromeTint)
    val surfaceArgb = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.86f).toArgb()

    val bitmap by produceState<ImageBitmap?>(
        initialValue = iconLoader.peekPackDrawable(
            packPackage, drawableName, iconShape, palette.themed, palette.badgeArgb, palette.glyphArgb, surfaceArgb
        ),
        key1 = drawableName,
        key2 = packPackage,
        key3 = "$px|${palette.themed}|${iconShape.code}|${palette.badgeArgb}|${palette.glyphArgb}|$surfaceArgb"
    ) {
        value = iconLoader.loadPackDrawable(
            packPackage = packPackage,
            drawableName = drawableName,
            shape = iconShape,
            monochrome = palette.themed,
            badgeArgb = palette.badgeArgb,
            glyphArgb = palette.glyphArgb,
            surfaceArgb = surfaceArgb,
            sizePx = px
        )
    }

    val bmp = bitmap
    return if (bmp != null) {
        Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
            Image(
                bitmap = bmp,
                contentDescription = null,
                modifier = Modifier.size(size)
            )
        }
        true
    } else {
        false
    }
}

@Composable
fun LazyFolderIcon(
    folder: HomeFolder,
    iconLoader: IconLoader?,
    packPackage: String,
    size: Dp,
    modifier: Modifier = Modifier,
    monochromeTint: Boolean = false,
    iconThemeStyle: com.quicklauncher.app.data.IconThemeStyle = com.quicklauncher.app.data.IconThemeStyle.ORIGINAL,
    iconShape: com.quicklauncher.app.data.IconShape = com.quicklauncher.app.data.IconShape.DEFAULT
) {
    val palette = rememberIconBadgePalette(iconThemeStyle, monochromeTint)
    val badgeShape = iconShapeToComposeShape(iconShape)
    val glyphVec = folderGlyphVector(folder.iconGlyph)
    val hasPackSpec = folder.iconPackDrawable.contains(':') || packPackage.isNotBlank()
    val hasPackIcon = folder.iconPackDrawable.isNotBlank() && hasPackSpec && iconLoader != null

    val loaded = if (hasPackIcon) {
        LazyPackDrawableIcon(
            drawableName = folder.iconPackDrawable,
            iconLoader = iconLoader!!,
            packPackage = packPackage,
            size = size,
            modifier = modifier,
            monochromeTint = monochromeTint,
            iconThemeStyle = iconThemeStyle,
            iconShape = iconShape
        )
    } else false

    if (!loaded) {
        Surface(
            shape = badgeShape,
            color = palette.badgeColor,
            modifier = modifier.size(size)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = glyphVec,
                    contentDescription = folder.name,
                    tint = palette.glyphColor,
                    modifier = Modifier.size(size * 0.58f)
                )
            }
        }
    }
}
