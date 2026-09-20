package com.hrdcoreee.lighty.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import com.hrdcoreee.lighty.ui.components.AppIcons
import com.hrdcoreee.lighty.ui.theme.appCardShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import com.hrdcoreee.lighty.ui.theme.LocalMaterial1Mode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hrdcoreee.lighty.ble.ConnectionState
import com.hrdcoreee.lighty.ble.ScannedDevice
import com.hrdcoreee.lighty.i18n.LocalStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanScreen(
    devices: List<ScannedDevice>,
    scanning: Boolean,
    bluetoothEnabled: Boolean,
    connectionState: ConnectionState,
    connectingAddress: String?,
    onToggleScan: () -> Unit,
    onConnect: (ScannedDevice) -> Unit,
    onEnableBluetooth: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalStrings.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())

    val isMaterial1 = LocalMaterial1Mode.current

    Scaffold(
        modifier = if (isMaterial1) modifier else modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            if (isMaterial1) {
                TopAppBar(
                    title = {
                        Column {
                            Text("Lighty", fontWeight = FontWeight.Medium, color = Color.White)
                            Text(
                                s.scanSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = onOpenSettings) {
                            Icon(AppIcons.Settings, contentDescription = s.settingsCd, tint = Color.White)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = Color.White,
                        actionIconContentColor = Color.White
                    ),
                    modifier = Modifier.shadow(4.dp)
                )
            } else {
                androidx.compose.material3.LargeTopAppBar(
                    title = {
                        Column {
                            Text("Lighty", fontWeight = FontWeight.Bold)
                            Text(
                                s.scanSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = onOpenSettings) {
                            Icon(AppIcons.Settings, contentDescription = s.settingsCd)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    ),
                    scrollBehavior = scrollBehavior
                )
            }
        },
        floatingActionButton = {
            val fabText = if (scanning) s.stopScan else s.scan
            ExtendedFloatingActionButton(
                onClick = onToggleScan,
                icon = {
                    if (scanning) Icon(AppIcons.Stop, contentDescription = null)
                    else Icon(AppIcons.BluetoothSearching, contentDescription = null)
                },
                text = {
                    Text(
                        if (isMaterial1) fabText.uppercase() else fabText,
                        fontWeight = if (isMaterial1) FontWeight.Bold else FontWeight.SemiBold
                    )
                },
                shape = if (isMaterial1) CircleShape else RoundedCornerShape(20.dp),
                containerColor = if (isMaterial1) {
                    if (scanning) Color(0xFFFF1744) else MaterialTheme.colorScheme.secondary
                } else {
                    if (scanning) MaterialTheme.colorScheme.tertiaryContainer
                    else MaterialTheme.colorScheme.primaryContainer
                },
                contentColor = if (isMaterial1) Color.White
                else if (scanning) MaterialTheme.colorScheme.onTertiaryContainer
                else MaterialTheme.colorScheme.onPrimaryContainer,
                elevation = androidx.compose.material3.FloatingActionButtonDefaults.elevation(
                    defaultElevation = if (isMaterial1) 6.dp else 3.dp,
                    pressedElevation = if (isMaterial1) 12.dp else 6.dp
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding() + 8.dp,
                bottom = innerPadding.calculateBottomPadding() + 96.dp,
                start = 16.dp,
                end = 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                AnimatedVisibility(visible = !bluetoothEnabled) {
                    BluetoothOffBanner(onEnableBluetooth)
                }
            }
            item { ScanStatusRow(scanning = scanning, count = devices.size) }

            items(devices, key = { it.address }) { device ->
                val isConnecting = connectionState == ConnectionState.CONNECTING &&
                    connectingAddress == device.address
                DeviceCard(
                    device = device,
                    connecting = isConnecting,
                    onClick = { onConnect(device) }
                )
            }

            if (devices.isEmpty()) {
                item { EmptyState(scanning = scanning) }
            }
        }
    }
}

@Composable
private fun ScanStatusRow(scanning: Boolean, count: Int) {
    val s = LocalStrings.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        if (scanning) {
            val transition = rememberInfiniteTransition(label = "pulse")
            val scale by transition.animateFloat(
                initialValue = 0.85f,
                targetValue = 1.15f,
                animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
                label = "scale"
            )
            Icon(
                AppIcons.BluetoothSearching,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.scale(scale).size(20.dp)
            )
        } else {
            Icon(
                AppIcons.Bluetooth,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = when {
                scanning -> s.searching
                count > 0 -> s.devicesFound(count)
                else -> s.readyToScan
            },
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DeviceCard(
    device: ScannedDevice,
    connecting: Boolean,
    onClick: () -> Unit,
) {
    val isMaterial1 = LocalMaterial1Mode.current
    val highlighted = device.isElk
    Surface(
        onClick = onClick,
        shape = appCardShape(24.dp),
        color = if (isMaterial1) Color.White
        else if (highlighted) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = if (isMaterial1) Color(0xFF212121)
        else if (highlighted) MaterialTheme.colorScheme.onPrimaryContainer
        else MaterialTheme.colorScheme.onSurface,
        shadowElevation = if (isMaterial1) 2.dp else 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        if (isMaterial1) {
                            if (highlighted) MaterialTheme.colorScheme.primary else Color(0xFFEEEEEE)
                        } else if (highlighted) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHighest
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (highlighted) AppIcons.Lightbulb else AppIcons.Bluetooth,
                    contentDescription = null,
                    tint = if (isMaterial1) {
                        if (highlighted) Color.White else Color(0xFF757575)
                    } else if (highlighted) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = device.name ?: LocalStrings.current.unknownDevice,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = device.address,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isMaterial1) Color(0xFF757575)
                    else if (highlighted) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (highlighted) {
                    Spacer(Modifier.height(6.dp))
                    ElkBadge()
                }
            }
            Spacer(Modifier.width(12.dp))
            if (connecting) {
                CircularProgressIndicator(
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(24.dp),
                    color = LocalContentColorSafe()
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    SignalBars(level = device.signalLevel)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "${device.rssi}",
                        style = MaterialTheme.typography.labelSmall,
                        color = LocalContentColorSafe().copy(alpha = 0.7f)
                    )
                }
                Spacer(Modifier.width(4.dp))
                Icon(
                    AppIcons.ChevronRight,
                    contentDescription = null,
                    tint = LocalContentColorSafe().copy(alpha = 0.4f)
                )
            }
        }
    }
}

@Composable
private fun LocalContentColorSafe(): Color =
    androidx.compose.material3.LocalContentColor.current

@Composable
private fun ElkBadge() {
    val isMaterial1 = LocalMaterial1Mode.current
    Surface(
        shape = appCardShape(8.dp),
        color = if (isMaterial1) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
        contentColor = Color.White
    ) {
        Text(
            "ELK-BLEDOM",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun SignalBars(level: Int) {
    Row(verticalAlignment = Alignment.Bottom) {
        val active = MaterialTheme.colorScheme.primary
        val inactive = LocalContentColorSafe().copy(alpha = 0.2f)
        for (i in 0 until 4) {
            val barHeight = 4.dp + (i * 3.5).dp
            Box(
                modifier = Modifier
                    .width(3.5.dp)
                    .height(barHeight)
                    .padding(horizontal = 0.5.dp)
                    .background(
                        if (i <= level) active else inactive,
                        RoundedCornerShape(1.dp)
                    )
            )
        }
    }
}

@Composable
private fun BluetoothOffBanner(onEnableBluetooth: () -> Unit) {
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
            Icon(AppIcons.BluetoothDisabled, contentDescription = null)
            Spacer(Modifier.width(16.dp))
            Text(
                s.bluetoothOff,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = onEnableBluetooth,
                shape = appCardShape(20.dp),
                elevation = androidx.compose.material3.ButtonDefaults.buttonElevation(
                    defaultElevation = if (isMaterial1) 2.dp else 0.dp
                )
            ) {
                Text(if (isMaterial1) s.enable.uppercase() else s.enable)
            }
        }
    }
}

@Composable
private fun EmptyState(scanning: Boolean) {
    val s = LocalStrings.current
    val isMaterial1 = LocalMaterial1Mode.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .then(
                    if (isMaterial1) Modifier.background(MaterialTheme.colorScheme.primaryContainer)
                    else Modifier.background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.primaryContainer,
                                MaterialTheme.colorScheme.secondaryContainer
                            )
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                AppIcons.BluetoothSearching,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(44.dp)
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(
            if (scanning) s.searchingNearby else s.emptyTitle,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            if (scanning) s.holdCloser else s.emptyHint,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
