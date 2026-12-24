package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MusicRepository
import com.example.data.PremiumPlan
import com.example.ui.components.GlassCard
import com.example.ui.components.GoldCrownBadge
import com.example.ui.i18n.AeroStrings
import com.example.ui.i18n.planName
import com.example.ui.theme.AeroTheme
import com.example.ui.theme.GoldCrown
import com.example.ui.theme.OnAccentWhite
import com.example.ui.theme.SuccessMint
import com.example.viewmodel.MusicUiState

@Composable
fun PremiumScreen(
    uiState: MusicUiState,
    bottomPadding: PaddingValues,
    onToggleBilling: (Boolean) -> Unit,
    onSelectPlan: (String) -> Unit,
    onActivatePlan: () -> Unit,
) {
    val p = AeroTheme.palette
    val s = AeroStrings.current

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 600.dp).statusBarsPadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = bottomPadding.calculateBottomPadding()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                GlassCard(
                    shape = RoundedCornerShape(28.dp),
                    fillAlphaTop = p.glassFillSelectedTop,
                    fillAlphaBottom = p.glassFillTop,
                    borderColor = p.glassBorderGlow,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(p.accentPrimary, p.accentSecondary)))
                                .border(1.5.dp, OnAccentWhite.copy(alpha = 0.7f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            GoldCrownBadge(size = 34.dp)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(s.premiumTitle, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold, color = p.textPrimary))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(s.premiumSubtitle, style = MaterialTheme.typography.bodyMedium.copy(color = p.textSecondary))
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            PerkMiniPill(Icons.Rounded.GraphicEq, s.perkLossless)
                            PerkMiniPill(Icons.Rounded.CloudDone, s.perkOffline)
                            PerkMiniPill(Icons.Rounded.Equalizer, s.perkProEq)
                        }
                    }
                }
            }

            item {
                GlassCard(shape = RoundedCornerShape(26.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth().padding(5.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        BillingToggleChip(
                            label = s.billingMonthly,
                            selected = !uiState.isAnnualBilling,
                            onClick = { onToggleBilling(false) },
                            modifier = Modifier.weight(1f).testTag("billing_monthly"),
                        )
                        BillingToggleChip(
                            label = s.billingAnnual,
                            selected = uiState.isAnnualBilling,
                            onClick = { onToggleBilling(true) },
                            modifier = Modifier.weight(1f).testTag("billing_annual"),
                        )
                    }
                }
            }

            items(MusicRepository.premiumPlans, key = { it.id }) { plan ->
                PlanTierCard(
                    plan = plan,
                    annual = uiState.isAnnualBilling,
                    isSelected = uiState.selectedPlanId == plan.id,
                    isActive = uiState.activePlanId == plan.id,
                    onClick = { onSelectPlan(plan.id) },
                )
            }

            item {
                val isAlreadyActive = uiState.activePlanId == uiState.selectedPlanId
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .shadow(14.dp, RoundedCornerShape(28.dp), spotColor = p.accentPrimary)
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            if (isAlreadyActive) Brush.horizontalGradient(listOf(SuccessMint, p.accentPrimary))
                            else Brush.horizontalGradient(listOf(p.accentPrimary, p.accentSecondary)),
                        )
                        .clickable(onClick = onActivatePlan)
                        .testTag("premium_cta_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            imageVector = if (isAlreadyActive) Icons.Rounded.CheckCircle else Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = OnAccentWhite,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = if (isAlreadyActive) "${s.planName(uiState.selectedPlanId)} · ${s.planActiveSuffix}" else s.startTrialCta,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = OnAccentWhite),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PerkMiniPill(icon: ImageVector, label: String) {
    val p = AeroTheme.palette
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(p.glassFillTop)
            .border(1.dp, p.glassBorder, RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = p.accentPrimary, modifier = Modifier.size(15.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall.copy(color = p.textPrimary, fontWeight = FontWeight.SemiBold))
    }
}

@Composable
private fun BillingToggleChip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val p = AeroTheme.palette
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(
                if (selected) Brush.horizontalGradient(listOf(p.accentPrimary, p.accentSecondary))
                else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent)),
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) OnAccentWhite else p.textSecondary,
                fontSize = 13.sp,
                fontFeatureSettings = "tnum",
            ),
        )
    }
}

@Composable
private fun PlanTierCard(plan: PremiumPlan, annual: Boolean, isSelected: Boolean, isActive: Boolean, onClick: () -> Unit) {
    val p = AeroTheme.palette
    val s = AeroStrings.current
    val price = if (annual) plan.annualMonthlyPrice else plan.monthlyPrice
    GlassCard(
        shape = RoundedCornerShape(24.dp),
        fillAlphaTop = if (isSelected) p.glassFillSelectedTop else p.glassFillTop,
        fillAlphaBottom = if (isSelected) p.glassFillSelectedBottom else p.glassFillBottom,
        borderColor = if (isSelected) p.accentPrimary else p.glassBorder,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().testTag("premium_plan_${plan.id}"),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(s.planName(plan.id), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = p.textPrimary))
                    if (isActive) {
                        Box(
                            modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(SuccessMint.copy(alpha = 0.2f)).border(1.dp, SuccessMint, RoundedCornerShape(10.dp)).padding(horizontal = 8.dp, vertical = 2.dp),
                        ) {
                            Text(s.badgeActive, style = MaterialTheme.typography.labelSmall.copy(color = p.textPrimary, fontWeight = FontWeight.Bold))
                        }
                    } else if (plan.isPopular) {
                        Box(
                            modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(GoldCrown.copy(alpha = 0.26f)).border(1.dp, GoldCrown, RoundedCornerShape(10.dp)).padding(horizontal = 8.dp, vertical = 2.dp),
                        ) {
                            Text(s.badgePopular, style = MaterialTheme.typography.labelSmall.copy(color = p.textPrimary, fontWeight = FontWeight.Bold))
                        }
                    }
                }
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("$%.2f".format(price), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold, color = p.textPrimary, fontFeatureSettings = "tnum"))
                    Text(s.perMonth, style = MaterialTheme.typography.bodySmall.copy(color = p.textSecondary), modifier = Modifier.padding(bottom = 2.dp, start = 2.dp))
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(plan.tagline, style = MaterialTheme.typography.bodySmall.copy(color = p.textSecondary))
            Spacer(modifier = Modifier.height(12.dp))
            plan.features.forEach { feature ->
                Row(modifier = Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = if (isSelected) p.accentPrimary else p.textMuted, modifier = Modifier.size(16.dp))
                    Text(feature, style = MaterialTheme.typography.bodyMedium.copy(color = p.textPrimary, fontSize = 13.sp))
                }
            }
        }
    }
}
