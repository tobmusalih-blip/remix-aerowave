package com.example.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Song
import com.example.ui.components.DeviceAudioStatusCard
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassCircleIconButton
import com.example.ui.components.GoldCrownBadge
import com.example.ui.components.TrackRowCard
import com.example.ui.components.UserAvatarBadge
import com.example.ui.i18n.AeroStrings
import com.example.ui.theme.AeroTheme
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
) {
    val p = AeroTheme.palette
    val s = AeroStrings.current

    androidx.compose.foundation.lazy.LazyColumn(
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
            Text(
                text = s.lastPlayedTitle,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 19.sp, color = p.textPrimary),
            )
        }

        val lastPlayedSong = uiState.currentSong
        if (lastPlayedSong != null) {
            item {
                TrackRowCard(
                    song = lastPlayedSong,
                    isCurrentSong = true,
                    isPlaying = uiState.isPlaying,
                    onClick = { onTrackClick(lastPlayedSong) },
                    onPlayClick = { onTrackPlayClick(lastPlayedSong) },
                    trailingBadge = if (uiState.isPlaying) s.nowPlaying else null,
                )
            }
        } else if (uiState.songs.isEmpty()) {
            item {
                DeviceAudioStatusCard(
                    uiState = uiState,
                    onRequestPermission = onRequestAudioPermission,
                    onOpenSettings = onOpenAppSettings,
                    onRetry = onRetryAudioScan,
                )
            }
        } else {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = s.noLastPlayedTitle,
                            style = MaterialTheme.typography.titleSmall.copy(color = p.textPrimary),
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
        }
    }
}
