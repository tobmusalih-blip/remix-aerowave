package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Song
import com.example.data.SongDisplayMode
import com.example.ui.components.DeviceAudioStatusCard
import com.example.ui.components.SongGridCard
import com.example.ui.components.TrackRowCard
import com.example.ui.i18n.AeroStrings
import com.example.ui.theme.AeroTheme
import com.example.viewmodel.MusicUiState
import com.example.viewmodel.formatTime

@Composable
fun ExploreScreen(
    uiState: MusicUiState,
    bottomPadding: PaddingValues,
    onSongClick: (Song) -> Unit,
    onSongPlayClick: (Song) -> Unit,
    onRequestAudioPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onRetryAudioScan: () -> Unit,
) {
    val p = AeroTheme.palette
    val s = AeroStrings.current

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 14.dp,
                bottom = bottomPadding.calculateBottomPadding(),
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column {
                    Text(
                        text = s.navExplore,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 27.sp,
                            color = p.textPrimary,
                        ),
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(s.exploreSubtitle, style = MaterialTheme.typography.bodyMedium.copy(color = p.textSecondary))
                }
            }

            item {
                Text(
                    text = s.onDeviceSongs,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = p.textPrimary),
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                )
            }

            if (uiState.songs.isEmpty()) {
                item {
                    DeviceAudioStatusCard(
                        uiState = uiState,
                        onRequestPermission = onRequestAudioPermission,
                        onOpenSettings = onOpenAppSettings,
                        onRetry = onRetryAudioScan,
                    )
                }
            } else {
                if (uiState.songDisplayMode == SongDisplayMode.GRID) {
                    items(uiState.songs.chunked(2), key = { row -> "grid_${row.first().id}" }) { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            row.forEach { song ->
                                SongGridCard(
                                    song = song,
                                    isCurrentSong = uiState.currentSong?.id == song.id,
                                    isPlaying = uiState.isPlaying,
                                    onClick = { onSongClick(song) },
                                    onPlayClick = { onSongPlayClick(song) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                } else {
                    items(uiState.songs, key = { it.id }) { song ->
                        TrackRowCard(
                            song = song,
                            isCurrentSong = uiState.currentSong?.id == song.id,
                            isPlaying = uiState.isPlaying,
                            onClick = { onSongClick(song) },
                            onPlayClick = { onSongPlayClick(song) },
                            trailingBadge = formatTime(song.durationSeconds),
                            compact = uiState.songDisplayMode == SongDisplayMode.COMPACT,
                        )
                    }
                }
            }
        }
    }
}
