package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ExploreMoodCard
import com.example.data.MusicCategory
import com.example.data.MusicRepository
import com.example.data.Song
import com.example.ui.components.ArtworkImage
import com.example.ui.components.GlassCard
import com.example.ui.components.TrackRowCard
import com.example.ui.i18n.AeroStrings
import com.example.ui.i18n.categoryLabel
import com.example.ui.theme.AeroTheme
import com.example.ui.theme.CardDarkOverlay
import com.example.ui.theme.CardTransparent
import com.example.ui.theme.OnAccentWhite
import com.example.ui.theme.OnImageSecondary
import com.example.ui.theme.OnImageWhite
import com.example.viewmodel.MusicUiState

@Composable
fun ExploreScreen(
    uiState: MusicUiState,
    bottomPadding: PaddingValues,
    onMoodClick: (MusicCategory) -> Unit,
    onSongClick: (Song) -> Unit,
    onSongPlayClick: (Song) -> Unit,
) {
    val p = AeroTheme.palette
    val s = AeroStrings.current
    val moodRows = MusicRepository.exploreMoods.chunked(2)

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
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = s.navExplore,
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, fontSize = 27.sp, color = p.textPrimary),
                        )
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = p.accentPrimary, modifier = Modifier.size(22.dp))
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(s.exploreSubtitle, style = MaterialTheme.typography.bodyMedium.copy(color = p.textSecondary))
                }
            }

            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.TrendingUp, contentDescription = null, tint = p.accentPrimary, modifier = Modifier.size(20.dp))
                        Text(s.trendingNow, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = p.textPrimary))
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(uiState.songs.take(5), key = { "trend_${it.id}" }) { song ->
                            TrendingCard(song = song, onClick = { onSongClick(song) })
                        }
                    }
                }
            }

            item {
                Text(s.browseMoods, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = p.textPrimary))
            }

            items(moodRows) { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { mood ->
                        MoodBentoCard(mood = mood, onClick = { onMoodClick(mood.category) }, modifier = Modifier.weight(1f))
                    }
                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }

            item {
                Text(s.topCharts, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = p.textPrimary))
            }

            itemsIndexed(uiState.songs.take(4), key = { _, it -> "chart_${it.id}" }) { idx, song ->
                TrackRowCard(
                    song = song,
                    isCurrentSong = uiState.currentSong.id == song.id,
                    isPlaying = uiState.isPlaying,
                    onClick = { onSongClick(song) },
                    onPlayClick = { onSongPlayClick(song) },
                    trailingBadge = "#${idx + 1}",
                )
            }
        }
    }
}

@Composable
private fun TrendingCard(song: Song, onClick: () -> Unit) {
    val p = AeroTheme.palette
    GlassCard(
        shape = RoundedCornerShape(24.dp),
        borderColor = p.glassBorderGlow,
        onClick = onClick,
        modifier = Modifier.width(164.dp).height(206.dp).testTag("trending_card_${song.id}"),
    ) {
        ArtworkImage(artwork = song.artwork, contentDescription = song.title, modifier = Modifier.fillMaxSize())
        Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(CardTransparent, CardDarkOverlay.copy(alpha = 0.8f)))))
        Box(modifier = Modifier.fillMaxSize().padding(12.dp)) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(p.accentPrimary, p.accentSecondary)))
                    .border(1.dp, OnImageWhite.copy(alpha = 0.65f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = stringResource(R.string.cd_play), tint = OnAccentWhite, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.align(Alignment.BottomStart)) {
                Text(song.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = OnImageWhite), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(song.artist, style = MaterialTheme.typography.bodySmall.copy(color = OnImageSecondary), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun MoodBentoCard(mood: ExploreMoodCard, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val p = AeroTheme.palette
    val s = AeroStrings.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val gradColors = if (isRtl) {
        listOf(Color(0x40141029), p.accentPrimary.copy(alpha = 0.72f))
    } else {
        listOf(p.accentPrimary.copy(alpha = 0.72f), Color(0x40141029))
    }

    GlassCard(
        shape = RoundedCornerShape(22.dp),
        borderColor = p.glassBorderGlow,
        onClick = onClick,
        modifier = modifier.height(104.dp).testTag("explore_mood_${mood.id}"),
    ) {
        ArtworkImage(artwork = mood.artwork, contentDescription = s.categoryLabel(mood.category), modifier = Modifier.fillMaxSize())
        Box(modifier = Modifier.fillMaxSize().background(Brush.horizontalGradient(gradColors)))
        Column(modifier = Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.Bottom) {
            Text(s.categoryLabel(mood.category), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 15.sp, color = OnImageWhite), maxLines = 1)
            Text(mood.title, style = MaterialTheme.typography.labelSmall.copy(color = OnImageSecondary), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
