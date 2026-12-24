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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import com.example.R
import com.example.data.Song
import com.example.ui.components.DeviceAudioStatusCard
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassCircleIconButton
import com.example.ui.components.GoldCrownBadge
import com.example.ui.components.SongArtworkImage
import com.example.ui.components.TrackRowCard
import com.example.ui.components.UserAvatarBadge
import com.example.ui.i18n.AeroStrings
import com.example.ui.theme.AeroTheme
import com.example.ui.theme.HeartPink
import com.example.ui.theme.OnAccentWhite
import com.example.viewmodel.MusicUiState

@Composable
fun HomeScreen(
    uiState: MusicUiState,
    bottomPadding: PaddingValues,
    onMenuClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onAvatarClick: () -> Unit,
    onFilterClick: () -> Unit,
    onBrowseDeviceAudio: () -> Unit,
    onRequestAudioPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onRetryAudioScan: () -> Unit,
    onTrackClick: (Song) -> Unit,
    onTrackPlayClick: (Song) -> Unit,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    onFavoriteClick: (Song) -> Unit,
) {
    val p = AeroTheme.palette
    val s = AeroStrings.current
    val favoriteSongs = remember(uiState.songs, uiState.favoriteSongIds) {
        uiState.songs.filter { it.id in uiState.favoriteSongIds }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 8.dp,
            bottom = bottomPadding.calculateBottomPadding(),
        ),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onMenuClick, modifier = Modifier.testTag("home_menu_button")) {
                    Icon(
                        imageVector = Icons.Rounded.Menu,
                        contentDescription = stringResource(R.string.cd_menu),
                        tint = p.iconPrimary,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    GlassCircleIconButton(
                        onClick = onFilterClick,
                        icon = Icons.Rounded.Tune,
                        contentDescription = stringResource(R.string.cd_filter),
                        tint = p.accentPrimary,
                        visualSize = 40.dp,
                        modifier = Modifier.testTag("home_equalizer_button"),
                    )
                    GlassCircleIconButton(
                        onClick = onNotificationsClick,
                        icon = Icons.Outlined.Notifications,
                        contentDescription = stringResource(R.string.cd_notifications),
                        showBadgeDot = uiState.unreadNotificationCount > 0,
                        fillColor = androidx.compose.ui.graphics.Color.Transparent,
                        visualSize = 40.dp,
                        modifier = Modifier.testTag("home_notifications_button"),
                    )
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onAvatarClick)
                            .testTag("home_avatar_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        UserAvatarBadge(size = 38.dp)
                    }
                }
            }
        }

        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = s.goodMorning,
                    style = MaterialTheme.typography.bodyLarge.copy(color = p.textSecondary, fontWeight = FontWeight.Medium),
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.greeting_user_name),
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 30.sp,
                            color = p.textPrimary,
                        ),
                    )
                    GoldCrownBadge(size = 28.dp)
                }
            }
        }

        item {
            val song = uiState.currentSong
            if (song == null) {
                EmptyHeroCard(onBrowseDeviceAudio = onBrowseDeviceAudio)
            } else {
                HeroPlayerCard(
                    song = song,
                    isPlaying = uiState.isPlaying,
                    isFavorite = song.id in uiState.favoriteSongIds,
                    onTrackClick = { onTrackClick(song) },
                    onTogglePlay = { onTrackPlayClick(song) },
                    onPrevious = onPreviousClick,
                    onNext = onNextClick,
                    onToggleFavorite = { onFavoriteClick(song) },
                )
            }
        }

        item {
            SectionTitle(
                title = s.favoritesTitle,
                modifier = Modifier.testTag("home_favorites_section"),
            )
        }
        if (favoriteSongs.isEmpty()) {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth().testTag("home_favorites_empty"),
                ) {
                    Text(
                        text = s.noFavoriteSongs,
                        style = MaterialTheme.typography.bodyMedium.copy(color = p.textSecondary),
                        modifier = Modifier.padding(18.dp),
                    )
                }
            }
        } else {
            items(favoriteSongs, key = { "favorite_${it.id}" }) { song ->
                TrackRowCard(
                    song = song,
                    isCurrentSong = uiState.currentSong?.id == song.id,
                    isPlaying = uiState.isPlaying,
                    onClick = { onTrackClick(song) },
                    onPlayClick = { onTrackPlayClick(song) },
                )
            }
        }

        item {
            SectionTitle(
                title = s.recentlyAddedTitle,
                modifier = Modifier.testTag("home_recently_added_section"),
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
            items(uiState.songs.take(RECENT_TRACK_COUNT), key = { "recent_${it.id}" }) { song ->
                TrackRowCard(
                    song = song,
                    isCurrentSong = uiState.currentSong?.id == song.id,
                    isPlaying = uiState.isPlaying,
                    onClick = { onTrackClick(song) },
                    onPlayClick = { onTrackPlayClick(song) },
                )
            }
        }
    }
}

