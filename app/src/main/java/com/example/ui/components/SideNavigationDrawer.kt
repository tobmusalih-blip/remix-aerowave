package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BottomTab
import com.example.ui.i18n.AeroStrings
import com.example.ui.i18n.AppLanguage

private val DrawerSurface = Color(0xFF101114)
private val DrawerHeader = Color(0xFF050608)
private val DrawerText = Color(0xFFF7F8FC)
private val DrawerMuted = Color(0xFFA8ACB7)
private val DrawerAccent = Color(0xFF16D9F5)

@Composable
fun FrostedSideDrawerOverlay(
    isOpen: Boolean,
    activeTab: BottomTab,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onNavigateHome: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenTimer: () -> Unit,
    onOpenQueue: () -> Unit,
    onSupportDeveloper: () -> Unit,
    onToggleLanguage: () -> Unit,
    onRateApp: () -> Unit,
    onPrivacyPolicy: () -> Unit,
    onShareApp: () -> Unit,
    onContactUs: () -> Unit,
) {
    val s = AeroStrings.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    if (isOpen) {
        BackHandler(onBack = onDismiss)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = isOpen,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(160)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x99000000))
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() },
                        onClick = onDismiss,
                    )
                    .testTag("drawer_backdrop"),
            )
        }

        AnimatedVisibility(
            visible = isOpen,
            enter = slideInHorizontally(tween(220)) { width -> if (isRtl) width else -width },
            exit = slideOutHorizontally(tween(180)) { width -> if (isRtl) width else -width },
            modifier = Modifier.align(Alignment.CenterStart),
        ) {
            val drawerShape = RoundedCornerShape(
                topStart = if (isRtl) 22.dp else 0.dp,
                bottomStart = if (isRtl) 22.dp else 0.dp,
                topEnd = if (isRtl) 0.dp else 22.dp,
                bottomEnd = if (isRtl) 0.dp else 22.dp,
            )
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(min = 288.dp, max = 360.dp)
                    .fillMaxWidth(0.88f)
                    .shadow(24.dp, drawerShape)
                    .clip(drawerShape)
                    .background(DrawerSurface)
                    .border(1.dp, Color.White.copy(alpha = 0.08f), drawerShape)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .testTag("side_navigation_drawer"),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DrawerHeader)
                        .padding(top = 20.dp, bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Image(
                        painter = painterResource(R.drawable.muvy_splash_ghost),
                        contentDescription = "MUVY",
                        modifier = Modifier.size(136.dp),
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "MUVY",
                        color = DrawerText,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = s.drawerFree,
                        color = DrawerText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFFE93C66))
                            .padding(horizontal = 18.dp, vertical = 5.dp),
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    DrawerNavRow(
                        label = s.navHome,
                        icon = Icons.Outlined.Home,
                        selected = activeTab == BottomTab.HOME,
                        tag = "drawer_nav_home",
                        onClick = {
                            onDismiss()
                            onNavigateHome()
                        },
                    )
                    DrawerNavRow(
                        label = s.drawerTimer,
                        icon = Icons.Outlined.Timer,
                        tag = "drawer_nav_timer",
                        onClick = {
                            onDismiss()
                            onOpenTimer()
                        },
                    )
                    DrawerNavRow(
                        label = s.drawerQueue,
                        icon = Icons.Outlined.MusicNote,
                        tag = "drawer_nav_queue",
                        onClick = {
                            onDismiss()
                            onOpenQueue()
                        },
                    )
                }

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 24.dp),
                    color = Color.White.copy(alpha = 0.12f),
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    DrawerNavRow(
                        label = s.navSettings,
                        icon = Icons.Outlined.Settings,
                        tag = "drawer_nav_settings",
                        onClick = {
                            onDismiss()
                            onOpenSettings()
                        },
                    )
                    DrawerNavRow(
                        label = s.drawerDeveloperSupport,
                        icon = Icons.Outlined.ShoppingCart,
                        tag = "drawer_nav_support",
                        onClick = {
                            onDismiss()
                            onSupportDeveloper()
                        },
                    )
                    DrawerNavRow(
                        label = s.drawerChangeLanguage,
                        icon = Icons.Outlined.Language,
                        tag = "drawer_nav_language",
                        onClick = {
                            onDismiss()
                            onToggleLanguage()
                        },
                    )
                    DrawerNavRow(
                        label = s.drawerRate,
                        icon = Icons.Outlined.ThumbUp,
                        tag = "drawer_nav_rate",
                        onClick = {
                            onDismiss()
                            onRateApp()
                        },
                    )
                    DrawerNavRow(
                        label = s.drawerPrivacy,
                        icon = Icons.Outlined.Description,
                        tag = "drawer_nav_privacy",
                        onClick = {
                            onDismiss()
                            onPrivacyPolicy()
                        },
                    )
                    DrawerNavRow(
                        label = s.drawerShare,
                        icon = Icons.Outlined.Share,
                        tag = "drawer_nav_share",
                        onClick = {
                            onDismiss()
                            onShareApp()
                        },
                    )
                    DrawerNavRow(
                        label = s.drawerContact,
                        icon = Icons.Outlined.ChatBubbleOutline,
                        tag = "drawer_nav_contact",
                        onClick = {
                            onDismiss()
                            onContactUs()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun DrawerNavRow(
    label: String,
    icon: ImageVector,
    tag: String,
    onClick: () -> Unit,
    selected: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) Color.White.copy(alpha = 0.06f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) DrawerAccent else DrawerMuted,
            modifier = Modifier.size(22.dp),
        )
        Text(
            text = label,
            color = if (selected) DrawerAccent else DrawerText,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 15.sp,
            ),
        )
    }
}
