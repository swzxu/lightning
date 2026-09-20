package com.hrdcoreee.lighty.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import com.hrdcoreee.lighty.ui.components.AppIcons
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.hrdcoreee.lighty.i18n.LocalStrings
import com.hrdcoreee.lighty.ui.theme.LocalMaterial1Mode

/**
 * Modal shown when a newer GitHub release is found. While [downloadProgress] is
 * non-null the dialog can't be dismissed and shows a progress bar instead of buttons.
 */
@Composable
fun UpdateDialog(
    versionName: String,
    releaseNotes: String,
    downloadProgress: Int?,
    onUpdate: () -> Unit,
    onDismiss: () -> Unit,
) {
    val s = LocalStrings.current
    val isMaterial1 = LocalMaterial1Mode.current
    val downloading = downloadProgress != null

    Dialog(onDismissRequest = { if (!downloading) onDismiss() }) {
        Surface(
            shape = if (isMaterial1) RoundedCornerShape(2.dp) else RoundedCornerShape(28.dp),
            color = if (isMaterial1) Color.White else MaterialTheme.colorScheme.surfaceContainerHigh,
            shadowElevation = if (isMaterial1) 24.dp else 6.dp,
            tonalElevation = if (isMaterial1) 0.dp else 6.dp
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            AppIcons.SystemUpdate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.padding(8.dp))
                    Text(
                        s.updateAvailable,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.padding(4.dp))
                Text(
                    s.updateVersion(versionName),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (releaseNotes.isNotBlank()) {
                    Spacer(Modifier.padding(8.dp))
                    Text(
                        s.whatsNew,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.padding(2.dp))
                    Text(
                        releaseNotes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .heightIn(max = 220.dp)
                            .verticalScroll(rememberScrollState())
                    )
                }

                Spacer(Modifier.padding(12.dp))

                if (downloading) {
                    Text(
                        "${s.downloadingUpdate} ${downloadProgress}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.padding(4.dp))
                    LinearProgressIndicator(
                        progress = { (downloadProgress ?: 0) / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = onDismiss,
                            shape = if (isMaterial1) RoundedCornerShape(2.dp) else MaterialTheme.shapes.small
                        ) {
                            Text(
                                if (isMaterial1) s.later.uppercase() else s.later,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(Modifier.padding(4.dp))
                        if (isMaterial1) {
                            TextButton(
                                onClick = onUpdate,
                                shape = RoundedCornerShape(2.dp)
                            ) {
                                Text(
                                    s.updateNow.uppercase(),
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        } else {
                            Button(onClick = onUpdate) { Text(s.updateNow) }
                        }
                    }
                }
            }
        }
    }
}
