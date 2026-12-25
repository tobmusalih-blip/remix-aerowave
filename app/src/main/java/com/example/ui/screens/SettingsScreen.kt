package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.SongDisplayMode
import com.example.ui.i18n.AeroStrings
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.themeTitle
import com.example.ui.components.GlassCard
import com.example.ui.theme.AeroTheme
import com.example.ui.theme.AppAccentTheme

@Composable
fun SettingsScreen(
    accentTheme: AppAccentTheme,
    language: AppLanguage,
    songDisplayMode: SongDisplayMode,
    onBack: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectTheme: (AppAccentTheme) -> Unit,
    onSelectSongDisplayMode: (SongDisplayMode) -> Unit,
) {
    BackHandler(onBack = onBack)
    val p = AeroTheme.palette
    val s = AeroStrings.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("settings_screen"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 20.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("settings_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = s.settingsBack,
                    tint = p.iconPrimary,
                )
            }
            Text(
                text = s.settingsTitle,
                style = MaterialTheme.typography.headlineSmall.copy(
                    color = p.textPrimary,
                    fontWeight = FontWeight.Bold,
                ),
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 8.dp,
                bottom = 28.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                SettingsSectionTitle(s.languageTitle)
            }
            items(AppLanguage.entries) { option ->
                SettingsChoiceRow(
                    title = option.nativeLabel,
                    selected = language == option,
                    testTag = "settings_language_${option.code}",
                    onClick = { onSelectLanguage(option) },
                )
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                SettingsSectionTitle(s.themesTitle)
            }
            items(AppAccentTheme.entries) { option ->
                SettingsChoiceRow(
                    title = s.themeTitle(option),
                    selected = accentTheme == option,
                    accentColor = option.primary,
                    testTag = "settings_theme_${option.id}",
                    onClick = { onSelectTheme(option) },
                )
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                SettingsSectionTitle(s.settingsDisplayMode)
            }
            items(SongDisplayMode.entries) { option ->
                val title = when (option) {
                    SongDisplayMode.STANDARD -> s.settingsStandard
                    SongDisplayMode.COMPACT -> s.settingsCompact
                    SongDisplayMode.GRID -> s.settingsGrid
                }
                SettingsChoiceRow(
                    title = title,
                    selected = songDisplayMode == option,
                    testTag = "settings_display_${option.storageKey}",
                    onClick = { onSelectSongDisplayMode(option) },
                )
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                SettingsSectionTitle(s.settingsCredits)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(p.glassFillTop)
                        .border(1.dp, p.glassBorder, RoundedCornerShape(22.dp))
                        .padding(16.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = p.textPrimary,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                        Text(
                            text = "${s.settingsAppVersion}: ${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.bodySmall.copy(color = p.textSecondary),
                        )
                        Text(
                            text = s.settingsDeveloper,
                            style = MaterialTheme.typography.bodySmall.copy(color = p.textSecondary),
                        )
                        Text(
                            text = s.settingsRights,
                            style = MaterialTheme.typography.bodySmall.copy(color = p.textSecondary),
                        )
                        Text(
                            text = s.settingsLocalFilesNotice,
                            style = MaterialTheme.typography.bodySmall.copy(color = p.textSecondary),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionTitle(title: String) {
    val p = AeroTheme.palette
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall.copy(
            color = p.textSecondary,
            fontWeight = FontWeight.SemiBold,
        ),
        modifier = Modifier.padding(vertical = 4.dp),
    )
}

@Composable
private fun SettingsChoiceRow(
    title: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    accentColor: Color? = null,
) {
    val p = AeroTheme.palette
    GlassCard(
        shape = RoundedCornerShape(18.dp),
        fillAlphaTop = if (selected) p.glassFillSelectedTop else p.glassFillTop,
        fillAlphaBottom = if (selected) p.glassFillSelectedBottom else p.glassFillBottom,
        borderColor = if (selected) p.glassBorderGlow else p.glassBorder,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().testTag(testTag),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (accentColor != null) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(accentColor),
                )
                Spacer(modifier = Modifier.size(12.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = p.textPrimary,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                modifier = Modifier.weight(1f),
            )
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = p.accentPrimary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}
