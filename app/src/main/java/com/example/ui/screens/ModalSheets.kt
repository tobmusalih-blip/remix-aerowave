package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.ArtworkType
import com.example.data.MusicRepository
import com.example.data.Playlist
import com.example.data.Song
import com.example.data.SongDisplayMode
import com.example.ui.components.ArtworkImage
import com.example.ui.components.SongArtworkImage
import com.example.ui.components.SongGridCard
import com.example.ui.components.GlassCard
import com.example.ui.components.GoldCrownBadge
import com.example.ui.components.TrackRowCard
import com.example.ui.components.UserAvatarBadge
import com.example.ui.i18n.AeroStrings
import com.example.ui.i18n.playlistSubtitle
import com.example.ui.i18n.playlistTitle
import com.example.ui.i18n.songsCountLabel
import com.example.ui.theme.AeroTheme
import com.example.ui.theme.HeartPink
import com.example.ui.theme.OnAccentWhite
import com.example.viewmodel.MusicUiState
import com.example.viewmodel.formatTime

@Composable
fun CreatePlaylistDialog(
    onDismiss: () -> Unit,
    onCreate: (String, ArtworkType) -> Unit,
) {
    val p = AeroTheme.palette
    val s = AeroStrings.current
    var name by remember { mutableStateOf("") }
    val artworkChoices = listOf(
        ArtworkType.DREAMY_ESCAPE,
        ArtworkType.NEON_HEADPHONES,
        ArtworkType.CHILL_PALMS,
        ArtworkType.FAVORITES_HEART,
        ArtworkType.WORKOUT_HIT,
        ArtworkType.ROAD_TRIP,
        ArtworkType.HAPPY_MOOD,
    )
    var selectedArtwork by remember { mutableStateOf(artworkChoices.first()) }

    Dialog(onDismissRequest = onDismiss) {
        GlassCard(
            shape = RoundedCornerShape(28.dp),
            fillAlphaTop = p.sheetTop,
            fillAlphaBottom = p.sheetBottom,
            borderColor = p.glassBorderGlow,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(22.dp)) {
                Text(s.newPlaylistDialogTitle, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = p.textPrimary))
                Spacer(modifier = Modifier.height(4.dp))
                Text(s.newPlaylistDialogSub, style = MaterialTheme.typography.bodySmall.copy(color = p.textSecondary))
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text(s.playlistNameHint, color = p.textMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = p.accentPrimary,
                        unfocusedBorderColor = p.glassBorder,
                        focusedTextColor = p.textPrimary,
                        unfocusedTextColor = p.textPrimary,
                        cursorColor = p.accentPrimary,
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("create_playlist_name_input"),
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(s.coverVibe, style = MaterialTheme.typography.labelMedium.copy(color = p.textSecondary))
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(artworkChoices) { art ->
                        val selected = selectedArtwork == art
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(if (selected) 2.5.dp else 1.dp, if (selected) p.accentPrimary else p.glassBorder, RoundedCornerShape(14.dp))
                                .clickable { selectedArtwork = art },
                        ) {
                            ArtworkImage(artwork = art, contentDescription = art.name, modifier = Modifier.matchParentSize())
                            if (selected) {
                                Box(
                                    modifier = Modifier.align(Alignment.TopEnd).padding(3.dp).size(18.dp).clip(CircleShape).background(p.accentPrimary),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = OnAccentWhite, modifier = Modifier.size(12.dp))
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) {
                        Text(s.cancelBtn, color = p.textSecondary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { if (name.trim().isNotEmpty()) onCreate(name.trim(), selectedArtwork) },
                        enabled = name.trim().isNotEmpty(),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = p.accentPrimary),
                        modifier = Modifier.testTag("create_playlist_confirm"),
                    ) {
                        Text(s.createBtn, color = OnAccentWhite, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EqualizerBottomSheet(
    uiState: MusicUiState,
    onDismiss: () -> Unit,
    onSelectPreset: (String) -> Unit,
    onUpdateBand: (Int, Float) -> Unit,
    onToggleBassBoost: () -> Unit,
    onToggleAudioOutput: () -> Unit,
) {
    val p = AeroTheme.palette
    val s = AeroStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = p.sheetBottom,
        contentColor = p.textPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp).padding(bottom = 28.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(s.equalizerTitle, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = p.textPrimary))
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close), tint = p.iconPrimary)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(MusicRepository.eqPresets) { preset ->
                    val selected = uiState.selectedEqPreset == preset.name
                    Box(
                        modifier = Modifier
                            .height(40.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (selected) p.accentPrimary else p.glassFillTop)
                            .border(1.dp, if (selected) p.accentPrimary else p.glassBorder, RoundedCornerShape(20.dp))
                            .clickable { onSelectPreset(preset.name) }
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(preset.name, style = MaterialTheme.typography.labelMedium.copy(color = if (selected) OnAccentWhite else p.textPrimary, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium))
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
            MusicRepository.eqBandLabels.forEachIndexed { idx, label ->
                val value = uiState.eqGains.getOrElse(idx) { 0f }
                val dbText = "%+.1f dB".format(value * 12f)
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(label, style = MaterialTheme.typography.labelMedium.copy(color = p.textSecondary, fontFeatureSettings = "tnum"), modifier = Modifier.width(50.dp))
                    Slider(
                        value = value,
                        onValueChange = { onUpdateBand(idx, it) },
                        valueRange = -1f..1f,
                        colors = SliderDefaults.colors(thumbColor = p.accentPrimary, activeTrackColor = p.accentSecondary, inactiveTrackColor = p.textMuted.copy(alpha = 0.28f)),
                        modifier = Modifier.weight(1f),
                    )
                    Text(dbText, style = MaterialTheme.typography.labelSmall.copy(color = p.textPrimary, fontFeatureSettings = "tnum"), modifier = Modifier.width(54.dp))
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(s.bassBoost, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = p.textPrimary))
                            Text(s.bassBoostSub, style = MaterialTheme.typography.bodySmall.copy(color = p.textSecondary))
                        }
                        Switch(checked = uiState.bassBoostEnabled, onCheckedChange = { onToggleBassBoost() }, colors = SwitchDefaults.colors(checkedTrackColor = p.accentPrimary))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(if (uiState.isAudioEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff, contentDescription = null, tint = p.accentPrimary, modifier = Modifier.size(20.dp))
                            Column {
                                Text(s.audioOutput, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = p.textPrimary))
                                Text(s.audioOutputSub, style = MaterialTheme.typography.bodySmall.copy(color = p.textSecondary))
                            }
                        }
                        Switch(checked = uiState.isAudioEnabled, onCheckedChange = { onToggleAudioOutput() }, colors = SwitchDefaults.colors(checkedTrackColor = p.accentSecondary))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QueueLyricsBottomSheet(
    uiState: MusicUiState,
    currentSong: Song,
    onDismiss: () -> Unit,
    onSelectSong: (Song) -> Unit,
) {
    val p = AeroTheme.palette
    val s = AeroStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var tabIndex by remember(uiState.queueLyricsInitialTab) { mutableIntStateOf(uiState.queueLyricsInitialTab) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = p.sheetBottom,
        contentColor = p.textPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp).padding(horizontal = 20.dp).padding(bottom = 26.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(s.queueTab, s.lyricsTab).forEachIndexed { idx, label ->
                        val active = tabIndex == idx
                        Box(
                            modifier = Modifier
                                .height(40.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (active) p.accentPrimary else p.glassFillTop)
                                .border(1.dp, if (active) p.accentPrimary else p.glassBorder, RoundedCornerShape(20.dp))
                                .clickable { tabIndex = idx }
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(label, style = MaterialTheme.typography.labelLarge.copy(color = if (active) OnAccentWhite else p.textSecondary, fontSize = 13.sp))
                        }
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close), tint = p.iconPrimary)
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            if (tabIndex == 0) {
                val queue = uiState.playbackQueue.ifEmpty { uiState.songs }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (uiState.songDisplayMode == SongDisplayMode.GRID) {
                        items(queue.chunked(2), key = { row -> "q_grid_${row.first().id}" }) { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                row.forEach { track ->
                                    SongGridCard(
                                        song = track,
                                        isCurrentSong = track.id == currentSong.id,
                                        isPlaying = uiState.isPlaying,
                                        onClick = { onSelectSong(track) },
                                        onPlayClick = { onSelectSong(track) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    } else {
                        items(queue, key = { "q_${it.id}" }) { track ->
                            TrackRowCard(
                                song = track,
                                isCurrentSong = track.id == currentSong.id,
                                isPlaying = uiState.isPlaying,
                                onClick = { onSelectSong(track) },
                                onPlayClick = { onSelectSong(track) },
                                trailingBadge = formatTime(track.durationSeconds),
                                compact = uiState.songDisplayMode == SongDisplayMode.COMPACT,
                            )
                        }
                    }
                }
            } else {
                Text("${currentSong.title} — ${currentSong.artist}", style = MaterialTheme.typography.titleMedium.copy(color = p.textSecondary))
                Spacer(modifier = Modifier.height(12.dp))
                Text(s.lyricsUnavailable, style = MaterialTheme.typography.bodyMedium.copy(color = p.textSecondary))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddToPlaylistBottomSheet(
    uiState: MusicUiState,
    currentSong: Song,
    onDismiss: () -> Unit,
    onAddToPlaylist: (String) -> Unit,
    onCreateNew: () -> Unit,
) {
    val p = AeroTheme.palette
    val s = AeroStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = p.sheetBottom,
        contentColor = p.textPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 26.dp)) {
            Text(s.addToPlaylist, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = p.textPrimary))
            Text(currentSong.title, style = MaterialTheme.typography.bodySmall.copy(color = p.textSecondary))
            Spacer(modifier = Modifier.height(14.dp))
            GlassCard(
                onClick = {
                    onDismiss()
                    onCreateNew()
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = p.accentPrimary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(s.createNewPlaylist, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = p.textPrimary))
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.heightIn(max = 320.dp)) {
                items(uiState.playlists, key = { "add_${it.id}" }) { pl ->
                    val alreadyIn = pl.songIds.contains(currentSong.id)
                    val coverSong = pl.songIds.firstNotNullOfOrNull { id ->
                        uiState.songs.find { it.id == id }
                    }
                    GlassCard(onClick = { onAddToPlaylist(pl.id) }, modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (coverSong != null) {
                                SongArtworkImage(song = coverSong, contentDescription = s.playlistTitle(pl), modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp)))
                            } else {
                                ArtworkImage(artwork = pl.artwork, contentDescription = s.playlistTitle(pl), modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp)))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(s.playlistTitle(pl), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = p.textPrimary))
                                Text(s.songsCountLabel(uiState.displaySongCount(pl)), style = MaterialTheme.typography.bodySmall.copy(color = p.textSecondary, fontFeatureSettings = "tnum"))
                            }
                            if (alreadyIn) Icon(Icons.Rounded.Check, contentDescription = null, tint = p.accentPrimary)
                            else Icon(Icons.Rounded.Add, contentDescription = null, tint = p.iconPrimary)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistDetailBottomSheet(
    playlist: Playlist,
    uiState: MusicUiState,
    onDismiss: () -> Unit,
    onPlayAll: () -> Unit,
    onPlaySong: (Song) -> Unit,
    onDelete: (() -> Unit)?,
) {
    val p = AeroTheme.palette
    val s = AeroStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val tracks = remember(playlist, uiState.songs) {
        playlist.songIds.mapNotNull { id -> uiState.songs.find { it.id == id } }
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = p.sheetBottom,
        contentColor = p.textPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth().heightIn(max = 560.dp).padding(horizontal = 20.dp).padding(bottom = 26.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val coverSong = tracks.firstOrNull()
                if (coverSong != null) {
                    SongArtworkImage(song = coverSong, contentDescription = s.playlistTitle(playlist), modifier = Modifier.size(72.dp).clip(RoundedCornerShape(18.dp)).border(1.dp, p.glassBorderGlow, RoundedCornerShape(18.dp)))
                } else {
                    ArtworkImage(artwork = playlist.artwork, contentDescription = s.playlistTitle(playlist), modifier = Modifier.size(72.dp).clip(RoundedCornerShape(18.dp)).border(1.dp, p.glassBorderGlow, RoundedCornerShape(18.dp)))
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(s.playlistTitle(playlist), style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, color = p.textPrimary), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${s.songsCountLabel(uiState.displaySongCount(playlist))} · ${s.playlistSubtitle(playlist)}", style = MaterialTheme.typography.bodySmall.copy(color = p.textSecondary, fontFeatureSettings = "tnum"), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (onDelete != null) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = s.deletePlaylist, tint = HeartPink)
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onPlayAll,
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = p.accentPrimary),
                modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = OnAccentWhite)
                Spacer(modifier = Modifier.width(6.dp))
                Text(s.playAll, color = OnAccentWhite, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(14.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (tracks.isEmpty()) {
                    item {
                        Text(s.emptyPlaylist, style = MaterialTheme.typography.bodyMedium.copy(color = p.textSecondary))
                    }
                } else {
                    if (uiState.songDisplayMode == SongDisplayMode.GRID) {
                        items(tracks.chunked(2), key = { row -> "pld_grid_${row.first().id}" }) { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                row.forEach { song ->
                                    SongGridCard(
                                        song = song,
                                        isCurrentSong = uiState.currentSong?.id == song.id,
                                        isPlaying = uiState.isPlaying,
                                        onClick = { onPlaySong(song) },
                                        onPlayClick = { onPlaySong(song) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    } else {
                        items(tracks, key = { "pld_${it.id}" }) { song ->
                            TrackRowCard(
                                song = song,
                                isCurrentSong = uiState.currentSong?.id == song.id,
                                isPlaying = uiState.isPlaying,
                                onClick = { onPlaySong(song) },
                                onPlayClick = { onPlaySong(song) },
                                trailingBadge = formatTime(song.durationSeconds),
                                compact = uiState.songDisplayMode == SongDisplayMode.COMPACT,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsBottomSheet(uiState: MusicUiState, onDismiss: () -> Unit) {
    val p = AeroTheme.palette
    val s = AeroStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = p.sheetBottom,
        contentColor = p.textPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(s.notificationsTitle, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = p.textPrimary))
            Spacer(modifier = Modifier.height(4.dp))
            uiState.notifications.forEach { n ->
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(n.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = p.textPrimary))
                            Text(n.timeAgo, style = MaterialTheme.typography.labelSmall.copy(color = p.textMuted))
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(n.body, style = MaterialTheme.typography.bodySmall.copy(color = p.textSecondary))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileMenuBottomSheet(
    uiState: MusicUiState,
    onDismiss: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenPremium: () -> Unit,
    onToggleAudioOutput: () -> Unit,
) {
    val p = AeroTheme.palette
    val s = AeroStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = p.sheetBottom,
        contentColor = p.textPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                UserAvatarBadge(size = 56.dp)
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(stringResource(R.string.greeting_user_name), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = p.textPrimary))
                        GoldCrownBadge(size = 20.dp)
                    }
                    Text(if (uiState.activePlanId != null) s.premiumMemberDesc else s.freeListenerDesc, style = MaterialTheme.typography.bodySmall.copy(color = p.textSecondary))
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassCard(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("${uiState.playlists.size}", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold, color = p.textPrimary, fontFeatureSettings = "tnum"))
                        Text(s.playlistsStat, style = MaterialTheme.typography.bodySmall.copy(color = p.textSecondary))
                    }
                }
                GlassCard(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("${uiState.favoriteSongIds.size}", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold, color = p.textPrimary, fontFeatureSettings = "tnum"))
                        Text(s.favoritesStat, style = MaterialTheme.typography.bodySmall.copy(color = p.textSecondary))
                    }
                }
            }
            GlassCard(
                onClick = {
                    onDismiss()
                    onOpenEqualizer()
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = p.accentPrimary)
                    Column {
                        Text(s.equalizerTitle, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = p.textPrimary))
                        Text("${s.presetPrefix}: ${uiState.selectedEqPreset}", style = MaterialTheme.typography.bodySmall.copy(color = p.textSecondary))
                    }
                }
            }
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(s.audioOutput, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = p.textPrimary))
                        Text(s.audioOutputSub, style = MaterialTheme.typography.bodySmall.copy(color = p.textSecondary))
                    }
                    Switch(checked = uiState.isAudioEnabled, onCheckedChange = { onToggleAudioOutput() }, colors = SwitchDefaults.colors(checkedTrackColor = p.accentPrimary))
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(25.dp))
                    .background(Brush.horizontalGradient(listOf(p.accentPrimary, p.accentSecondary)))
                    .clickable {
                        onDismiss()
                        onOpenPremium()
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(s.explorePremiumCta, color = OnAccentWhite, fontWeight = FontWeight.Bold)
            }
        }
    }
}
