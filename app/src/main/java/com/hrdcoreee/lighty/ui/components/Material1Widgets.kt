package com.hrdcoreee.lighty.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.BluetoothSearching
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.BluetoothSearching
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothDisabled
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.BrightnessLow
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.BrightnessLow
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.hrdcoreee.lighty.ui.theme.LocalMaterial1Mode

/**
 * Provides canonical sharp Material 1 icons when in MD1 mode,
 * and modern rounded icons when in MD3 mode.
 */
object AppIcons {
    val Settings: ImageVector
        @Composable get() = if (LocalMaterial1Mode.current) Icons.Filled.Settings else Icons.Rounded.Settings

    val ArrowBack: ImageVector
        @Composable get() = if (LocalMaterial1Mode.current) Icons.AutoMirrored.Filled.ArrowBack else Icons.AutoMirrored.Rounded.ArrowBack

    val OpenInNew: ImageVector
        @Composable get() = if (LocalMaterial1Mode.current) Icons.AutoMirrored.Filled.OpenInNew else Icons.AutoMirrored.Rounded.OpenInNew

    val BrightnessLow: ImageVector
        @Composable get() = if (LocalMaterial1Mode.current) Icons.Filled.BrightnessLow else Icons.Rounded.BrightnessLow

    val BrightnessHigh: ImageVector
        @Composable get() = if (LocalMaterial1Mode.current) Icons.Filled.BrightnessHigh else Icons.Rounded.BrightnessHigh

    val CloudOff: ImageVector
        @Composable get() = if (LocalMaterial1Mode.current) Icons.Filled.CloudOff else Icons.Rounded.CloudOff

    val PowerSettingsNew: ImageVector
        @Composable get() = if (LocalMaterial1Mode.current) Icons.Filled.PowerSettingsNew else Icons.Rounded.PowerSettingsNew

    val BluetoothSearching: ImageVector
        @Composable get() = if (LocalMaterial1Mode.current) Icons.AutoMirrored.Filled.BluetoothSearching else Icons.AutoMirrored.Rounded.BluetoothSearching

    val Bluetooth: ImageVector
        @Composable get() = if (LocalMaterial1Mode.current) Icons.Filled.Bluetooth else Icons.Rounded.Bluetooth

    val Lightbulb: ImageVector
        @Composable get() = if (LocalMaterial1Mode.current) Icons.Filled.Lightbulb else Icons.Rounded.Lightbulb

    val Stop: ImageVector
        @Composable get() = if (LocalMaterial1Mode.current) Icons.Filled.Stop else Icons.Rounded.Stop

    val ChevronRight: ImageVector
        @Composable get() = if (LocalMaterial1Mode.current) Icons.Filled.ChevronRight else Icons.Rounded.ChevronRight

    val Refresh: ImageVector
        @Composable get() = if (LocalMaterial1Mode.current) Icons.Filled.Refresh else Icons.Rounded.Refresh

    val BluetoothDisabled: ImageVector
        @Composable get() = if (LocalMaterial1Mode.current) Icons.Filled.BluetoothDisabled else Icons.Rounded.BluetoothDisabled

    val SystemUpdate: ImageVector
        @Composable get() = if (LocalMaterial1Mode.current) Icons.Filled.SystemUpdate else Icons.Rounded.SystemUpdate

    val Palette: ImageVector
        @Composable get() = if (LocalMaterial1Mode.current) Icons.Filled.Palette else Icons.Rounded.Palette

    val LinkOff: ImageVector
        @Composable get() = if (LocalMaterial1Mode.current) Icons.Filled.LinkOff else Icons.Rounded.LinkOff

    val Check: ImageVector
        @Composable get() = if (LocalMaterial1Mode.current) Icons.Filled.Check else Icons.Rounded.Check

    val Wallpaper: ImageVector
        @Composable get() = if (LocalMaterial1Mode.current) Icons.Filled.Wallpaper else Icons.Rounded.Wallpaper
}

