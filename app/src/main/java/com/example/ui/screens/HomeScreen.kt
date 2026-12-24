package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Nightlife
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WbCloudy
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.HeroPick
import com.example.data.MusicCategory
import com.example.data.MusicRepository
import com.example.data.Song
import com.example.ui.components.ArtworkImage
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassCircleIconButton
import com.example.ui.components.GoldCrownBadge
import com.example.ui.components.TrackRowCard
import com.example.ui.components.UserAvatarBadge
import com.example.ui.i18n.AeroStrings
import com.example.ui.i18n.categoryLabel
import com.example.ui.i18n.heroEyebrow
import com.example.ui.i18n.heroSubtitle
import com.example.ui.i18n.heroTitle
import com.example.ui.theme.AeroTheme
import com.example.ui.theme.CardDarkOverlay
import com.example.ui.theme.CardTransparent
import com.example.ui.theme.OnAccentWhite
import com.example.ui.theme.OnImageSecondary
import com.example.ui.theme.OnImageWhite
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
    onHeroPlayClick: (HeroPick) -> Unit,
    onCategoryClick: (MusicCategory) -> Unit,
    onSeeAllCategoriesClick: () -> Unit,
    onSeeAllRecentClick: () -> Unit,
    onTrackClick: (Song) -> Unit,
    onTrackPlayClick: (Song) -> Unit,
) {
    val p = AeroTheme.palette
    val s = AeroStrings.current
    val heroPicks = MusicRepository.heroPicks
    val pagerState = rememberPagerState(pageCount = { heroPicks.size })

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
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
                            fillColor = Color.Transparent,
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
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxWidth().height(206.dp),
                    pageSpacing = 12.dp,
                ) { page ->
                    val pick = heroPicks[page]
                    HeroBannerCard(
                        pick = pick,
                        onPlayClick = { onHeroPlayClick(pick) },
                        currentIndex = page,
                        totalCount = heroPicks.size,
                    )
                }
            }

            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SectionHeaderRow(
                        title = s.categories,
                        actionLabel = if (uiState.selectedCategory != null) s.clearFilter else s.seeAll,
                        onActionClick = {
                            if (uiState.selectedCategory != null) onCategoryClick(uiState.selectedCategory)
                            else onSeeAllCategoriesClick()
                        },
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        MusicCategory.entries.forEach { category ->
                            CategoryOrbButton(
                                category = category,
                                label = s.categoryLabel(category),
                                isSelected = uiState.selectedCategory == category,
                                onClick = { onCategoryClick(category) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            item {
                SectionHeaderRow(
                    title = when {
                        uiState.homeSearchQuery.isNotBlank() -> s.searchResults
                        uiState.selectedCategory != null -> s.categoryLabel(uiState.selectedCategory)
                        else -> s.recentlyPlayed
                    },
                    actionLabel = s.seeAll,
                    onActionClick = onSeeAllRecentClick,
                )
            }

            val tracksToShow = if (uiState.homeSearchQuery.isBlank() && uiState.selectedCategory == null) {
                uiState.songs.take(5)
            } else {
                uiState.filteredHomeSongs
            }

            if (tracksToShow.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = p.textSecondary, modifier = Modifier.size(36.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(s.noMatchesTitle, style = MaterialTheme.typography.titleSmall.copy(color = p.textPrimary))
                            Text(s.noMatchesBody, style = MaterialTheme.typography.bodySmall.copy(color = p.textSecondary))
                        }
                    }
                }
            } else {
                items(tracksToShow, key = { it.id }) { song ->
                    TrackRowCard(
                        song = song,
                        isCurrentSong = uiState.currentSong.id == song.id,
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
private fun HeroBannerCard(
    pick: HeroPick,
    onPlayClick: () -> Unit,
    currentIndex: Int,
    totalCount: Int,
) {
    val p = AeroTheme.palette
    val s = AeroStrings.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    val scrimColors = if (isRtl) {
        listOf(CardTransparent, CardDarkOverlay.copy(alpha = 0.36f), CardDarkOverlay)
    } else {
        listOf(CardDarkOverlay, CardDarkOverlay.copy(alpha = 0.36f), CardTransparent)
    }

    GlassCard(
        shape = RoundedCornerShape(28.dp),
        borderColor = p.glassBorderGlow,
        onClick = onPlayClick,
        modifier = Modifier
            .fillMaxSize()
            .shadow(16.dp, RoundedCornerShape(28.dp), spotColor = p.accentPrimary.copy(alpha = 0.3f))
            .testTag("hero_banner_${pick.id}"),
    ) {
        ArtworkImage(artwork = pick.artwork, contentDescription = s.heroTitle(pick.id), modifier = Modifier.fillMaxSize())
        Box(modifier = Modifier.fillMaxSize().background(Brush.horizontalGradient(scrimColors)))
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = s.heroEyebrow(pick.id),
                    style = MaterialTheme.typography.labelMedium.copy(color = OnImageSecondary, fontWeight = FontWeight.Medium),
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = s.heroTitle(pick.id).replace(" ", "\n"),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 27.sp,
                        lineHeight = 32.sp,
                        color = OnImageWhite,
                    ),
                    maxLines = 2,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = s.heroSubtitle(pick.id),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = OnImageSecondary,
                        fontSize = 12.sp,
                        fontFeatureSettings = "tnum",
                    ),
                )
            }

            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(p.accentPrimary, p.accentSecondary)))
                        .border(1.2.dp, OnImageWhite.copy(alpha = 0.7f), CircleShape)
                        .clickable(onClick = onPlayClick)
                        .testTag("hero_play_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = stringResource(R.string.cd_play), tint = OnAccentWhite, modifier = Modifier.size(26.dp))
                }

                Row(
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(totalCount) { idx ->
                        val active = idx == currentIndex
                        Box(
                            modifier = Modifier
                                .height(5.dp)
                                .width(if (active) 18.dp else 5.dp)
                                .clip(CircleShape)
                                .background(if (active) OnImageWhite else OnImageWhite.copy(alpha = 0.45f)),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryOrbButton(
    category: MusicCategory,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = AeroTheme.palette
    val icon: ImageVector = when (category) {
        MusicCategory.POP -> Icons.Rounded.MusicNote
        MusicCategory.CHILL -> Icons.Rounded.WbCloudy
        MusicCategory.WORKOUT -> Icons.Rounded.FitnessCenter
        MusicCategory.PARTY -> Icons.Rounded.Nightlife
        MusicCategory.FOCUS -> Icons.Rounded.Headphones
    }
    val ringColor by animateColorAsState(if (isSelected) p.accentPrimary else p.glassBorder, tween(220), label = "cat_ring")

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag("category_${category.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(
                    if (isSelected) Brush.linearGradient(listOf(p.accentPrimary, p.accentSecondary))
                    else Brush.linearGradient(listOf(p.accentPrimary.copy(alpha = if (p.isDark) 0.24f else 0.14f), p.glassFillTop)),
                )
                .border(width = if (isSelected) 2.dp else 1.dp, color = ringColor, shape = CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = if (isSelected) OnAccentWhite else p.accentPrimary, modifier = Modifier.size(24.dp))
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) p.accentPrimary else p.textSecondary,
                fontSize = 12.sp,
            ),
            maxLines = 1,
        )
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
