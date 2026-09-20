package com.hrdcoreee.lighty.ui.theme

import android.annotation.SuppressLint
import android.app.WallpaperManager
import android.content.Context
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.ColorUtils

// ---- Dark scheme (default look for a light-control app) -------------------
val DarkPrimary = Color(0xFFB9A6FF)
val DarkOnPrimary = Color(0xFF2A0E6B)
val DarkPrimaryContainer = Color(0xFF4A31A6)
val DarkOnPrimaryContainer = Color(0xFFE9DDFF)

val DarkSecondary = Color(0xFF66E4EE)
val DarkOnSecondary = Color(0xFF00363B)
val DarkSecondaryContainer = Color(0xFF00505A)
val DarkOnSecondaryContainer = Color(0xFFA6F5FF)

val DarkTertiary = Color(0xFFFFB0CB)
val DarkOnTertiary = Color(0xFF5E1133)
val DarkTertiaryContainer = Color(0xFF7C2949)
val DarkOnTertiaryContainer = Color(0xFFFFD9E2)

val DarkBackground = Color(0xFF0E0C16)
val DarkOnBackground = Color(0xFFE7E1EC)
val DarkSurface = Color(0xFF141221)
val DarkOnSurface = Color(0xFFE7E1EC)
val DarkSurfaceVariant = Color(0xFF48454F)
val DarkOnSurfaceVariant = Color(0xFFCAC4D0)
val DarkSurfaceContainerLowest = Color(0xFF0F0D17)
val DarkSurfaceContainerLow = Color(0xFF171523)
val DarkSurfaceContainer = Color(0xFF1B1928)
val DarkSurfaceContainerHigh = Color(0xFF262336)
val DarkSurfaceContainerHighest = Color(0xFF302D41)
val DarkSurfaceDim = Color(0xFF141221)
val DarkSurfaceBright = Color(0xFF3A364B)
val DarkOutline = Color(0xFF938F99)
val DarkOutlineVariant = Color(0xFF48454F)
val DarkError = Color(0xFFFFB4AB)
val DarkOnError = Color(0xFF690005)

// ---- Light scheme ---------------------------------------------------------
val LightPrimary = Color(0xFF5B3DDD)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFE9DDFF)
val LightOnPrimaryContainer = Color(0xFF1C0062)

val LightSecondary = Color(0xFF006874)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFF97F0FF)
val LightOnSecondaryContainer = Color(0xFF001F24)

val LightTertiary = Color(0xFF9B4060)
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFFFD9E2)
val LightOnTertiaryContainer = Color(0xFF3E001D)

val LightBackground = Color(0xFFFDF7FF)
val LightOnBackground = Color(0xFF1C1B1F)
val LightSurface = Color(0xFFFDF7FF)
val LightOnSurface = Color(0xFF1C1B1F)
val LightSurfaceVariant = Color(0xFFE7E0EB)
val LightOnSurfaceVariant = Color(0xFF49454E)
val LightSurfaceContainerLowest = Color(0xFFFFFFFF)
val LightSurfaceContainerLow = Color(0xFFF8F2FA)
val LightSurfaceContainer = Color(0xFFF3EDF7)
val LightSurfaceContainerHigh = Color(0xFFECE6F0)
val LightSurfaceContainerHighest = Color(0xFFE6E0E9)
val LightSurfaceDim = Color(0xFFDED8E1)
val LightSurfaceBright = Color(0xFFFDF7FF)
val LightOutline = Color(0xFF7A757F)
val LightOutlineVariant = Color(0xFFCAC4D0)
val LightError = Color(0xFFBA1A1A)
val LightOnError = Color(0xFFFFFFFF)

enum class ThemePalette(val id: String, val previewColor: Color) {
    PURPLE("purple", Color(0xFF9E86FF)),
    BLUE("blue", Color(0xFF4C8DF5)),
    GREEN("green", Color(0xFF5DBB63)),
    ORANGE("orange", Color(0xFFFF8B3D)),
    PINK("pink", Color(0xFFFF6584)),
    TEAL("teal", Color(0xFF26B6AC)),
    WALLPAPER("wallpaper", Color(0xFF8E8D93));

    fun getColorScheme(darkTheme: Boolean): ColorScheme {
        return when (this) {
            PURPLE -> if (darkTheme) DarkColorScheme else LightColorScheme
            else -> colorSchemeFromSeed(previewColor, darkTheme)
        }
    }

    companion object {
        fun fromId(id: String?): ThemePalette =
            entries.firstOrNull { it.id == id } ?: PURPLE
    }
}

