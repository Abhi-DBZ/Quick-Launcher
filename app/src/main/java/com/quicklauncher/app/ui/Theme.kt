package com.quicklauncher.app.ui

import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamicColorScheme
import com.quicklauncher.app.core.IconLoader
import com.quicklauncher.app.data.AppEntry
import com.quicklauncher.app.data.AppFontFamily
import com.quicklauncher.app.data.SettingsStore
import com.quicklauncher.app.data.ThemeMode

val PRESET_COLORS = listOf(
    "Monochrome" to 0xFF808080.toInt(),
    "Indigo" to 0xFF3F51B5.toInt(),
    "Blue" to 0xFF1E88E5.toInt(),
    "Teal" to 0xFF00897B.toInt(),
    "Green" to 0xFF43A047.toInt(),
    "Amber" to 0xFFFFB300.toInt(),
    "Coral" to 0xFFFF7043.toInt(),
    "Rose" to 0xFFD81B60.toInt(),
    "Purple" to 0xFF8E24AA.toInt(),
    "Slate" to 0xFF546E7A.toInt(),
)

const val MONO_SEED = 0xFF808080.toInt()

private fun ColorScheme.withPureBlack(): ColorScheme = copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF0A0A0C),
    surfaceContainer = Color(0xFF121215),
    surfaceContainerHigh = Color(0xFF1B1B20),
    surfaceContainerHighest = Color(0xFF24242A)
)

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
    val pureBlack by settings.pureBlack.collectAsState()
    val fontChoice by settings.fontFamily.collectAsState()

    var scheme = when {
        dynamic && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (dark) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        }
        else -> {
            dynamicColorScheme(
                seedColor = Color(seed),
                isDark = dark,
                isAmoled = false,
                style = if (seed == MONO_SEED) PaletteStyle.Monochrome else PaletteStyle.TonalSpot
            )
        }
    }
    if (dark && pureBlack) {
        scheme = scheme.withPureBlack()
    }

    val typography = MaterialTheme.typography.withFontFamily(fontChoice.toComposeFontFamily())

    MaterialTheme(
        colorScheme = scheme,
        typography = typography,
        content = content
    )
}

@Composable
fun LazyAppIcon(
    app: AppEntry,
    iconLoader: IconLoader,
    packPackage: String,
    size: Dp,
    modifier: Modifier = Modifier,
    monochromeTint: Boolean = false,
    iconShape: com.quicklauncher.app.data.IconShape = com.quicklauncher.app.data.IconShape.DEFAULT
) {
    val px = with(LocalDensity.current) { size.roundToPx() }.coerceIn(32, 160)
    val badgeArgb = MaterialTheme.colorScheme.primary.toArgb()
    val glyphArgb = MaterialTheme.colorScheme.onPrimary.toArgb()
    val surfaceArgb = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.86f).toArgb()

    val bitmap by produceState<ImageBitmap?>(
        initialValue = if (monochromeTint || iconShape != com.quicklauncher.app.data.IconShape.DEFAULT) {
            iconLoader.peekStyled(
                app.componentKey, packPackage, iconShape, monochromeTint, badgeArgb, glyphArgb, surfaceArgb
            )
        } else {
            iconLoader.peek(app.componentKey, packPackage)
        },
        key1 = app.componentKey,
        key2 = packPackage,
        key3 = "$px|$monochromeTint|${iconShape.code}|$badgeArgb|$glyphArgb|$surfaceArgb"
    ) {
        value = iconLoader.loadStyledIcon(
            entry = app,
            packPackage = packPackage,
            shape = iconShape,
            monochrome = monochromeTint,
            badgeArgb = badgeArgb,
            glyphArgb = glyphArgb,
            surfaceArgb = surfaceArgb,
            sizePx = px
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
