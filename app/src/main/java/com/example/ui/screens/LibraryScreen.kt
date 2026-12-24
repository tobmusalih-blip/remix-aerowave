package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AlbumInfo
import com.example.data.ArtistInfo
import com.example.data.LibraryFilter
import com.example.data.Playlist
import com.example.data.Song
import com.example.ui.components.ArtworkImage
import com.example.ui.components.DeviceAudioStatusCard
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassCircleIconButton
import com.example.ui.components.TrackRowCard
import com.example.ui.i18n.AeroStrings
import com.example.ui.i18n.libraryFilterLabel
import com.example.ui.i18n.playlistTitle
import com.example.ui.i18n.songsCountLabel
import com.example.ui.theme.AeroTheme
import com.example.ui.theme.OnAccentWhite
import com.example.viewmodel.MusicUiState
import com.example.viewmodel.formatTime

@Composable
fun LibraryScreen(
    uiState: MusicUiState,
    bottomPadding: PaddingValues,
    onSearchToggle: () -> Unit,
    onSearchChange: (String) -> Unit,
    onCreatePlaylistClick: () -> Unit,
    onSelectFilter: (LibraryFilter) -> Unit,
    onPlaylistClick: (Playlist) -> Unit,
    onPlaylistPlayClick: (Playlist) -> Unit,
    onDeletePlaylist: (Playlist) -> Unit,
    onAddCurrentSongToPlaylist: (Playlist) -> Unit,
    onTrackClick: (Song) -> Unit,
    onTrackPlayClick: (Song) -> Unit,
    onAlbumClick: (AlbumInfo) -> Unit,
    onArtistClick: (ArtistInfo) -> Unit,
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = s.myLibrary,
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, fontSize = 27.sp, color = p.textPrimary),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        GlassCircleIconButton(
                            onClick = onSearchToggle,
                            icon = Icons.Rounded.Search,
                            contentDescription = stringResource(R.string.cd_search),
                            visualSize = 40.dp,
                            modifier = Modifier.testTag("library_search_toggle"),
                        )
                        GlassCircleIconButton(
                            onClick = onCreatePlaylistClick,
                            icon = Icons.Rounded.Add,
                            contentDescription = s.createNewPlaylist,
                            tint = p.accentPrimary,
                            visualSize = 40.dp,
                            modifier = Modifier.testTag("library_add_playlist_button"),
                        )
                    }
                }
            }

            if (uiState.isLibrarySearchExpanded) {
                item {
                    GlassCard(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Search, contentDescription = null, tint = p.textSecondary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Box(modifier = Modifier.weight(1f)) {
                                if (uiState.librarySearchQuery.isEmpty()) {
                                    Text(s.filterLibraryHint, style = MaterialTheme.typography.bodyMedium.copy(color = p.textSecondary))
                                }
                                BasicTextField(
                                    value = uiState.librarySearchQuery,
                                    onValueChange = onSearchChange,
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = p.textPrimary),
                                    cursorBrush = SolidColor(p.accentPrimary),
                                    modifier = Modifier.fillMaxWidth().testTag("library_search_input"),
                                )
                            }
                        }
                    }
                }
            }

            item {
                LazyRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(LibraryFilter.entries) { filter ->
                        val isSelected = uiState.libraryFilter == filter
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(
                                    if (isSelected) Brush.horizontalGradient(listOf(p.accentPrimary, p.accentSecondary))
                                    else Brush.horizontalGradient(listOf(p.glassFillTop, p.glassFillBottom)),
                                )
                                .border(1.dp, if (isSelected) p.accentPrimary else p.glassBorder, RoundedCornerShape(24.dp))
                                .clickable { onSelectFilter(filter) }
                                .padding(horizontal = 18.dp)
                                .testTag("library_filter_${filter.name.lowercase()}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = s.libraryFilterLabel(filter),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) OnAccentWhite else p.textSecondary,
                                    fontSize = 13.sp,
                                ),
                            )
                        }
                    }
                }
            }

            when (uiState.libraryFilter) {
                LibraryFilter.PLAYLISTS -> {
                    item {
                        GlassCard(
                            shape = RoundedCornerShape(22.dp),
                            onClick = onCreatePlaylistClick,
                            modifier = Modifier.fillMaxWidth().testTag("create_playlist_card"),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Brush.linearGradient(listOf(p.accentPrimary.copy(alpha = 0.2f), p.accentSecondary.copy(alpha = 0.16f))))
                                        .border(1.dp, p.glassBorderGlow, RoundedCornerShape(16.dp)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = s.createNewPlaylist, tint = p.accentPrimary, modifier = Modifier.size(28.dp))
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(s.createNewPlaylist, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = p.textPrimary))
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(s.createNewPlaylistSub, style = MaterialTheme.typography.bodySmall.copy(color = p.textSecondary))
                                }
                            }
                        }
                    }

                    itemsIndexed(uiState.filteredLibraryPlaylists, key = { _, it -> it.id }) { _, playlist ->
                        val title = s.playlistTitle(playlist)
                        PlaylistRowCard(
                            playlist = playlist,
                            displayTitle = title,
                            songCountLabel = s.songsCountLabel(uiState.displaySongCount(playlist)),
                            isCurrentlyPlaying = uiState.isPlaying && uiState.currentContextPlaylistId == playlist.id,
                            onClick = { onPlaylistClick(playlist) },
                            onPlayClick = { onPlaylistPlayClick(playlist) },
                            onAddCurrentSong = if (uiState.currentSong != null) {
                                { onAddCurrentSongToPlaylist(playlist) }
                            } else {
                                null
                            },
                            onDelete = if (playlist.isCustom) ({ onDeletePlaylist(playlist) }) else null,
                        )
                    }
                }

                LibraryFilter.SONGS -> {
                    if (uiState.songs.isEmpty()) {
                        item {
                            DeviceAudioStatusCard(
                                uiState = uiState,
                                onRequestPermission = onRequestAudioPermission,
                                onOpenSettings = onOpenAppSettings,
                                onRetry = onRetryAudioScan,
                            )
                        }
                    } else if (uiState.filteredLibrarySongs.isEmpty()) {
                        item {
                            Text(s.noMatchesTitle, color = p.textSecondary)
                        }
                    } else {
                        items(uiState.filteredLibrarySongs, key = { it.id }) { song ->
                            TrackRowCard(
                                song = song,
                                isCurrentSong = uiState.currentSong?.id == song.id,
                                isPlaying = uiState.isPlaying,
                                onClick = { onTrackClick(song) },
                                onPlayClick = { onTrackPlayClick(song) },
                                trailingBadge = formatTime(song.durationSeconds),
                            )
                        }
                    }
                }

                LibraryFilter.ALBUMS -> {
                    if (uiState.albums.isEmpty()) {
                        item {
                            DeviceAudioStatusCard(
                                uiState = uiState,
                                onRequestPermission = onRequestAudioPermission,
                                onOpenSettings = onOpenAppSettings,
                                onRetry = onRetryAudioScan,
                            )
                        }
                    } else {
                        items(uiState.albums.chunked(2)) { pair ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                pair.forEach { album ->
                                    AlbumGridCard(album = album, onClick = { onAlbumClick(album) }, modifier = Modifier.weight(1f))
                                }
                                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                LibraryFilter.ARTISTS -> {
                    if (uiState.artists.isEmpty()) {
                        item {
                            DeviceAudioStatusCard(
                                uiState = uiState,
                                onRequestPermission = onRequestAudioPermission,
                                onOpenSettings = onOpenAppSettings,
                                onRetry = onRetryAudioScan,
                            )
                        }
                    } else {
                        items(uiState.artists, key = { it.id }) { artist ->
                            ArtistRowCard(artist = artist, songCountLabel = s.songsCountLabel(artist.trackCount), onClick = { onArtistClick(artist) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaylistRowCard(
    playlist: Playlist,
    displayTitle: String,
    songCountLabel: String,
    isCurrentlyPlaying: Boolean,
    onClick: () -> Unit,
    onPlayClick: () -> Unit,
    onAddCurrentSong: (() -> Unit)?,
    onDelete: (() -> Unit)?,
) {
    val p = AeroTheme.palette
    val s = AeroStrings.current
    var menuExpanded by remember { mutableStateOf(false) }

    GlassCard(
        shape = RoundedCornerShape(22.dp),
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().testTag("playlist_row_${playlist.id}"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ArtworkImage(
                artwork = playlist.artwork,
                contentDescription = displayTitle,
                modifier = Modifier.size(56.dp).clip(RoundedCornerShape(14.dp)).border(1.dp, p.glassBorder, RoundedCornerShape(14.dp)),
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = displayTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = p.textPrimary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = songCountLabel,
                    style = MaterialTheme.typography.bodySmall.copy(color = p.textSecondary, fontFeatureSettings = "tnum"),
                )
            }
            IconButton(onClick = onPlayClick, modifier = Modifier.testTag("playlist_play_${playlist.id}")) {
                Box(
                    modifier = Modifier.size(34.dp).clip(CircleShape).background(Brush.linearGradient(listOf(p.accentPrimary, p.accentSecondary))),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isCurrentlyPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(if (isCurrentlyPlaying) R.string.cd_pause else R.string.cd_play),
                        tint = OnAccentWhite,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
            Box {
                IconButton(onClick = { menuExpanded = true }, modifier = Modifier.testTag("playlist_more_${playlist.id}")) {
                    Icon(Icons.Rounded.MoreHoriz, contentDescription = stringResource(R.string.cd_more), tint = p.iconPrimary, modifier = Modifier.size(22.dp))
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    modifier = Modifier.background(p.menuSurface),
                ) {
                    DropdownMenuItem(
                        text = { Text(s.playPlaylist, color = p.textPrimary) },
                        onClick = {
                            menuExpanded = false
                            onPlayClick()
                        },
                    )
                    if (onAddCurrentSong != null) {
                        DropdownMenuItem(
                            text = { Text(s.addCurrentSong, color = p.textPrimary) },
                            onClick = {
                                menuExpanded = false
                                onAddCurrentSong()
                            },
                        )
                    }
                    if (onDelete != null) {
                        DropdownMenuItem(
                            text = { Text(s.deletePlaylist, color = p.textPrimary) },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AlbumGridCard(album: AlbumInfo, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val p = AeroTheme.palette
    val s = AeroStrings.current
    GlassCard(shape = RoundedCornerShape(22.dp), onClick = onClick, modifier = modifier.testTag("album_card_${album.id}")) {
        Column(modifier = Modifier.padding(10.dp)) {
            ArtworkImage(artwork = album.artwork, contentDescription = album.title, modifier = Modifier.fillMaxWidth().height(132.dp).clip(RoundedCornerShape(16.dp)))
            Spacer(modifier = Modifier.height(10.dp))
            Text(album.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = p.textPrimary), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Rounded.Album, contentDescription = null, tint = p.textMuted, modifier = Modifier.size(13.dp))
                Text("${album.artist} · ${s.songsCountLabel(album.trackCount)}", style = MaterialTheme.typography.bodySmall.copy(color = p.textSecondary, fontFeatureSettings = "tnum"), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun ArtistRowCard(artist: ArtistInfo, songCountLabel: String, onClick: () -> Unit) {
    val p = AeroTheme.palette
    GlassCard(shape = RoundedCornerShape(22.dp), onClick = onClick, modifier = Modifier.fillMaxWidth().testTag("artist_row_${artist.id}")) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ArtworkImage(
                artwork = artist.artwork,
                contentDescription = artist.name,
                modifier = Modifier.size(56.dp).clip(CircleShape).border(1.5.dp, p.glassBorderGlow, CircleShape),
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(artist.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = p.textPrimary))
                Text(songCountLabel, style = MaterialTheme.typography.bodySmall.copy(color = p.textSecondary, fontFeatureSettings = "tnum"))
            }
            Box(
                modifier = Modifier.size(34.dp).clip(CircleShape).background(Brush.linearGradient(listOf(p.accentPrimary, p.accentSecondary))),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = stringResource(R.string.cd_play), tint = OnAccentWhite, modifier = Modifier.size(18.dp))
            }
        }
    }
}
