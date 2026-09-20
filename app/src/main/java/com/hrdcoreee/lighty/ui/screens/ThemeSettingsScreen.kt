package com.hrdcoreee.lighty.ui.screens

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import com.hrdcoreee.lighty.ui.components.AppIcons
import com.hrdcoreee.lighty.ui.components.AppSwitch
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hrdcoreee.lighty.i18n.LocalStrings
import com.hrdcoreee.lighty.i18n.Strings
import com.hrdcoreee.lighty.ui.theme.LocalMaterial1Mode
import com.hrdcoreee.lighty.ui.theme.ThemeMode
import com.hrdcoreee.lighty.ui.theme.ThemePalette
import com.hrdcoreee.lighty.ui.theme.WallpaperColorExtractor
import com.hrdcoreee.lighty.ui.theme.appCardShape

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeSettingsScreen(
    themeMode: ThemeMode,
    dynamicColor: Boolean,
    palette: ThemePalette,
    material1Enabled: Boolean = false,
    onMaterial1Change: (Boolean) -> Unit = {},
    onBack: () -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onPaletteChange: (ThemePalette) -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalStrings.current
    val context = LocalContext.current

    val isMaterial1 = LocalMaterial1Mode.current

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(s.appearanceSettings, fontWeight = if (isMaterial1) FontWeight.Medium else FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            AppIcons.ArrowBack,
                            contentDescription = s.settingsCd,
                            tint = if (isMaterial1) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = if (isMaterial1) {
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White,
                        actionIconContentColor = Color.White
                    )
                } else {
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer
                    )
                },
                modifier = if (isMaterial1) Modifier.shadow(4.dp) else Modifier
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Material Design 1 Easter Egg toggle
            if (material1Enabled) {
                ThemeSettingsSection(title = s.material1Title) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                s.material1Title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                s.material1Desc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(16.dp))
                        AppSwitch(
                            checked = true,
                            onCheckedChange = { onMaterial1Change(it) }
                        )
                    }
                }
            } else {
                // Mode selection (Auto, Light, Dark, Full AMOLED) - only in M3!
                ThemeSettingsSection(title = s.displayModeSection) {
                    ThemeMode.entries.forEach { mode ->
                        ThemeOptionRow(
                            label = when (mode) {
                                ThemeMode.AUTO -> s.themeAuto
                                ThemeMode.LIGHT -> s.themeLight
                                ThemeMode.DARK -> s.themeDark
                                ThemeMode.AMOLED -> s.themeAmoled
                            },
                            selected = themeMode == mode,
                            onClick = { onThemeChange(mode) }
                        )
                    }
                }

                // Material You Dynamic Colors (Android 12+)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    ThemeSettingsSection(title = s.dynamicColorTitle) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    s.dynamicColorTitle,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    s.dynamicColorDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.width(16.dp))
                            AppSwitch(checked = dynamicColor, onCheckedChange = onDynamicColorChange)
                        }
                    }
                }

                // Custom Accent Palettes (shown when dynamic color is disabled or on Android < 12)
                AnimatedVisibility(visible = !dynamicColor || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                    ThemeSettingsSection(title = s.paletteSection) {
                        val extractedWallpaperColor = remember {
                            WallpaperColorExtractor.extract(context)
                        }

                        val availablePalettes = remember {
                            ThemePalette.entries.filter { p ->
                                if (p == ThemePalette.WALLPAPER) WallpaperColorExtractor.isSupported()
                                else true
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            availablePalettes.forEach { p ->
                                val swatchColor = if (p == ThemePalette.WALLPAPER && extractedWallpaperColor != null) {
                                    extractedWallpaperColor
                                } else {
                                    p.previewColor
                                }
                                PaletteSwatch(
                                    palette = p,
                                    previewColor = swatchColor,
                                    name = paletteName(p, s),
                                    selected = palette == p,
                                    onClick = { onPaletteChange(p) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeOptionRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(appCardShape(12.dp))
            .selectable(selected = selected, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(Modifier.width(12.dp))
        Text(
            label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Composable
private fun ThemeSettingsSection(title: String, content: @Composable () -> Unit) {
    val isMaterial1 = LocalMaterial1Mode.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = if (isMaterial1) title.uppercase() else title,
            style = if (isMaterial1) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
        )
        Surface(
            shape = appCardShape(24.dp),
            color = if (isMaterial1) Color.White else MaterialTheme.colorScheme.surfaceContainerLow,
            shadowElevation = if (isMaterial1) 2.dp else 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                content()
            }
        }
    }
}

@Composable
private fun PaletteSwatch(
    palette: ThemePalette,
    previewColor: Color,
    name: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(previewColor)
                .then(
                    if (selected) {
                        Modifier.border(3.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
                    } else {
                        Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f), CircleShape)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                val onPreview = if (previewColor.luminance() > 0.5f) Color.Black else Color.White
                Icon(
                    AppIcons.Check,
                    contentDescription = null,
                    tint = onPreview,
                    modifier = Modifier.size(26.dp)
                )
            } else if (palette == ThemePalette.WALLPAPER) {
                val onPreview = if (previewColor.luminance() > 0.5f) Color.Black else Color.White
                Icon(
                    AppIcons.Wallpaper,
                    contentDescription = null,
                    tint = onPreview.copy(alpha = 0.8f),
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            name,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

fun paletteName(palette: ThemePalette, s: Strings): String = when (palette) {
    ThemePalette.PURPLE -> s.palettePurple
    ThemePalette.BLUE -> s.paletteBlue
    ThemePalette.GREEN -> s.paletteGreen
    ThemePalette.ORANGE -> s.paletteOrange
    ThemePalette.PINK -> s.palettePink
    ThemePalette.TEAL -> s.paletteTeal
    ThemePalette.WALLPAPER -> s.paletteWallpaper
}
