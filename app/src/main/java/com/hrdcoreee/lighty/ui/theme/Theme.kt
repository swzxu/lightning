package com.hrdcoreee.lighty.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

/** User-selectable app appearance. */
enum class ThemeMode { AUTO, LIGHT, DARK, AMOLED }

internal val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest,
    surfaceDim = DarkSurfaceDim,
    surfaceBright = DarkSurfaceBright,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = DarkError,
    onError = DarkOnError,
)

internal val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest,
    surfaceDim = LightSurfaceDim,
    surfaceBright = LightSurfaceBright,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = LightError,
    onError = LightOnError,
)

// ---- Canonical Material Design 1 (Android 5.0 Lollipop, 2014) ----------
val Material1ColorScheme = lightColorScheme(
    primary = Color(0xFF3F51B5),          // Indigo 500 (Canonical Material 1 Primary)
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF303F9F), // Indigo 700 (Status Bar / Dark variant)
    onPrimaryContainer = Color(0xFFFFFFFF),
    secondary = Color(0xFFFF4081),        // Pink A200 (Canonical Material 1 Accent / FAB)
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFF80AB),
    onSecondaryContainer = Color(0xFF880E4F),
    tertiary = Color(0xFF009688),         // Teal 500
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFECEFF1),       // Material Grey 100 paper canvas
    onBackground = Color(0xFF212121),     // 87% black high emphasis
    surface = Color(0xFFFFFFFF),          // 100% pure flat white paper
    onSurface = Color(0xFF212121),
    surfaceVariant = Color(0xFFECEFF1),
    onSurfaceVariant = Color(0xFF757575), // 54% black secondary text
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFFFFFFF),
    surfaceContainerHighest = Color(0xFFF5F5F5),
    surfaceDim = Color(0xFFE0E0E0),
    surfaceBright = Color(0xFFFFFFFF),
    outline = Color(0xFFBDBDBD),          // 12% black / grey 400
    outlineVariant = Color(0xFFE0E0E0),
    error = Color(0xFFF44336),            // Red 500
    onError = Color(0xFFFFFFFF)
)

val LocalMaterial1Mode = androidx.compose.runtime.staticCompositionLocalOf { false }

@Composable
fun appCardShape(normalRadius: androidx.compose.ui.unit.Dp = 24.dp): androidx.compose.foundation.shape.RoundedCornerShape {
    return if (LocalMaterial1Mode.current) {
        androidx.compose.foundation.shape.RoundedCornerShape(2.dp) // Strictly 2dp per 2014 guideline
    } else {
        androidx.compose.foundation.shape.RoundedCornerShape(normalRadius)
    }
}

private val Material1Shapes = androidx.compose.material3.Shapes(
    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(2.dp),
    small = androidx.compose.foundation.shape.RoundedCornerShape(2.dp),
    medium = androidx.compose.foundation.shape.RoundedCornerShape(2.dp),
    large = androidx.compose.foundation.shape.RoundedCornerShape(2.dp),
    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(2.dp)
)

private val Material3Shapes = androidx.compose.material3.Shapes(
    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(4.dp),
    small = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
    medium = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
    large = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(28.dp)
)

@Composable
fun LightyTheme(
    themeMode: ThemeMode = ThemeMode.AUTO,
    dynamicColor: Boolean = true,
    palette: ThemePalette = ThemePalette.PURPLE,
    material1Enabled: Boolean = false,
    content: @Composable () -> Unit
) {
    // In genuine Material Design 1 (2014), there is NO dark theme or AMOLED mode.
    // It is strictly the pure light paper canvas (#ECEFF1) with white cards and Indigo/Pink.
    val darkTheme = if (material1Enabled) {
        false
    } else {
        when (themeMode) {
            ThemeMode.AUTO -> isSystemInDarkTheme()
            ThemeMode.LIGHT -> false
            ThemeMode.DARK, ThemeMode.AMOLED -> true
        }
    }

    val context = LocalContext.current

    val colorScheme = if (material1Enabled) {
        Material1ColorScheme
    } else {
        val baseScheme = when {
            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }
            palette == ThemePalette.WALLPAPER -> {
                val extracted = WallpaperColorExtractor.extract(context)
                if (extracted != null) {
                    colorSchemeFromSeed(extracted, darkTheme)
                } else {
                    palette.getColorScheme(darkTheme)
                }
            }
            else -> {
                palette.getColorScheme(darkTheme)
            }
        }

        if (themeMode == ThemeMode.AMOLED) {
            baseScheme.copy(
                background = Color(0xFF000000),
                surface = Color(0xFF000000),
                surfaceDim = Color(0xFF000000),
                surfaceBright = Color(0xFF222228),
                surfaceVariant = Color(0xFF16161C),
                surfaceContainerLowest = Color(0xFF000000),
                surfaceContainerLow = Color(0xFF0A0A0E),
                surfaceContainer = Color(0xFF121217),
                surfaceContainerHigh = Color(0xFF1A1A22),
                surfaceContainerHighest = Color(0xFF24242E),
                outlineVariant = Color(0xFF2A2A36),
            )
        } else {
            baseScheme
        }
    }

    // Keep the system bars (status bar) in sync with the active scheme.
    // In Material 1: Status bar is Primary 700 (Indigo 700) with crisp white system icons.
    val view = LocalView.current
    if (!view.isInEditMode) {
        DisposableEffect(colorScheme, material1Enabled) {
            val window = (view.context as Activity).window
            if (material1Enabled) {
                window.statusBarColor = Color(0xFF303F9F).toArgb() // Indigo 700
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
            } else {
                window.statusBarColor = colorScheme.surface.toArgb()
                WindowCompat.getInsetsController(window, view)
                    .isAppearanceLightStatusBars = colorScheme.surface.luminance() > 0.5f
            }
            onDispose {}
        }
    }

    androidx.compose.runtime.CompositionLocalProvider(LocalMaterial1Mode provides material1Enabled) {
        MaterialTheme(
            colorScheme = colorScheme,
            shapes = if (material1Enabled) Material1Shapes else Material3Shapes,
            typography = if (material1Enabled) Material1Typography else Typography,
            content = content
        )
    }
}