/**
 * Authentic 2014 Android 5.0 Lollipop Switch.
 * - Track: 34dp x 14dp pill with 50% opacity accent / 38% black.
 * - Thumb: 20dp diameter circle with 2dp drop shadow elevation,
 *   protruding 3dp above and below the track.
 */
@Composable
fun Material1Switch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val trackWidth = 34.dp
    val trackHeight = 14.dp
    val thumbSize = 20.dp
    val maxThumbOffset = trackWidth - thumbSize // 14.dp

    val thumbOffset by animateDpAsState(
        targetValue = if (checked) maxThumbOffset else 0.dp,
        animationSpec = tween(durationMillis = 150),
        label = "m1_switch_offset"
    )

    val trackColor = when {
        !enabled -> Color(0x1F000000)
        checked -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f) // Pink A200 50%
        else -> Color(0x61000000) // 38% black
    }

    val thumbColor = when {
        !enabled -> Color(0xFFBDBDBD)
        checked -> MaterialTheme.colorScheme.secondary // Pink A200
        else -> Color(0xFFECECEC)
    }

    val clickModifier = if (onCheckedChange != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            role = Role.Switch
        ) {
            onCheckedChange(!checked)
        }
    } else Modifier

    Box(
        modifier = modifier
            .size(width = 44.dp, height = 36.dp)
            .then(clickModifier),
        contentAlignment = Alignment.Center
    ) {
        // Track
        Box(
            modifier = Modifier
                .size(width = trackWidth, height = trackHeight)
                .background(trackColor, RoundedCornerShape(7.dp))
        )
        // Thumb (elevated paper disc)
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = (44.dp - trackWidth) / 2)
                .offset(x = thumbOffset)
                .size(thumbSize)
                .shadow(if (enabled) 2.dp else 0.dp, CircleShape)
                .background(thumbColor, CircleShape)
        )
    }
}

/**
 * Smart Switch: renders authentic Android 5.0 Switch in MD1 mode,
 * and standard Material 3 Switch in MD3 mode.
 */
@Composable
fun AppSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    if (LocalMaterial1Mode.current) {
        Material1Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
            enabled = enabled
        )
    } else {
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
            enabled = enabled
        )
    }
}

/**
 * Authentic 2014 Android 5.0 Lollipop Slider.
 * - Track: thin 2dp line.
 * - Thumb: 16dp circle with 2dp drop shadow elevation.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null
) {
    val isMaterial1 = LocalMaterial1Mode.current
    if (isMaterial1) {
        Slider(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier,
            enabled = enabled,
            valueRange = valueRange,
            steps = steps,
            onValueChangeFinished = onValueChangeFinished,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.secondary,
                activeTrackColor = MaterialTheme.colorScheme.secondary,
                inactiveTrackColor = Color(0x42000000),
                disabledThumbColor = Color(0xFFBDBDBD),
                disabledActiveTrackColor = Color(0x1F000000),
                disabledInactiveTrackColor = Color(0x10000000)
            ),
            thumb = {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .shadow(if (enabled) 2.dp else 0.dp, CircleShape)
                        .background(
                            if (enabled) MaterialTheme.colorScheme.secondary else Color(0xFFBDBDBD),
                            CircleShape
                        )
                )
            },
            track = { sliderState ->
                val fraction = if (sliderState.valueRange.endInclusive > sliderState.valueRange.start) {
                    ((sliderState.value - sliderState.valueRange.start) /
                            (sliderState.valueRange.endInclusive - sliderState.valueRange.start)).coerceIn(0f, 1f)
                } else 0f

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(
                            if (enabled) Color(0x42000000) else Color(0x1F000000),
                            RoundedCornerShape(1.dp)
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction)
                            .fillMaxHeight()
                            .background(
                                if (enabled) MaterialTheme.colorScheme.secondary else Color(0x42000000),
                                RoundedCornerShape(1.dp)
                            )
                    )
                }
            }
        )
    } else {
        Slider(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier,
            enabled = enabled,
            valueRange = valueRange,
            steps = steps,
            onValueChangeFinished = onValueChangeFinished
        )
    }
}