@Composable
private fun HeroPlayerCard(
    song: Song,
    isPlaying: Boolean,
    isFavorite: Boolean,
    onTrackClick: () -> Unit,
    onTogglePlay: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val p = AeroTheme.palette
    val s = AeroStrings.current
    GlassCard(
        shape = RoundedCornerShape(26.dp),
        borderColor = p.glassBorderGlow,
        modifier = Modifier.fillMaxWidth().testTag("home_hero_card"),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (isPlaying) s.nowPlaying else s.lastPlayedTitle,
                style = MaterialTheme.typography.labelLarge.copy(
                    color = p.accentPrimary,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Row(
                modifier = Modifier.fillMaxWidth().clickable(onClick = onTrackClick),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SongArtworkImage(
                    song = song,
                    contentDescription = song.title,
                    modifier = Modifier
                        .size(100.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .border(1.dp, p.glassBorderGlow, RoundedCornerShape(18.dp)),
                )
                Spacer(modifier = Modifier.size(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = p.textPrimary,
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = song.artist,
                        style = MaterialTheme.typography.bodyMedium.copy(color = p.textSecondary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onPrevious,
                    modifier = Modifier.testTag("home_hero_previous"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = stringResource(R.string.cd_previous),
                        tint = p.iconPrimary,
                    )
                }
                IconButton(
                    onClick = onTogglePlay,
                    modifier = Modifier.testTag("home_hero_play_pause"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                androidx.compose.ui.graphics.Brush.linearGradient(
                                    listOf(p.accentPrimary, p.accentSecondary),
                                ),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = stringResource(if (isPlaying) R.string.cd_pause else R.string.cd_play),
                            tint = OnAccentWhite,
                        )
                    }
                }
                IconButton(
                    onClick = onNext,
                    modifier = Modifier.testTag("home_hero_next"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = stringResource(R.string.cd_next),
                        tint = p.iconPrimary,
                    )
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("home_hero_favorite"),
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = stringResource(R.string.cd_favorite),
                        tint = if (isFavorite) HeartPink else p.iconPrimary,
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyHeroCard(onBrowseDeviceAudio: () -> Unit) {
    val p = AeroTheme.palette
    val s = AeroStrings.current
    GlassCard(
        shape = RoundedCornerShape(26.dp),
        modifier = Modifier.fillMaxWidth().testTag("home_hero_card"),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = s.lastPlayedTitle,
                style = MaterialTheme.typography.labelLarge.copy(
                    color = p.accentPrimary,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Text(
                text = s.noLastPlayedTitle,
                style = MaterialTheme.typography.titleMedium.copy(color = p.textPrimary),
            )
            Text(
                text = s.noLastPlayedBody,
                style = MaterialTheme.typography.bodySmall.copy(color = p.textSecondary),
            )
            TextButton(onClick = onBrowseDeviceAudio) {
                Text(s.browseDeviceAudio, color = p.accentPrimary)
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String, modifier: Modifier = Modifier) {
    val p = AeroTheme.palette
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 19.sp,
            color = p.textPrimary,
        ),
        modifier = modifier.fillMaxWidth(),
    )
}

private const val RECENT_TRACK_COUNT = 5
