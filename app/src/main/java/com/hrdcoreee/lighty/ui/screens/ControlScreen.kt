package com.hrdcoreee.lighty.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import com.hrdcoreee.lighty.ui.components.AppSlider
import com.hrdcoreee.lighty.ui.components.AppSwitch
import com.hrdcoreee.lighty.ui.theme.appCardShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import com.hrdcoreee.lighty.ui.theme.LocalMaterial1Mode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hrdcoreee.lighty.i18n.LocalStrings
import com.hrdcoreee.lighty.ui.components.HsvColorPicker
import kotlin.math.roundToInt

private val PRESETS = listOf(
    Color(0xFFFF0000), // red
    Color(0xFFFF7A00), // orange
    Color(0xFFFFE000), // yellow
    Color(0xFF00FF00), // green
    Color(0xFF00E5FF), // cyan
    Color(0xFF0066FF), // blue
    Color(0xFF7B00FF), // violet
    Color(0xFFFF00E5), // magenta
    Color(0xFFFF4D8D), // pink
    Color(0xFFFFFFFF), // white
    Color(0xFFFFD9A0), // warm white
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ControlScreen(
    deviceName: String,
    online: Boolean,
    connecting: Boolean,
    isOn: Boolean,
    color: Color,
    hue: Float,
    saturation: Float,
    value: Float,
    onSetPower: (Boolean) -> Unit,
    onHueChange: (Float) -> Unit,
    onSaturationValueChange: (saturation: Float, value: Float) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onPreset: (Color) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalStrings.current
    val statusText = when {
        online -> s.connected
        connecting -> s.connecting
        else -> s.offline
    }
    val statusDotColor = when {
        online -> MaterialTheme.colorScheme.primary
        connecting -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.error
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            val isMaterial1 = LocalMaterial1Mode.current
            TopAppBar(
                title = {
                    Column {
                        Text(
                            deviceName,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = if (isMaterial1) FontWeight.Medium else FontWeight.Bold,
                            color = if (isMaterial1) Color.White else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (isMaterial1 && online) Color(0xFF69F0AE) else statusDotColor)
                            )
                            Text(
                                statusText,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isMaterial1) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            AppIcons.Settings,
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
            if (!online) OfflineCard(connecting = connecting)

            Column(
                modifier = Modifier.alpha(if (online) 1f else 0.4f),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                PowerHero(
                    isOn = isOn,
                    color = color,
                    enabled = online,
                    onToggle = { onSetPower(!isOn) }
                )

                PowerSwitchRow(
                    isOn = isOn,
                    enabled = online,
                    onSetPower = onSetPower
                )

                Column(
                    modifier = Modifier.alpha(if (isOn) 1f else 0.38f),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    SectionCard(title = s.brightness) {
                        BrightnessSlider(
                            value = value,
                            enabled = isOn && online,
                            onBrightnessChange = onBrightnessChange
                        )
                    }

                    SectionCard(title = s.quickColors) {
                        PresetGrid(
                            enabled = isOn && online,
                            onPreset = onPreset
                        )
                    }

                    SectionCard(title = s.customColor) {
                        HsvColorPicker(
                            hue = hue,
                            saturation = saturation,
                            value = value,
                            enabled = isOn && online,
                            onHueChange = onHueChange,
                            onSaturationValueChange = onSaturationValueChange,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun OfflineCard(connecting: Boolean) {
    val s = LocalStrings.current
    val isMaterial1 = LocalMaterial1Mode.current
    Surface(
        shape = appCardShape(24.dp),
        color = if (isMaterial1) Color(0xFFFFEBEE) else MaterialTheme.colorScheme.errorContainer,
        contentColor = if (isMaterial1) Color(0xFFC62828) else MaterialTheme.colorScheme.onErrorContainer,
        shadowElevation = if (isMaterial1) 2.dp else 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(AppIcons.CloudOff, contentDescription = null)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    if (connecting) s.connecting else s.offline,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    s.offlineHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isMaterial1) Color(0xFFC62828).copy(alpha = 0.8f) else MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
private fun PowerHero(
    isOn: Boolean,
    color: Color,
    enabled: Boolean = true,
    onToggle: () -> Unit
) {
    val s = LocalStrings.current
    val isMaterial1 = LocalMaterial1Mode.current
    val orbColor by animateColorAsState(
        targetValue = if (isOn) color else if (isMaterial1) Color(0xFFEEEEEE) else MaterialTheme.colorScheme.surfaceContainerHighest,
        animationSpec = tween(300),
        label = "orb"
    )
    val glowAlpha by animateFloatAsState(
        targetValue = if (isOn && !isMaterial1) 1f else 0f,
        animationSpec = tween(350),
        label = "glowAlpha"
    )
    val glowScale by animateFloatAsState(
        targetValue = if (isOn) 1f else 0.85f,
        animationSpec = tween(400),
        label = "glowScale"
    )
    val onOrb = if (orbColor.luminance() > 0.5f) Color.Black else Color.White

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp),
        contentAlignment = Alignment.Center
    ) {
        // Smooth radial halo that works consistently across all Android versions,
        // without RenderEffect clipping or square artifacts on bright colors.
        if (glowAlpha > 0f) {
            Box(
                modifier = Modifier
                    .size(260.dp)
                    .scale(glowScale)
                    .alpha(glowAlpha)
                    .background(
                        Brush.radialGradient(
                            0.00f to orbColor.copy(alpha = 0.50f),
                            0.60f to orbColor.copy(alpha = 0.38f),
                            0.72f to orbColor.copy(alpha = 0.24f),
                            0.85f to orbColor.copy(alpha = 0.10f),
                            0.95f to orbColor.copy(alpha = 0.03f),
                            1.00f to Color.Transparent
                        ),
                        shape = CircleShape
                    )
            )
        }
        Box(
            modifier = Modifier
                .size(180.dp)
                .then(if (isMaterial1) Modifier.shadow(if (isOn) 8.dp else 2.dp, CircleShape) else Modifier)
                .clip(CircleShape)
                .background(orbColor)
                .clickable(enabled = enabled, onClick = onToggle),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (isOn) s.onLabel else s.offLabel,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = onOrb
                )
                if (isOn) {
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(onOrb.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "#%06X".format(color.toArgb() and 0x00FFFFFF),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = onOrb
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PowerSwitchRow(
    isOn: Boolean,
    enabled: Boolean = true,
    onSetPower: (Boolean) -> Unit
) {
    val s = LocalStrings.current
    val isMaterial1 = LocalMaterial1Mode.current
    Surface(
        shape = appCardShape(24.dp),
        color = if (isMaterial1) Color.White else MaterialTheme.colorScheme.surfaceContainerLow,
        shadowElevation = if (isMaterial1) 2.dp else 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(if (isMaterial1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    AppIcons.PowerSettingsNew,
                    contentDescription = null,
                    tint = if (isMaterial1) Color.White else MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(s.powerLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(2.dp))
                Text(
                    if (isOn) s.stripOn else s.stripOff,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            AppSwitch(checked = isOn, enabled = enabled, onCheckedChange = onSetPower)
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    val isMaterial1 = LocalMaterial1Mode.current
    Surface(
        shape = appCardShape(24.dp),
        color = if (isMaterial1) Color.White else MaterialTheme.colorScheme.surfaceContainerLow,
        shadowElevation = if (isMaterial1) 2.dp else 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = if (isMaterial1) title.uppercase() else title,
                style = if (isMaterial1) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isMaterial1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(16.dp))
            content()
        }
    }
}

@Composable
private fun BrightnessSlider(
    value: Float,
    enabled: Boolean,
    onBrightnessChange: (Float) -> Unit
) {
    val isMaterial1 = LocalMaterial1Mode.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            AppIcons.BrightnessLow,
            contentDescription = null,
            tint = if (enabled) MaterialTheme.colorScheme.onSurfaceVariant
            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
            modifier = Modifier.size(20.dp)
        )
        AppSlider(
            value = value,
            onValueChange = onBrightnessChange,
            valueRange = 0f..1f,
            enabled = enabled,
            modifier = Modifier.weight(1f)
        )
        Icon(
            AppIcons.BrightnessHigh,
            contentDescription = null,
            tint = if (enabled) MaterialTheme.colorScheme.onSurfaceVariant
            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
            modifier = Modifier.size(20.dp)
        )
        Surface(
            shape = if (isMaterial1) RoundedCornerShape(2.dp) else RoundedCornerShape(10.dp),
            color = if (isMaterial1) {
                if (enabled) MaterialTheme.colorScheme.primary else Color(0xFFEEEEEE)
            } else if (enabled) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.5f)
            },
            contentColor = if (isMaterial1) {
                if (enabled) Color.White else Color(0xFF9E9E9E)
            } else if (enabled) {
                MaterialTheme.colorScheme.onSecondaryContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
            },
            shadowElevation = if (isMaterial1 && enabled) 1.dp else 0.dp
        ) {
            Text(
                "${(value * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun PresetGrid(enabled: Boolean, onPreset: (Color) -> Unit) {
    // Simple wrap into rows of 6 without extra dependencies.
    val perRow = 6
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        PRESETS.chunked(perRow).forEach { rowColors ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                rowColors.forEach { swatch ->
                    Swatch(
                        color = swatch,
                        enabled = enabled,
                        onClick = { if (enabled) onPreset(swatch) }
                    )
                }
                // Pad the last row so swatches keep their size.
                repeat(perRow - rowColors.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun RowScope.Swatch(color: Color, enabled: Boolean, onClick: () -> Unit) {
    val isMaterial1 = LocalMaterial1Mode.current
    val swatchShape = if (isMaterial1) CircleShape else RoundedCornerShape(14.dp)
    Box(
        modifier = Modifier.weight(1f),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .then(if (isMaterial1 && enabled) Modifier.shadow(1.dp, CircleShape) else Modifier)
                .clip(swatchShape)
                .background(if (enabled) color else color.copy(alpha = 0.4f))
                .border(
                    BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (enabled) 0.35f else 0.15f)),
                    shape = swatchShape
                )
                .then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier)
        )
    }
}
