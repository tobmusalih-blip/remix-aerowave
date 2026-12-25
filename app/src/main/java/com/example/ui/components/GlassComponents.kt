package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BottomTab
import com.example.data.Song
import com.example.ui.theme.AeroTheme
import com.example.ui.theme.HeartPink
import com.example.ui.theme.OnAccentWhite

/**
 * Full-bleed frosted gradient canvas dynamically adapting to Light/Dark mode
 * and the active accent theme with softly pulsing ambient orbs.
 */
@Composable
fun IridescentBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val p = AeroTheme.palette
    val cStart by animateColorAsState(p.canvasStart, tween(220), label = "canvas_start")
    val cMid by animateColorAsState(p.canvasMiddle, tween(220), label = "canvas_mid")
    val cEnd by animateColorAsState(p.canvasEnd, tween(220), label = "canvas_end")
    val orb1 by animateColorAsState(p.orbPrimary, tween(220), label = "orb1")
    val orb2 by animateColorAsState(p.orbSecondary, tween(220), label = "orb2")
    val orb3 by animateColorAsState(p.orbTertiary, tween(220), label = "orb3")

    val infiniteTransition = rememberInfiniteTransition(label = "ambient_orbs")
    val drift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "orb_drift",
    )

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(cStart, cMid, cEnd),
                    start = Offset(0f, 0f),
                    end = Offset(w, h),
                ),
            )
            // Theme-tinted ambient blurred orbs
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(orb1, Color.Transparent),
                    center = Offset(w * (0.15f + drift * 0.14f), h * (0.14f + drift * 0.06f)),
                    radius = w * 0.78f,
                ),
                center = Offset(w * (0.15f + drift * 0.14f), h * (0.14f + drift * 0.06f)),
                radius = w * 0.78f,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(orb2, Color.Transparent),
                    center = Offset(w * (0.88f - drift * 0.12f), h * (0.34f + drift * 0.08f)),
                    radius = w * 0.74f,
                ),
                center = Offset(w * (0.88f - drift * 0.12f), h * (0.34f + drift * 0.08f)),
                radius = w * 0.74f,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(orb3, Color.Transparent),
                    center = Offset(w * (0.32f + drift * 0.16f), h * (0.82f - drift * 0.07f)),
                    radius = w * 0.8f,
                ),
                center = Offset(w * (0.32f + drift * 0.16f), h * (0.82f - drift * 0.07f)),
                radius = w * 0.8f,
            )
        }
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    fillAlphaTop: Color? = null,
    fillAlphaBottom: Color? = null,
    borderColor: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val p = AeroTheme.palette
    val resolvedTop by animateColorAsState(fillAlphaTop ?: p.glassFillTop, tween(220), label = "glass_top")
    val resolvedBottom by animateColorAsState(fillAlphaBottom ?: p.glassFillBottom, tween(220), label = "glass_bot")
    val resolvedBorder by animateColorAsState(borderColor ?: p.glassBorder, tween(220), label = "glass_bdr")

    val baseMod = modifier
        .clip(shape)
        .background(brush = Brush.verticalGradient(colors = listOf(resolvedTop, resolvedBottom)))
        .border(width = 1.dp, color = resolvedBorder, shape = shape)
    val finalMod = if (onClick != null) baseMod.clickable(onClick = onClick) else baseMod
    Box(modifier = finalMod, content = content)
}

@Composable
fun GlassCircleIconButton(
    onClick: () -> Unit,
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
    visualSize: Dp = 42.dp,
    iconSize: Dp = 20.dp,
    tint: Color? = null,
    showBadgeDot: Boolean = false,
    fillColor: Color? = null,
) {
    val p = AeroTheme.palette
    val resolvedTint = tint ?: p.iconPrimary
    val resolvedFillBottom = fillColor ?: p.glassFillBottom
    val resolvedFillTop = if (fillColor == Color.Transparent) Color.Transparent else p.glassFillTop
    val resolvedBorder = if (fillColor == Color.Transparent) Color.Transparent else p.glassBorder

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(visualSize)
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(resolvedFillTop, resolvedFillBottom)))
                .border(1.dp, resolvedBorder, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = resolvedTint,
                modifier = Modifier.size(iconSize),
            )
        }
        if (showBadgeDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 8.dp, end = 8.dp)
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(HeartPink)
                    .border(1.5.dp, p.canvasStart, CircleShape),
            )
        }
    }
}