object WallpaperColorExtractor {
    @SuppressLint("MissingPermission")
    fun extract(context: Context): Color? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            val wpManager = context.getSystemService(WallpaperManager::class.java) ?: return null
            val colors = runCatching { wpManager.getWallpaperColors(WallpaperManager.FLAG_SYSTEM) }.getOrNull()
            val primary = colors?.primaryColor?.toArgb()
            if (primary != null) return Color(primary)
        }
        return null
    }

    fun isSupported(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1
}

fun colorSchemeFromSeed(seed: Color, darkTheme: Boolean): ColorScheme {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(seed.toArgb(), hsv)
    val h = hsv[0]
    val s = hsv[1].coerceIn(0.25f, 0.95f)

    return if (darkTheme) {
        val primary = Color.hsv(h, (s * 0.50f).coerceIn(0.28f, 0.45f), 0.96f)
        val onPrimary = Color.hsv(h, 0.85f, 0.20f)
        val primaryContainer = Color.hsv(h, (s * 0.70f).coerceIn(0.40f, 0.65f), 0.38f)
        val onPrimaryContainer = Color.hsv(h, 0.12f, 0.98f)

        val secHue = (h + 15f) % 360f
        val secondary = Color.hsv(secHue, 0.28f, 0.90f)
        val onSecondary = Color.hsv(secHue, 0.80f, 0.20f)
        val secondaryContainer = Color.hsv(secHue, 0.45f, 0.35f)
        val onSecondaryContainer = Color.hsv(secHue, 0.12f, 0.96f)

        val tertHue = (h + 45f) % 360f
        val tertiary = Color.hsv(tertHue, 0.30f, 0.92f)
        val onTertiary = Color.hsv(tertHue, 0.80f, 0.20f)
        val tertiaryContainer = Color.hsv(tertHue, 0.50f, 0.38f)
        val onTertiaryContainer = Color.hsv(tertHue, 0.12f, 0.96f)

        val neutralSat = (s * 0.12f).coerceIn(0.04f, 0.08f)
        val neutralVariantSat = (s * 0.18f).coerceIn(0.07f, 0.14f)

        val background = Color.hsv(h, neutralSat, 0.08f)
        val surface = Color.hsv(h, neutralSat, 0.11f)
        val surfaceContainerLowest = Color.hsv(h, neutralSat, 0.06f)
        val surfaceContainerLow = Color.hsv(h, neutralSat + 0.01f, 0.13f)
        val surfaceContainer = Color.hsv(h, neutralSat + 0.02f, 0.16f)
        val surfaceContainerHigh = Color.hsv(h, neutralSat + 0.03f, 0.20f)
        val surfaceContainerHighest = Color.hsv(h, neutralSat + 0.04f, 0.24f)
        val surfaceDim = Color.hsv(h, neutralSat, 0.09f)
        val surfaceBright = Color.hsv(h, neutralSat + 0.02f, 0.28f)
        val surfaceVariant = Color.hsv(h, neutralVariantSat, 0.28f)
        val onBackground = Color.hsv(h, 0.04f, 0.93f)
        val onSurface = Color.hsv(h, 0.04f, 0.93f)
        val onSurfaceVariant = Color.hsv(h, 0.08f, 0.80f)
        val outline = Color.hsv(h, neutralVariantSat, 0.55f)
        val outlineVariant = Color.hsv(h, neutralVariantSat, 0.30f)

        darkColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            secondary = secondary,
            onSecondary = onSecondary,
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = onSecondaryContainer,
            tertiary = tertiary,
            onTertiary = onTertiary,
            tertiaryContainer = tertiaryContainer,
            onTertiaryContainer = onTertiaryContainer,
            background = background,
            onBackground = onBackground,
            surface = surface,
            onSurface = onSurface,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = onSurfaceVariant,
            surfaceContainerLowest = surfaceContainerLowest,
            surfaceContainerLow = surfaceContainerLow,
            surfaceContainer = surfaceContainer,
            surfaceContainerHigh = surfaceContainerHigh,
            surfaceContainerHighest = surfaceContainerHighest,
            surfaceDim = surfaceDim,
            surfaceBright = surfaceBright,
            outline = outline,
            outlineVariant = outlineVariant,
            error = Color(0xFFFFB4AB),
            onError = Color(0xFF690005)
        )
    } else {
        val primary = Color.hsv(h, s.coerceIn(0.65f, 0.88f), 0.65f)
        val onPrimary = Color.White
        val primaryContainer = Color.hsv(h, 0.16f, 0.95f)
        val onPrimaryContainer = Color.hsv(h, 0.95f, 0.20f)

        val secHue = (h + 15f) % 360f
        val secondary = Color.hsv(secHue, 0.45f, 0.50f)
        val onSecondary = Color.White
        val secondaryContainer = Color.hsv(secHue, 0.16f, 0.93f)
        val onSecondaryContainer = Color.hsv(secHue, 0.90f, 0.20f)

        val tertHue = (h + 45f) % 360f
        val tertiary = Color.hsv(tertHue, 0.45f, 0.55f)
        val onTertiary = Color.White
        val tertiaryContainer = Color.hsv(tertHue, 0.16f, 0.93f)
        val onTertiaryContainer = Color.hsv(tertHue, 0.90f, 0.20f)

        val neutralLightSat = (s * 0.08f).coerceIn(0.02f, 0.05f)
        val background = Color.hsv(h, neutralLightSat, 0.99f)
        val surface = Color.hsv(h, neutralLightSat, 0.99f)
        val surfaceContainerLowest = Color.White
        val surfaceContainerLow = Color.hsv(h, neutralLightSat, 0.97f)
        val surfaceContainer = Color.hsv(h, neutralLightSat + 0.02f, 0.94f)
        val surfaceContainerHigh = Color.hsv(h, neutralLightSat + 0.03f, 0.91f)
        val surfaceContainerHighest = Color.hsv(h, neutralLightSat + 0.04f, 0.88f)
        val surfaceDim = Color.hsv(h, neutralLightSat + 0.02f, 0.87f)
        val surfaceBright = Color.hsv(h, neutralLightSat, 0.99f)
        val surfaceVariant = Color.hsv(h, 0.10f, 0.90f)
        val onBackground = Color.hsv(h, 0.10f, 0.12f)
        val onSurface = Color.hsv(h, 0.10f, 0.12f)
        val onSurfaceVariant = Color.hsv(h, 0.12f, 0.32f)
        val outline = Color.hsv(h, 0.10f, 0.50f)
        val outlineVariant = Color.hsv(h, 0.06f, 0.80f)

        lightColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            secondary = secondary,
            onSecondary = onSecondary,
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = onSecondaryContainer,
            tertiary = tertiary,
            onTertiary = onTertiary,
            tertiaryContainer = tertiaryContainer,
            onTertiaryContainer = onTertiaryContainer,
            background = background,
            onBackground = onBackground,
            surface = surface,
            onSurface = onSurface,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = onSurfaceVariant,
            surfaceContainerLowest = surfaceContainerLowest,
            surfaceContainerLow = surfaceContainerLow,
            surfaceContainer = surfaceContainer,
            surfaceContainerHigh = surfaceContainerHigh,
            surfaceContainerHighest = surfaceContainerHighest,
            surfaceDim = surfaceDim,
            surfaceBright = surfaceBright,
            outline = outline,
            outlineVariant = outlineVariant,
            error = Color(0xFFBA1A1A),
            onError = Color(0xFFFFFFFF)
        )
    }
}

