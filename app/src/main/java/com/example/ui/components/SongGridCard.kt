package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Song
import com.example.ui.theme.AeroTheme
import com.example.ui.theme.OnAccentWhite

@Composable
fun SongGridCard(
    song: Song,
    isCurrentSong: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onPlayClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = AeroTheme.palette
    GlassCard(
        shape = RoundedCornerShape(20.dp),
        fillAlphaTop = if (isCurrentSong) p.glassFillSelectedTop else p.glassFillTop,
        fillAlphaBottom = if (isCurrentSong) p.glassFillSelectedBottom else p.glassFillBottom,
        borderColor = if (isCurrentSong) p.glassBorderGlow else p.glassBorder,
        onClick = onClick,
        modifier = modifier.testTag("track_grid_${song.id}"),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SongArtworkImage(
                song = song,
                contentDescription = song.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, p.glassBorder, RoundedCornerShape(14.dp)),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = p.textPrimary,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = song.artist,
                        style = MaterialTheme.typography.bodySmall.copy(color = p.textSecondary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(
                    onClick = onPlayClick,
                    modifier = Modifier.size(36.dp).testTag("track_grid_play_${song.id}"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(p.accentPrimary, p.accentSecondary))),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isCurrentSong && isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = stringResource(
                                if (isCurrentSong && isPlaying) R.string.cd_pause else R.string.cd_play,
                            ),
                            tint = OnAccentWhite,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
            }
        }
    }
}
