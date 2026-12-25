package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R
import com.example.data.Song
import com.example.data.SongDisplayMode
import com.example.ui.components.DeviceAudioStatusCard
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassCircleIconButton
import com.example.ui.components.GoldCrownBadge
import com.example.ui.components.SongArtworkImage
import com.example.ui.components.SongGridCard
import com.example.ui.components.TrackRowCard
import com.example.ui.components.UserAvatarBadge
import com.example.ui.i18n.AeroStrings
import com.example.ui.i18n.songsCountLabel
import com.example.ui.theme.AeroTheme
import com.example.ui.theme.GoldCrown
import com.example.ui.theme.GoldCrownDeep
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
    onScopedTrackClick: (Song, List<Song>, String, Boolean) -> Unit,
) {
    val p = AeroTheme.palette
    val s = AeroStrings.current
    val favoriteSongs = remember(uiState.songs, uiState.favoriteSongIds) {
        uiState.songs.filter { it.id in uiState.favoriteSongIds }
    }
    var openCollection by remember { mutableStateOf<HomeCollection?>(null) }

    if (openCollection != null) {
        BackHandler { openCollection = null }
        val collection = requireNotNull(openCollection)
        val collectionSongs = when (collection) {
            HomeCollection.FAVORITES -> favoriteSongs
            HomeCollection.RECENTLY_ADDED -> uiState.songs
        }
        val title = when (collection) {
            HomeCollection.FAVORITES -> s.favoritesTitle
            HomeCollection.RECENTLY_ADDED -> s.recentlyAddedTitle
        }
        HomeCollectionScreen(
            uiState = uiState,
            title = title,
            songs = collectionSongs,
            isFavorites = collection == HomeCollection.FAVORITES,
            bottomPadding = bottomPadding,
            onBack = { openCollection = null },
            onSongClick = { song -> onScopedTrackClick(song, collectionSongs, title, true) },
            onSongPlayClick = { song -> onScopedTrackClick(song, collectionSongs, title, false) },
            onPlayAll = {
                collectionSongs.firstOrNull()?.let { song ->
                    onScopedTrackClick(song, collectionSongs, title, true)
                }
            },
            onRequestAudioPermission = onRequestAudioPermission,
            onOpenAppSettings = onOpenAppSettings,
            onRetryAudioScan = onRetryAudioScan,
        )
    } else {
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
            HomeLibraryCard(
                title = s.favoritesTitle,
                songCount = favoriteSongs.size,
                icon = Icons.Rounded.Favorite,
                iconTint = HeartPink,
                testTag = "home_favorites_card",
                onClick = { openCollection = HomeCollection.FAVORITES },
                onPlayClick = {
                    favoriteSongs.firstOrNull()?.let { song ->
                        onScopedTrackClick(song, favoriteSongs, s.favoritesTitle, true)
                    }
                },
            )
        }

        item {
            HomeLibraryCard(
                title = s.recentlyAddedTitle,
                songCount = uiState.songs.size,
                icon = Icons.Rounded.History,
                iconTint = GoldCrown,
                testTag = "home_recently_added_card",
                onClick = { openCollection = HomeCollection.RECENTLY_ADDED },
                onPlayClick = {
                    uiState.songs.firstOrNull()?.let { song ->
                        onScopedTrackClick(song, uiState.songs, s.recentlyAddedTitle, true)
                    }
                },
            )
        }
        }
    }
}

@Composable
private fun HomeLibraryCard(
    title: String,
    songCount: Int,
    icon: ImageVector,
    iconTint: androidx.compose.ui.graphics.Color,
    testTag: String,
    onClick: () -> Unit,
    onPlayClick: () -> Unit,
) {
    val p = AeroTheme.palette
    val s = AeroStrings.current
    GlassCard(
        shape = RoundedCornerShape(24.dp),
        borderColor = GoldCrown.copy(alpha = if (p.isDark) 0.42f else 0.3f),
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().testTag(testTag),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(17.dp))
                    .background(GoldCrown.copy(alpha = if (p.isDark) 0.14f else 0.2f))
                    .border(1.dp, GoldCrown.copy(alpha = 0.48f), RoundedCornerShape(17.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(26.dp),
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = p.textPrimary,
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = s.songsCountLabel(songCount),
                    style = MaterialTheme.typography.bodySmall.copy(color = p.textSecondary),
                )
            }
            IconButton(
                onClick = onPlayClick,
                enabled = songCount > 0,
                modifier = Modifier.testTag("${testTag}_play"),
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(
                            androidx.compose.ui.graphics.Brush.linearGradient(
                                listOf(GoldCrown, GoldCrownDeep),
                            ),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(R.string.cd_play),
                        tint = OnAccentWhite,
                        modifier = Modifier.size(23.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeCollectionScreen(
    uiState: MusicUiState,
    title: String,
    songs: List<Song>,
    isFavorites: Boolean,
    bottomPadding: PaddingValues,
    onBack: () -> Unit,
    onSongClick: (Song) -> Unit,
    onSongPlayClick: (Song) -> Unit,
    onPlayAll: () -> Unit,
    onRequestAudioPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onRetryAudioScan: () -> Unit,
) {
    val p = AeroTheme.palette
    val s = AeroStrings.current
    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 8.dp,
            bottom = bottomPadding.calculateBottomPadding(),
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("home_collection_back")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_close),
                        tint = p.iconPrimary,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = p.textPrimary,
                        ),
                    )
                    Text(
                        text = s.songsCountLabel(songs.size),
                        style = MaterialTheme.typography.bodySmall.copy(color = p.textSecondary),
                    )
                }
                IconButton(
                    onClick = onPlayAll,
                    enabled = songs.isNotEmpty(),
                    modifier = Modifier.testTag("home_collection_play_all"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(R.string.cd_play),
                        tint = if (songs.isNotEmpty()) GoldCrown else p.iconMuted,
                    )
                }
            }
        }

        if (songs.isEmpty() && isFavorites) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth().testTag("home_collection_empty")) {
                    Text(
                        text = s.noFavoriteSongs,
                        style = MaterialTheme.typography.bodyMedium.copy(color = p.textSecondary),
                        modifier = Modifier.padding(18.dp),
                    )
                }
            }
        } else if (songs.isEmpty()) {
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
                items(songs.chunked(2), key = { row -> "collection_grid_${row.first().id}" }) { row ->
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
                items(songs, key = { "collection_${it.id}" }) { song ->
                    TrackRowCard(
                        song = song,
                        isCurrentSong = uiState.currentSong?.id == song.id,
                        isPlaying = uiState.isPlaying,
                        onClick = { onSongClick(song) },
                        onPlayClick = { onSongPlayClick(song) },
                        compact = uiState.songDisplayMode == SongDisplayMode.COMPACT,
                    )
                }
            }
        }
    }
}

private enum class HomeCollection {
    FAVORITES,
    RECENTLY_ADDED,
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
