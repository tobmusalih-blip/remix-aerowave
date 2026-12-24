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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.viewmodel.formatTime

@Composable
fun HomeScreen(
    uiState: MusicUiState,
    bottomPadding: PaddingValues,
    onMenuClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onAvatarClick: () -> Unit,
    onSearchChange: (String) -> Unit,
    onFilterClick: () -> Unit,
    onSeeAllSongsClick: () -> Unit,
    onRequestAudioPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onRetryAudioScan: () -> Unit,
    onTrackClick: (Song) -> Unit,
    onTrackPlayClick: (Song) -> Unit,
) {
    val p = AeroTheme.palette
    val s = AeroStrings.current

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    GlassCard(
                        shape = RoundedCornerShape(26.dp),
                        modifier = Modifier.weight(1f).height(50.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = stringResource(R.string.cd_search),
                                tint = p.textSecondary,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                                if (uiState.homeSearchQuery.isEmpty()) {
                                    Text(
                                        text = s.searchPlaceholder,
                                        style = MaterialTheme.typography.bodyMedium.copy(color = p.textSecondary, fontSize = 14.sp),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                BasicTextField(
                                    value = uiState.homeSearchQuery,
                                    onValueChange = onSearchChange,
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        color = p.textPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                    ),
                                    cursorBrush = SolidColor(p.accentPrimary),
                                    modifier = Modifier.fillMaxWidth().testTag("home_search_input"),
                                )
                            }
                            if (uiState.homeSearchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchChange("") }, modifier = Modifier.testTag("home_search_clear")) {
                                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close), tint = p.iconPrimary, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    GlassCircleIconButton(
                        onClick = onFilterClick,
                        icon = Icons.Rounded.Tune,
                        contentDescription = stringResource(R.string.cd_filter),
                        tint = p.accentPrimary,
                        visualSize = 48.dp,
                        iconSize = 21.dp,
                        modifier = Modifier.testTag("home_equalizer_button"),
                    )
                }
            }

            item {
                SectionHeaderRow(
                    title = if (uiState.homeSearchQuery.isBlank()) s.onDeviceSongs else s.searchResults,
                    actionLabel = s.seeAll,
                    onActionClick = onSeeAllSongsClick,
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
            } else if (uiState.filteredHomeSongs.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(s.noMatchesTitle, style = MaterialTheme.typography.titleSmall.copy(color = p.textPrimary))
                            Text(s.noMatchesBody, style = MaterialTheme.typography.bodySmall.copy(color = p.textSecondary))
                        }
                    }
                }
            } else {
                items(
                    items = uiState.filteredHomeSongs.take(5),
                    key = { it.id },
                ) { song ->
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
    }
}

@Composable
fun SectionHeaderRow(
    title: String,
    actionLabel: String,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = AeroTheme.palette
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 19.sp, color = p.textPrimary),
        )
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onActionClick)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelMedium.copy(color = p.accentPrimary, fontWeight = FontWeight.SemiBold),
            )
        }
    }
}