/**
 * Adapts strip HSV color for system UI tiles (Device Controls) and widgets,
 * ensuring high contrast with light/white text, never blindingly acidic, and never washed out.
 */
fun getSafeTileAccentColor(hue: Float, saturation: Float, value: Float): Int {
    // 1. If white / near-white (low saturation), use warm golden amber glowing light
    if (saturation < 0.25f) {
        return android.graphics.Color.HSVToColor(floatArrayOf(38f, 0.85f, 0.78f))
    }

    // 2. Adjust saturation and value to keep color recognizable without being neon / blinding
    val sat = saturation.coerceAtLeast(0.82f)

    // Hue-dependent maximum brightness (yellow and cyan have highest perceived luminance)
    val maxVal = when (hue) {
        in 45f..85f -> 0.65f   // Yellow / Lime
        in 85f..195f -> 0.58f  // Green / Cyan / Aqua
        in 35f..45f -> 0.72f   // Warm Amber
        else -> 0.80f          // Red, Blue, Purple
    }
    val targetVal = value.coerceIn(0.40f, maxVal)

    var color = android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, targetVal))

    // 3. Strict luminance check: ensure relative luminance <= 0.36
    // so that white / light yellow / theme text on top is always 100% sharp and readable
    var lum = ColorUtils.calculateLuminance(color)
    var currentV = targetVal
    while (lum > 0.36 && currentV > 0.25f) {
        currentV -= 0.04f
        color = android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, currentV))
        lum = ColorUtils.calculateLuminance(color)
    }

    return color
}