@Composable
fun EqualizerBarsIndicator(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    color: Color? = null,
) {
    val barColor = color ?: AeroTheme.palette.accentPrimary
    val transition = rememberInfiniteTransition(label = "eq_bars")
    val bar1 by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = if (isPlaying) 0.95f else 0.3f,
        animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
        label = "b1",
    )
    val bar2 by transition.animateFloat(
        initialValue = 0.8f,
        targetValue = if (isPlaying) 0.25f else 0.55f,
        animationSpec = infiniteRepeatable(tween(530), RepeatMode.Reverse),
        label = "b2",
    )
    val bar3 by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = if (isPlaying) 1.0f else 0.35f,
        animationSpec = infiniteRepeatable(tween(370), RepeatMode.Reverse),
        label = "b3",
    )

    Row(
        modifier = modifier.height(14.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        listOf(bar1, bar2, bar3).forEach { level ->
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height((14f * level).dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(barColor),
            )
        }
    }
}

@Composable
fun FrostedBottomNavBar(
    activeTab: BottomTab,
    onSelectTab: (BottomTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = AeroTheme.palette
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        GlassCard(
            shape = RoundedCornerShape(30.dp),
            fillAlphaTop = if (p.isDark) Color(0xCC161A2B) else Color(0xCCFFFFFF),
            fillAlphaBottom = if (p.isDark) Color(0xBF0F1220) else Color(0xB8F5F6FF),
            borderColor = p.glassBorder,
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = if (p.isDark) 18.dp else 14.dp,
                    shape = RoundedCornerShape(30.dp),
                    ambientColor = p.accentPrimary.copy(alpha = 0.22f),
                    spotColor = p.accentPrimary.copy(alpha = 0.26f),
                ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BottomTab.entries.forEach { tab ->
                    val isSelected = tab == activeTab
                    val bgColor by animateColorAsState(
                        targetValue = if (isSelected) p.activeNavBg else Color.Transparent,
                        animationSpec = tween(220),
                        label = "nav_bg",
                    )
                    val icon = when (tab) {
                        BottomTab.HOME -> if (isSelected) Icons.Rounded.Home else Icons.Outlined.Home
                        BottomTab.EXPLORE -> if (isSelected) Icons.Rounded.Explore else Icons.Outlined.Explore
                        BottomTab.LIBRARY -> if (isSelected) Icons.Rounded.LibraryMusic else Icons.Outlined.LibraryMusic
                        BottomTab.PREMIUM -> if (isSelected) Icons.Rounded.WorkspacePremium else Icons.Outlined.WorkspacePremium
                    }
                    val s = com.example.ui.i18n.AeroStrings.current
                    val label = when (tab) {
                        BottomTab.HOME -> s.navHome
                        BottomTab.EXPLORE -> s.navExplore
                        BottomTab.LIBRARY -> s.navLibrary
                        BottomTab.PREMIUM -> s.navPremium
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .height(54.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(bgColor)
                            .clickable { onSelectTab(tab) }
                            .testTag("nav_tab_${tab.name.lowercase()}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = if (isSelected) OnAccentWhite else p.iconMuted,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) OnAccentWhite else p.textSecondary,
                                    fontSize = 11.sp,
                                ),
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MiniPlayerBar(
    song: Song,
    isPlaying: Boolean,
    isFavorite: Boolean,
    progressFraction: Float,
    onOpenNowPlaying: () -> Unit,
    onTogglePlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = AeroTheme.palette
    GlassCard(
        shape = RoundedCornerShape(22.dp),
        fillAlphaTop = if (p.isDark) Color(0xD61B1F33) else Color(0xD6FFFFFF),
        fillAlphaBottom = if (p.isDark) Color(0xCC131626) else Color(0xC7F0F2FF),
        borderColor = p.glassBorderGlow,
        onClick = onOpenNowPlaying,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .shadow(12.dp, RoundedCornerShape(22.dp), spotColor = p.accentPrimary.copy(alpha = 0.25f))
            .testTag("mini_player_bar"),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 6.dp, top = 8.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SongArtworkImage(
                    song = song,
                    contentDescription = song.title,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, p.glassBorder, RoundedCornerShape(12.dp)),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = p.textPrimary,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isPlaying) {
                            EqualizerBarsIndicator(
                                isPlaying = true,
                                color = p.accentPrimary,
                                modifier = Modifier.padding(end = 6.dp),
                            )
                        }
                        Text(
                            text = song.artist,
                            style = MaterialTheme.typography.bodySmall.copy(color = p.textSecondary),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("mini_player_favorite"),
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = stringResource(R.string.cd_favorite),
                        tint = if (isFavorite) HeartPink else p.iconPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                }
                IconButton(
                    onClick = onTogglePlay,
                    modifier = Modifier.testTag("mini_player_play_pause"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(p.accentPrimary, p.accentSecondary))),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = stringResource(if (isPlaying) R.string.cd_pause else R.string.cd_play),
                            tint = OnAccentWhite,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .background(p.glassFillSubtle),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressFraction.coerceIn(0f, 1f))
                        .height(2.5.dp)
                        .background(Brush.horizontalGradient(listOf(p.accentPrimary, p.accentSecondary))),
                )
            }
        }
    }
}

@Composable
fun TrackRowCard(
    song: Song,
    isCurrentSong: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onPlayClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingBadge: String? = null,
    compact: Boolean = false,
) {
    val p = AeroTheme.palette
    GlassCard(
        shape = RoundedCornerShape(20.dp),
        fillAlphaTop = if (isCurrentSong) p.glassFillSelectedTop else p.glassFillTop,
        fillAlphaBottom = if (isCurrentSong) p.glassFillSelectedBottom else p.glassFillBottom,
        borderColor = if (isCurrentSong) p.glassBorderGlow else p.glassBorder,
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("track_row_${song.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = if (compact) 8.dp else 10.dp,
                    end = 8.dp,
                    top = if (compact) 6.dp else 9.dp,
                    bottom = if (compact) 6.dp else 9.dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SongArtworkImage(
                song = song,
                contentDescription = song.title,
                modifier = Modifier
                    .size(if (compact) 40.dp else 50.dp)
                    .clip(RoundedCornerShape(if (compact) 11.dp else 13.dp))
                    .border(
                        1.dp,
                        p.glassBorder.copy(alpha = 0.65f),
                        RoundedCornerShape(if (compact) 11.dp else 13.dp),
                    ),
            )
            Spacer(modifier = Modifier.width(if (compact) 9.dp else 12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 14.sp else 15.sp,
                        color = p.textPrimary,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isCurrentSong && isPlaying) {
                        EqualizerBarsIndicator(
                            isPlaying = true,
                            color = p.accentPrimary,
                            modifier = Modifier.padding(end = 6.dp),
                        )
                    }
                    Text(
                        text = song.artist,
                        style = MaterialTheme.typography.bodySmall.copy(color = p.textSecondary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (trailingBadge != null) {
                Text(
                    text = trailingBadge,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = p.textMuted,
                        fontFeatureSettings = "tnum",
                    ),
                    modifier = Modifier.padding(end = 4.dp),
                )
            }
            IconButton(
                onClick = onPlayClick,
                modifier = Modifier.testTag("track_play_${song.id}"),
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            if (isCurrentSong && isPlaying) {
                                Brush.linearGradient(listOf(p.accentPrimary, p.accentSecondary))
                            } else {
                                Brush.linearGradient(listOf(p.accentPrimary.copy(alpha = 0.16f), p.accentSecondary.copy(alpha = 0.14f)))
                            },
                        )
                        .border(
                            1.dp,
                            if (isCurrentSong && isPlaying) Color.Transparent else p.glassBorder,
                            CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isCurrentSong && isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(if (isCurrentSong && isPlaying) R.string.cd_pause else R.string.cd_play),
                        tint = if (isCurrentSong && isPlaying) OnAccentWhite else p.accentPrimary,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }

        }
    }
}
