package com.hrdcoreee.lighty.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import com.hrdcoreee.lighty.ui.components.AppIcons
import com.hrdcoreee.lighty.ui.components.AppSwitch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import com.hrdcoreee.lighty.ui.theme.LocalMaterial1Mode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hrdcoreee.lighty.i18n.Language
import com.hrdcoreee.lighty.i18n.LocalStrings
import com.hrdcoreee.lighty.ui.theme.ThemeMode
import com.hrdcoreee.lighty.ui.theme.ThemePalette
import com.hrdcoreee.lighty.ui.theme.appCardShape

private const val GITHUB_URL = "https://github.com/swzxu/Lighty"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    language: Language,
    themeMode: ThemeMode,
    dynamicColor: Boolean,
    palette: ThemePalette,
    showAllDevices: Boolean,
    boundDeviceName: String?,
    onBack: () -> Unit,
    onLanguageChange: (Language) -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onPaletteChange: (ThemePalette) -> Unit,
    onShowAllChange: (Boolean) -> Unit,
    onUnbind: () -> Unit,
    checkingUpdate: Boolean,
    onCheckUpdates: () -> Unit,
    material1Enabled: Boolean = false,
    onMaterial1Change: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var inThemeSettings by remember { mutableStateOf(false) }

    BackHandler(enabled = inThemeSettings) { inThemeSettings = false }

    AnimatedContent(
        targetState = inThemeSettings,
        transitionSpec = {
            if (targetState) {
                (slideInHorizontally { it } + fadeIn()).togetherWith(slideOutHorizontally { -it / 3 } + fadeOut())
            } else {
                (slideInHorizontally { -it / 3 } + fadeIn()).togetherWith(slideOutHorizontally { it } + fadeOut())
            }
        },
        label = "settings_navigation"
    ) { showTheme ->
        if (showTheme) {
            ThemeSettingsScreen(
                themeMode = themeMode,
                dynamicColor = dynamicColor,
                palette = palette,
                material1Enabled = material1Enabled,
                onMaterial1Change = onMaterial1Change,
                onBack = { inThemeSettings = false },
                onThemeChange = onThemeChange,
                onDynamicColorChange = onDynamicColorChange,
                onPaletteChange = onPaletteChange,
                modifier = modifier,
            )
        } else {
            val s = LocalStrings.current
            val context = LocalContext.current
            val versionName = remember {
                runCatching {
                    context.packageManager.getPackageInfo(context.packageName, 0).versionName
                }.getOrNull() ?: "2.0"
            }

            val isMaterial1 = LocalMaterial1Mode.current

            Scaffold(
                modifier = modifier,
                topBar = {
                    TopAppBar(
                        title = { Text(s.settingsTitle, fontWeight = if (isMaterial1) FontWeight.Medium else FontWeight.Bold) },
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
                    if (boundDeviceName != null) {
                        SettingsSection(title = s.deviceSection) {
                            Text(
                                boundDeviceName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                s.unbindDesc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(16.dp))
                            Button(
                                onClick = onUnbind,
                                shape = appCardShape(20.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = Color.White
                                ),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = if (isMaterial1) 2.dp else 0.dp)
                            ) {
                                Icon(AppIcons.LinkOff, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(if (isMaterial1) s.unbind.uppercase() else s.unbind)
                            }
                        }
                    }

                    SettingsSection(title = s.languageSection) {
                        if (isMaterial1) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Language.entries.forEach { lang ->
                                    val selected = language == lang
                                    Surface(
                                        onClick = { onLanguageChange(lang) },
                                        shape = RoundedCornerShape(2.dp),
                                        color = if (selected) MaterialTheme.colorScheme.primary else Color(0xFFEEEEEE),
                                        contentColor = if (selected) Color.White else Color(0xFF212121),
                                        shadowElevation = if (selected) 2.dp else 0.dp,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(vertical = 10.dp)
                                        ) {
                                            Text(
                                                lang.label.uppercase(),
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                Language.entries.forEachIndexed { index, lang ->
                                    SegmentedButton(
                                        selected = language == lang,
                                        onClick = { onLanguageChange(lang) },
                                        shape = SegmentedButtonDefaults.itemShape(index, Language.entries.size)
                                    ) {
                                        Text(lang.label)
                                    }
                                }
                            }
                        }
                    }

                    // Appearance (Theme & Style) Submenu entry tile
                    val modeLabel = when (themeMode) {
                        ThemeMode.AUTO -> s.themeAuto
                        ThemeMode.LIGHT -> s.themeLight
                        ThemeMode.DARK -> s.themeDark
                        ThemeMode.AMOLED -> s.themeAmoled
                    }
                    val paletteLabel = if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        s.dynamicColorTitle
                    } else {
                        paletteName(palette, s)
                    }
                    val styleLabel = if (material1Enabled) s.material1Title else paletteLabel

                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = if (isMaterial1) s.themeSection.uppercase() else s.themeSection,
                            style = if (isMaterial1) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
                        )
                        Surface(
                            onClick = { inThemeSettings = true },
                            shape = appCardShape(24.dp),
                            color = if (isMaterial1) Color.White else MaterialTheme.colorScheme.surfaceContainerLow,
                            shadowElevation = if (isMaterial1) 2.dp else 0.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(if (isMaterial1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        AppIcons.Palette,
                                        contentDescription = null,
                                        tint = if (isMaterial1) Color.White else MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        s.appearanceSettings,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        "$modeLabel • $styleLabel",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Icon(
                                    AppIcons.ChevronRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                )
                            }
                        }
                    }

                    SettingsSection(title = s.showAllDevices) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                s.showAllDevicesDesc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(16.dp))
                            AppSwitch(checked = showAllDevices, onCheckedChange = onShowAllChange)
                        }
                    }

                    SettingsSection(title = s.updatesSection) {
                        Button(
                            onClick = onCheckUpdates,
                            enabled = !checkingUpdate,
                            shape = appCardShape(20.dp),
                            colors = if (isMaterial1) {
                                ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = Color.White
                                )
                            } else {
                                ButtonDefaults.filledTonalButtonColors()
                            },
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = if (isMaterial1) 2.dp else 0.dp)
                        ) {
                            if (checkingUpdate) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp),
                                    color = if (isMaterial1) Color.White else MaterialTheme.colorScheme.primary
                                )
                            } else {
                                Icon(AppIcons.SystemUpdate, contentDescription = null)
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(if (isMaterial1) s.checkUpdates.uppercase() else s.checkUpdates)
                        }
                    }

                    SettingsSection(title = s.aboutSection) {
                        var easterEggClicks by remember { mutableStateOf(0) }
                        var lastClickTime by remember { mutableStateOf(0L) }

                        Text(
                            "Lighty",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                val now = System.currentTimeMillis()
                                if (now - lastClickTime > 2000L) {
                                    easterEggClicks = 0
                                }
                                lastClickTime = now
                                val nextClicks = easterEggClicks + 1
                                if (nextClicks >= 5) {
                                    easterEggClicks = 0
                                    if (!material1Enabled) {
                                        onMaterial1Change(true)
                                        Toast.makeText(context, s.easterEggActivated, Toast.LENGTH_LONG).show()
                                    } else {
                                        Toast.makeText(context, s.material1Title, Toast.LENGTH_SHORT).show()
                                    }
                                } else {
                                    easterEggClicks = nextClicks
                                    val remaining = 5 - nextClicks
                                    if (remaining <= 3) {
                                        Toast.makeText(context, s.easterEggSteps(remaining), Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            s.aboutDescription,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${s.versionLabel} $versionName",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB_URL)))
                            },
                            shape = appCardShape(20.dp),
                            colors = if (isMaterial1) {
                                ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = Color.White
                                )
                            } else {
                                ButtonDefaults.filledTonalButtonColors()
                            },
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = if (isMaterial1) 2.dp else 0.dp)
                        ) {
                            Icon(AppIcons.OpenInNew, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(if (isMaterial1) s.openGithub.uppercase() else s.openGithub)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val isMaterial1 = LocalMaterial1Mode.current
    Column(modifier = modifier.fillMaxWidth()) {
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
            Column(modifier = Modifier.padding(20.dp)) {
                content()
            }
        }
    }
}
