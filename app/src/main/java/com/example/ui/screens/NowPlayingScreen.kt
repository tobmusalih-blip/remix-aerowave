package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.RepeatMode
import com.example.data.Song
import com.example.ui.components.ArtworkImage
import com.example.ui.components.GlassCard
import com.example.ui.components.IridescentBackground
import com.example.ui.i18n.AeroStrings
import com.example.ui.i18n.playlistTitle
import com.example.ui.theme.AeroTheme
import com.example.ui.theme.HeartPink
import com.example.ui.theme.OnAccentWhite
import com.example.ui.theme.TabularTimestampStyle
import com.example.viewmodel.MusicUiState
import com.example.viewmodel.formatTime

@Composable
fun NowPlayingScreen(
    uiState: MusicUiState,
    song: Song,
    onCollapse: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Int) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenQueueLyrics: (Int) -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenAddToPlaylist: () -> Unit,
) {
    BackHandler(onBack = onCollapse)

    val p = AeroTheme.palette
    val s = AeroStrings.current
    val isFavorite = uiState.favoriteSongIds.contains(song.id)
    val artScale by animateFloatAsState(
        targetValue = if (uiState.isPlaying) 1.0f else 0.94f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 260f),
        label = "art_scale",
    )
    var menuExpanded by remember { mutableStateOf(false) }

    val displayContext = uiState.currentContextPlaylistId?.let { plId ->
        uiState.playlists.find { it.id == plId }?.let { pl ->
            "${s.playlistPrefix} · ${s.playlistTitle(pl)}"
        }
    } ?: uiState.currentContextLabel

    IridescentBackground(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 520.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onCollapse, modifier = Modifier.testTag("now_playing_collapse")) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = stringResource(R.string.cd_collapse),
                            tint = p.iconPrimary,
                            modifier = Modifier.size(30.dp),
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = s.nowPlaying,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = p.textPrimary,
                            ),
                        )
                        Text(
                            text = displayContext,
                            style = MaterialTheme.typography.bodySmall.copy(color = p.textSecondary, fontSize = 12.sp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Box {
                        IconButton(onClick = { menuExpanded = true }, modifier = Modifier.testTag("now_playing_more")) {
                            Icon(Icons.Rounded.MoreVert, contentDescription = stringResource(R.string.cd_more), tint = p.iconPrimary, modifier = Modifier.size(24.dp))
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            modifier = Modifier.background(p.menuSurface),
                        ) {
                            DropdownMenuItem(
                                text = { Text(s.addToPlaylist, color = p.textPrimary) },
                                onClick = {
                                    menuExpanded = false
                                    onOpenAddToPlaylist()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text(s.viewLyrics, color = p.textPrimary) },
                                onClick = {
                                    menuExpanded = false
                                    onOpenQueueLyrics(1)
                                },
                            )
                            DropdownMenuItem(
                                text = { Text(s.equalizerTitle, color = p.textPrimary) },
                                onClick = {
                                    menuExpanded = false
                                    onOpenEqualizer()
                                },
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Box(
                    modifier = Modifier.fillMaxWidth(0.92f).aspectRatio(1f).scale(artScale),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize(0.95f)
                            .shadow(28.dp, RoundedCornerShape(30.dp), ambientColor = p.accentPrimary.copy(alpha = 0.45f), spotColor = p.accentSecondary.copy(alpha = 0.45f))
                            .clip(RoundedCornerShape(30.dp))
                            .border(1.5.dp, p.glassBorderGlow, RoundedCornerShape(30.dp)),
                    ) {
                        ArtworkImage(artwork = song.artwork, contentDescription = song.title, modifier = Modifier.fillMaxSize())
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))

                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = song.title,
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, fontSize = 25.sp, color = p.textPrimary),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = song.artist,
                            style = MaterialTheme.typography.bodyLarge.copy(color = p.textSecondary, fontWeight = FontWeight.Medium),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    IconButton(onClick = onToggleFavorite, modifier = Modifier.testTag("now_playing_favorite")) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Brush.verticalGradient(listOf(p.glassFillTop, p.glassFillBottom)))
                                .border(1.dp, p.glassBorderGlow, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = stringResource(R.string.cd_favorite),
                                tint = if (isFavorite) HeartPink else p.iconPrimary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                val progress = if (song.durationSeconds > 0) uiState.positionSeconds.toFloat() / song.durationSeconds.toFloat() else 0f
                var isDragging by remember { mutableStateOf(false) }
                var dragFraction by remember { mutableFloatStateOf(progress) }
                val displayedFraction = if (isDragging) dragFraction else progress

                FrostedScrubberBar(
                    fraction = displayedFraction.coerceIn(0f, 1f),
                    onSeekStart = { frac ->
                        isDragging = true
                        dragFraction = frac
                    },
                    onSeekDrag = { frac -> dragFraction = frac },
                    onSeekEnd = {
                        isDragging = false
                        onSeekTo((dragFraction * song.durationSeconds).toInt())
                    },
                    modifier = Modifier.fillMaxWidth().testTag("now_playing_scrubber"),
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        text = formatTime((displayedFraction * song.durationSeconds).toInt()),
                        style = TabularTimestampStyle.copy(color = p.textSecondary),
                    )
                    Text(
                        text = formatTime(song.durationSeconds),
                        style = TabularTimestampStyle.copy(color = p.textSecondary),
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onToggleShuffle, modifier = Modifier.testTag("now_playing_shuffle")) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Rounded.Shuffle,
                                contentDescription = stringResource(R.string.cd_shuffle),
                                tint = if (uiState.shuffleEnabled) p.accentPrimary else p.iconPrimary,
                                modifier = Modifier.size(23.dp),
                            )
                            if (uiState.shuffleEnabled) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Box(modifier = Modifier.size(4.dp).clip(CircleShape).background(p.accentPrimary))
                            }
                        }
                    }

                    IconButton(onClick = onPrevious, modifier = Modifier.testTag("now_playing_previous")) {
                        Icon(Icons.Rounded.SkipPrevious, contentDescription = stringResource(R.string.cd_previous), tint = p.iconPrimary, modifier = Modifier.size(34.dp))
                    }

                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(76.dp)
                            .shadow(18.dp, CircleShape, ambientColor = p.accentPrimary.copy(alpha = 0.45f), spotColor = p.accentSecondary.copy(alpha = 0.45f))
                            .clip(CircleShape)
                            .background(Brush.verticalGradient(listOf(p.playButtonBgTop, p.playButtonBgBottom)))
                            .clickable(onClick = onTogglePlayPause)
                            .testTag("now_playing_play_pause"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (uiState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = stringResource(if (uiState.isPlaying) R.string.cd_pause else R.string.cd_play),
                            tint = p.playButtonIcon,
                            modifier = Modifier.size(36.dp),
                        )
                    }

                    IconButton(onClick = onNext, modifier = Modifier.testTag("now_playing_next")) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = stringResource(R.string.cd_next), tint = p.iconPrimary, modifier = Modifier.size(34.dp))
                    }

                    IconButton(onClick = onCycleRepeat, modifier = Modifier.testTag("now_playing_repeat")) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = if (uiState.repeatMode == RepeatMode.ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                                contentDescription = stringResource(R.string.cd_repeat),
                                tint = if (uiState.repeatMode != RepeatMode.OFF) p.accentPrimary else p.iconPrimary,
                                modifier = Modifier.size(23.dp),
                            )
                            if (uiState.repeatMode != RepeatMode.OFF) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Box(modifier = Modifier.size(4.dp).clip(CircleShape).background(p.accentPrimary))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f, fill = true))
                Spacer(modifier = Modifier.height(26.dp))

                GlassCard(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp, horizontal = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = { onOpenQueueLyrics(1) }, modifier = Modifier.weight(1f).testTag("now_playing_lyrics_button")) {
                            Icon(Icons.Rounded.QueueMusic, contentDescription = s.lyricsTab, tint = p.iconPrimary, modifier = Modifier.size(24.dp))
                        }
                        IconButton(onClick = onOpenEqualizer, modifier = Modifier.weight(1f).testTag("now_playing_equalizer_button")) {
                            Icon(Icons.Rounded.Equalizer, contentDescription = s.equalizerTitle, tint = p.iconPrimary, modifier = Modifier.size(24.dp))
                        }
                        IconButton(onClick = onOpenAddToPlaylist, modifier = Modifier.weight(1f).testTag("now_playing_playlist_button")) {
                            Icon(Icons.Rounded.Tune, contentDescription = s.tabPlaylists, tint = p.iconPrimary, modifier = Modifier.size(23.dp))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun FrostedScrubberBar(
    fraction: Float,
    onSeekStart: (Float) -> Unit,
    onSeekDrag: (Float) -> Unit,
    onSeekEnd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = AeroTheme.palette
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    Box(
        modifier = modifier
            .height(36.dp)
            .pointerInput(isRtl) {
                detectTapGestures { offset ->
                    val raw = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    onSeekStart(if (isRtl) 1f - raw else raw)
                    onSeekEnd()
                }
            }
            .pointerInput(isRtl) {
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        val raw = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                        onSeekStart(if (isRtl) 1f - raw else raw)
                    },
                    onDragEnd = { onSeekEnd() },
                    onDragCancel = { onSeekEnd() },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        val raw = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                        onSeekDrag(if (isRtl) 1f - raw else raw)
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(22.dp)) {
            val trackH = 5.dp.toPx()
            val y = (size.height - trackH) / 2f
            val thumbRadius = 8.dp.toPx()
            val activeW = (size.width * fraction).coerceIn(0f, size.width)
            val thumbX = if (isRtl) size.width - activeW else activeW
            val fillStartX = if (isRtl) size.width - activeW else 0f

            drawRoundRect(
                color = p.textMuted.copy(alpha = 0.32f),
                topLeft = Offset(0f, y),
                size = Size(size.width, trackH),
                cornerRadius = CornerRadius(trackH / 2f, trackH / 2f),
            )
            if (activeW > 0f) {
                val colors = if (isRtl) listOf(p.accentSecondary, p.accentPrimary) else listOf(p.accentPrimary, p.accentSecondary)
                drawRoundRect(
                    brush = Brush.horizontalGradient(colors),
                    topLeft = Offset(fillStartX, y),
                    size = Size(activeW, trackH),
                    cornerRadius = CornerRadius(trackH / 2f, trackH / 2f),
                )
            }
            drawCircle(p.accentSecondary.copy(alpha = 0.38f), radius = thumbRadius * 1.55f, center = Offset(thumbX, size.height / 2f))
            drawCircle(p.accentSecondary, radius = thumbRadius, center = Offset(thumbX, size.height / 2f))
            drawCircle(OnAccentWhite, radius = thumbRadius * 0.48f, center = Offset(thumbX, size.height / 2f))
        }
    }
}
