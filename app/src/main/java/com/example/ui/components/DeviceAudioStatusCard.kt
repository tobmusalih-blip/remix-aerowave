package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.i18n.AeroStrings
import com.example.ui.theme.AeroTheme
import com.example.viewmodel.MusicUiState

@Composable
fun DeviceAudioStatusCard(
    uiState: MusicUiState,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = AeroTheme.palette
    val s = AeroStrings.current

    GlassCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = Icons.Rounded.GraphicEq,
                contentDescription = null,
                tint = p.accentPrimary,
                modifier = Modifier.size(36.dp),
            )
            Spacer(modifier = Modifier.height(8.dp))
            val title = when {
                !uiState.audioPermissionGranted -> s.audioPermissionTitle
                uiState.isLoadingSongs -> s.loadingAudio
                uiState.audioLoadError != null -> s.audioLoadFailed
                else -> s.noAudioFilesTitle
            }
            val body = when {
                !uiState.audioPermissionGranted -> s.audioPermissionBody
                uiState.isLoadingSongs -> s.loadingAudio
                uiState.audioLoadError != null -> s.audioLoadErrorBody
                else -> s.noAudioFilesBody
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    color = p.textPrimary,
                    fontWeight = FontWeight.SemiBold,
                ),
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall.copy(color = p.textSecondary),
            )
            if (!uiState.audioPermissionGranted) {
                Row(horizontalArrangement = Arrangement.Center) {
                    TextButton(onClick = onRequestPermission) {
                        Text(s.grantAudioPermission, color = p.accentPrimary)
                    }
                    TextButton(onClick = onOpenSettings) {
                        Text(s.openAppSettings, color = p.accentPrimary)
                    }
                }
            } else if (!uiState.isLoadingSongs && uiState.audioLoadError != null) {
                TextButton(onClick = onRetry) {
                    Text(s.retry, color = p.accentPrimary)
                }
            }
        }
    }
}
