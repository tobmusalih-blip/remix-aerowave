package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BottomTab
import com.example.ui.i18n.AeroStrings
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.themeTitle
import com.example.ui.theme.AeroTheme
import com.example.ui.theme.AppAccentTheme
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.OnAccentWhite

@Composable
fun FrostedSideDrawerOverlay(
    isOpen: Boolean,
    activeTab: BottomTab,
    themeMode: AppThemeMode,
    accentTheme: AppAccentTheme,
    language: AppLanguage,
    isPremiumActive: Boolean,
    onDismiss: () -> Unit,
    onSelectMode: (AppThemeMode) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectTheme: (AppAccentTheme) -> Unit,
    onNavigateTab: (BottomTab) -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val p = AeroTheme.palette
    val s = AeroStrings.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    if (isOpen) {
        BackHandler(onBack = onDismiss)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = isOpen,
            enter = fadeIn(tween(220)),
            exit = fadeOut(tween(200)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(p.scrim)
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() },
                        onClick = onDismiss,
                    )
                    .testTag("drawer_backdrop"),
            )
        }

        // Slide from RIGHT in Arabic RTL, and from LEFT in English LTR
        AnimatedVisibility(
            visible = isOpen,
            enter = slideInHorizontally(tween(240)) { fullW -> if (isRtl) fullW else -fullW },
            exit = slideOutHorizontally(tween(200)) { fullW -> if (isRtl) fullW else -fullW },
            modifier = Modifier.align(Alignment.CenterStart),
        ) {
            val drawerShape = RoundedCornerShape(
                topStart = if (isRtl) 28.dp else 0.dp,
                bottomStart = if (isRtl) 28.dp else 0.dp,
                topEnd = if (isRtl) 0.dp else 28.dp,
                bottomEnd = if (isRtl) 0.dp else 28.dp,
            )
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(min = 288.dp, max = 324.dp)
                    .fillMaxWidth(0.84f)
                    .shadow(24.dp, drawerShape, spotColor = p.accentPrimary.copy(alpha = 0.28f))
                    .clip(drawerShape)
                    .background(Brush.verticalGradient(listOf(p.sheetTop, p.sheetBottom)))
                    .border(1.dp, p.glassBorder, drawerShape)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .testTag("side_navigation_drawer"),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                ) {
                    // Profile Header + Close Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        UserAvatarBadge(size = 48.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.greeting_user_name),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = p.textPrimary,
                                    ),
                                )
                                GoldCrownBadge(size = 18.dp)
                            }
                            Text(
                                text = if (isPremiumActive) s.memberLabel else s.listenerLabel,
                                style = MaterialTheme.typography.bodySmall.copy(color = p.textSecondary),
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("drawer_close_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.cd_close),
                                tint = p.iconPrimary,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // 1. Light / Dark Segmented Switch
                    Text(
                        text = s.appearanceTitle,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = p.textSecondary,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    GlassCard(
                        shape = RoundedCornerShape(24.dp),
                        fillAlphaTop = p.glassFillSubtle,
                        fillAlphaBottom = p.glassFillBottom,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            SegmentPillButton(
                                label = s.modeLight,
                                icon = Icons.Rounded.LightMode,
                                selected = themeMode == AppThemeMode.LIGHT,
                                onClick = { onSelectMode(AppThemeMode.LIGHT) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("mode_toggle_light"),
                            )
                            SegmentPillButton(
                                label = s.modeDark,
                                icon = Icons.Rounded.DarkMode,
                                selected = themeMode == AppThemeMode.DARK,
                                onClick = { onSelectMode(AppThemeMode.DARK) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("mode_toggle_dark"),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 2. Language Selector (English / العربية) with instant RTL/LTR switch
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = null,
                            tint = p.accentPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = s.languageTitle,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = p.textSecondary,
                                fontWeight = FontWeight.SemiBold,
                            ),
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    GlassCard(
                        shape = RoundedCornerShape(24.dp),
                        fillAlphaTop = p.glassFillSubtle,
                        fillAlphaBottom = p.glassFillBottom,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            AppLanguage.entries.forEach { langOption ->
                                SegmentPillButton(
                                    label = langOption.nativeLabel,
                                    icon = null,
                                    selected = language == langOption,
                                    onClick = { onSelectLanguage(langOption) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("lang_toggle_${langOption.code}"),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // 3. Themes Section (5 Selectable Swatches)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = p.accentPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = s.themesTitle,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = p.textSecondary,
                                fontWeight = FontWeight.SemiBold,
                            ),
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppAccentTheme.entries.forEach { themeOption ->
                            ThemeSwatchRow(
                                label = s.themeTitle(themeOption),
                                option = themeOption,
                                selected = accentTheme == themeOption,
                                onClick = { onSelectTheme(themeOption) },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = p.glassBorder.copy(alpha = 0.7f))
                    Spacer(modifier = Modifier.height(12.dp))

                    // 4. Navigation Links synced with bottom bar
                    Text(
                        text = s.navSectionTitle,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = p.textSecondary,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    BottomTab.entries.forEach { tab ->
                        val selected = activeTab == tab
                        val icon = when (tab) {
                            BottomTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
                            BottomTab.EXPLORE -> if (selected) Icons.Rounded.Explore else Icons.Outlined.Explore
                            BottomTab.LIBRARY -> if (selected) Icons.Rounded.LibraryMusic else Icons.Outlined.LibraryMusic
                            BottomTab.PREMIUM -> if (selected) Icons.Rounded.WorkspacePremium else Icons.Outlined.WorkspacePremium
                        }
                        val tabLabel = when (tab) {
                            BottomTab.HOME -> s.navHome
                            BottomTab.EXPLORE -> s.navExplore
                            BottomTab.LIBRARY -> s.navLibrary
                            BottomTab.PREMIUM -> s.navPremium
                        }
                        DrawerNavRow(
                            label = tabLabel,
                            icon = icon,
                            selected = selected,
                            onClick = {
                                onNavigateTab(tab)
                                onDismiss()
                            },
                            tag = "drawer_nav_${tab.name.lowercase()}",
                        )
                    }

                    DrawerNavRow(
                        label = s.navEqualizer,
                        icon = Icons.Rounded.Equalizer,
                        selected = false,
                        onClick = {
                            onDismiss()
                            onOpenEqualizer()
                        },
                        tag = "drawer_nav_equalizer",
                    )
                    DrawerNavRow(
                        label = s.navSettings,
                        icon = Icons.Rounded.Settings,
                        selected = false,
                        onClick = {
                            onDismiss()
                            onOpenSettings()
                        },
                        tag = "drawer_nav_settings",
                    )
                }
            }
        }
    }
}

@Composable
private fun SegmentPillButton(
    label: String,
    icon: ImageVector?,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = AeroTheme.palette
    val bg by animateColorAsState(
        targetValue = if (selected) p.accentPrimary else Color.Transparent,
        animationSpec = tween(220),
        label = "seg_bg",
    )
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(44.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (selected) OnAccentWhite else p.iconMuted,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    color = if (selected) OnAccentWhite else p.textSecondary,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 13.sp,
                ),
            )
        }
    }
}

@Composable
private fun ThemeSwatchRow(
    label: String,
    option: AppAccentTheme,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val p = AeroTheme.palette
    val borderColor by animateColorAsState(
        targetValue = if (selected) option.primary else p.glassBorder,
        animationSpec = tween(220),
        label = "swatch_border",
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) option.primary.copy(alpha = if (p.isDark) 0.22f else 0.14f) else p.glassFillSubtle,
        animationSpec = tween(220),
        label = "swatch_bg",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(width = if (selected) 1.5.dp else 1.dp, color = borderColor, shape = RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("theme_swatch_${option.id}"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(width = 36.dp, height = 22.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(Brush.horizontalGradient(listOf(option.primary, option.secondary)))
                .border(1.dp, OnAccentWhite.copy(alpha = 0.5f), RoundedCornerShape(11.dp)),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = p.textPrimary,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            ),
            modifier = Modifier.weight(1f),
        )
        if (selected) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(option.primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Selected",
                    tint = OnAccentWhite,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

@Composable
private fun DrawerNavRow(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String,
) {
    val p = AeroTheme.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) p.accentPrimary.copy(alpha = if (p.isDark) 0.24f else 0.14f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) p.accentPrimary else p.iconMuted,
            modifier = Modifier.size(21.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge.copy(
                color = if (selected) p.accentPrimary else p.textPrimary,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 14.sp,
            ),
        )
    }
}
