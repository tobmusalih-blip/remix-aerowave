package com.example

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.AlarmClock
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.BottomTab
import com.example.data.SongDisplayMode
import com.example.ui.components.FrostedBottomNavBar
import com.example.ui.components.GlassCard
import com.example.ui.components.IridescentBackground
import com.example.ui.components.MiniPlayerBar
import com.example.ui.components.MuvySideNavigationDrawer
import com.example.ui.screens.AddToPlaylistBottomSheet
import com.example.ui.screens.CreatePlaylistDialog
import com.example.ui.screens.EqualizerBottomSheet
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.NotificationsBottomSheet
import com.example.ui.screens.NowPlayingScreen
import com.example.ui.screens.MuvySplashScreen
import com.example.ui.screens.PlaylistDetailBottomSheet
import com.example.ui.screens.PremiumScreen
import com.example.ui.screens.ProfileMenuBottomSheet
import com.example.ui.screens.QueueLyricsBottomSheet
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.AeroTheme
import com.example.ui.theme.AeroWaveTheme
import com.example.ui.theme.AppThemeMode
import com.example.viewmodel.MusicViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AeroWaveApp()
        }
    }
}

@Composable
fun AeroWaveApp(
    viewModel: MusicViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val view = LocalView.current
    var showSplash by remember { mutableStateOf(true) }
    val isDark = uiState.themeMode == AppThemeMode.DARK
    val audioPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }
    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = viewModel::onAudioPermissionResult,
    )
    val appSettingsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
        onResult = {
            val granted = ContextCompat.checkSelfPermission(context, audioPermission) == PackageManager.PERMISSION_GRANTED
            viewModel.onAudioPermissionResult(granted)
        },
    )
    val requestAudioPermission = { audioPermissionLauncher.launch(audioPermission) }
    val openAppSettings = {
        appSettingsLauncher.launch(
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", context.packageName, null),
            ),
        )
    }

    LaunchedEffect(audioPermission, showSplash) {
        if (showSplash) return@LaunchedEffect
        val granted = ContextCompat.checkSelfPermission(context, audioPermission) == PackageManager.PERMISSION_GRANTED
        viewModel.onAudioPermissionResult(granted)
        if (!granted) requestAudioPermission()
    }

    LaunchedEffect(Unit) {
        delay(480L)
        showSplash = false
    }

    // Keep system status/navigation bar icon colors synced with Light/Dark mode
    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = !isDark && !showSplash
        controller.isAppearanceLightNavigationBars = !isDark && !showSplash
    }

    LaunchedEffect(uiState.feedbackMessage) {
        if (uiState.feedbackMessage != null) {
            delay(2100L)
            viewModel.clearFeedback()
        }
    }

    AeroWaveTheme(
        themeMode = uiState.themeMode,
        accentTheme = uiState.accentTheme,
        language = uiState.appLanguage,
    ) {
        val p = AeroTheme.palette
        val s = com.example.ui.i18n.AeroStrings.current
        val listBottomPadding = PaddingValues(bottom = 176.dp)

        fun launchExternalActivity(intent: Intent): Boolean {
            return try {
                context.startActivity(intent)
                true
            } catch (exception: ActivityNotFoundException) {
                false
            } catch (exception: SecurityException) {
                false
            }
        }

        fun openStoreListing() {
            val packageId = context.packageName
            val marketIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("market://details?id=$packageId"),
            )
            val webIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://play.google.com/store/apps/details?id=$packageId"),
            )
            if (!launchExternalActivity(marketIntent) && !launchExternalActivity(webIntent)) {
                viewModel.showFeedbackMessage(s.drawerActionUnavailable)
            }
        }

        fun safelyRunDrawerAction(fallbackMessage: String, action: () -> Unit) {
            try {
                action()
            } catch (exception: ActivityNotFoundException) {
                viewModel.showFeedbackMessage(fallbackMessage)
            } catch (exception: SecurityException) {
                viewModel.showFeedbackMessage(fallbackMessage)
            }
        }

        IridescentBackground(modifier = Modifier.fillMaxSize()) {
            if (uiState.isSettingsScreenOpen) {
                SettingsScreen(
                    accentTheme = uiState.accentTheme,
                    language = uiState.appLanguage,
                    songDisplayMode = uiState.songDisplayMode,
                    onBack = viewModel::closeSettings,
                    onSelectLanguage = viewModel::setLanguage,
                    onSelectTheme = viewModel::setAccentTheme,
                    onSelectSongDisplayMode = viewModel::setSongDisplayMode,
                )
            } else {
            AnimatedContent(
                targetState = uiState.activeTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "main_tab_transition",
            ) { tab ->
                when (tab) {
                    BottomTab.HOME -> HomeScreen(
                        uiState = uiState,
                        bottomPadding = listBottomPadding,
                        onMenuClick = viewModel::openSideDrawer,
                        onNotificationsClick = viewModel::openNotifications,
                        onAvatarClick = viewModel::openProfileMenu,
                        onFilterClick = viewModel::openEqualizer,
                        onBrowseDeviceAudio = { viewModel.selectTab(BottomTab.EXPLORE) },
                        onRequestAudioPermission = requestAudioPermission,
                        onOpenAppSettings = openAppSettings,
                        onRetryAudioScan = viewModel::loadDeviceSongs,
                        onTrackClick = { song ->
                            viewModel.playSong(
                                song = song,
                                contextLabel = s.libraryPrefix,
                                openPlayer = true,
                                queue = uiState.songs,
                            )
                        },
                        onTrackPlayClick = { song ->
                            viewModel.playSong(
                                song = song,
                                contextLabel = s.libraryPrefix,
                                queue = uiState.songs,
                            )
                        },
                        onPreviousClick = viewModel::skipPrevious,
                        onNextClick = viewModel::skipNext,
                        onFavoriteClick = { song -> viewModel.toggleFavorite(song.id) },
                        onScopedTrackClick = { song, queue, contextLabel, openPlayer ->
                            viewModel.playSong(
                                song = song,
                                contextLabel = contextLabel,
                                openPlayer = openPlayer,
                                queue = queue,
                            )
                        },
                    )

                    BottomTab.EXPLORE -> ExploreScreen(
                        uiState = uiState,
                        bottomPadding = listBottomPadding,
                        onSongClick = { song ->
                            viewModel.playSong(song, contextLabel = s.explorePrefix, openPlayer = true)
                        },
                        onSongPlayClick = { song ->
                            viewModel.playSong(song, contextLabel = s.explorePrefix, openPlayer = false)
                        },
                        onRequestAudioPermission = requestAudioPermission,
                        onOpenAppSettings = openAppSettings,
                        onRetryAudioScan = viewModel::loadDeviceSongs,
                    )

                    BottomTab.LIBRARY -> LibraryScreen(
                        uiState = uiState,
                        bottomPadding = listBottomPadding,
                        onSearchToggle = viewModel::toggleLibrarySearch,
                        onSearchChange = viewModel::updateLibrarySearch,
                        onCreatePlaylistClick = viewModel::openCreatePlaylistDialog,
                        onPlaylistClick = viewModel::openPlaylistDetail,
                        onPlaylistPlayClick = { pl -> viewModel.playPlaylist(pl, openPlayer = true) },
                        onDeletePlaylist = { pl -> viewModel.deletePlaylist(pl.id) },
                        onAddCurrentSongToPlaylist = { pl -> viewModel.addCurrentSongToPlaylist(pl.id) },
                    )

                    BottomTab.PREMIUM -> PremiumScreen(
                        uiState = uiState,
                        bottomPadding = listBottomPadding,
                        onToggleBilling = viewModel::toggleBillingCycle,
                        onSelectPlan = viewModel::selectPlan,
                        onActivatePlan = viewModel::activateSelectedPlan,
                    )
                }
            }

            // Docked Mini-Player + Floating Frosted Bottom Navigation Bar
            AnimatedVisibility(
                visible = !uiState.isNowPlayingOpen,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    uiState.currentSong?.let { song ->
                        val progressFraction = if (song.durationSeconds > 0) {
                            uiState.positionSeconds.toFloat() / song.durationSeconds.toFloat()
                        } else {
                            0f
                        }
                        MiniPlayerBar(
                            song = song,
                            isPlaying = uiState.isPlaying,
                            isFavorite = uiState.favoriteSongIds.contains(song.id),
                            progressFraction = progressFraction,
                            onOpenNowPlaying = viewModel::openNowPlaying,
                            onTogglePlay = viewModel::togglePlayPause,
                            onToggleFavorite = { viewModel.toggleFavorite(song.id) },
                        )
                    }
                    FrostedBottomNavBar(
                        activeTab = uiState.activeTab,
                        onSelectTab = viewModel::selectTab,
                    )
                }
            }

            // Full-Screen Slide-Up Now Playing Overlay
            val currentSong = uiState.currentSong
            AnimatedVisibility(
                visible = uiState.isNowPlayingOpen && currentSong != null,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                modifier = Modifier.fillMaxSize(),
            ) {
                if (currentSong != null) {
                    NowPlayingScreen(
                        uiState = uiState,
                        song = currentSong,
                        onCollapse = viewModel::closeNowPlaying,
                        onTogglePlayPause = viewModel::togglePlayPause,
                        onSeekTo = viewModel::seekTo,
                        onPrevious = viewModel::skipPrevious,
                        onNext = viewModel::skipNext,
                        onToggleShuffle = viewModel::toggleShuffle,
                        onCycleRepeat = viewModel::cycleRepeatMode,
                        onToggleFavorite = { viewModel.toggleFavorite(currentSong.id) },
                        onOpenQueueLyrics = viewModel::openQueueLyrics,
                        onOpenEqualizer = viewModel::openEqualizer,
                        onOpenAddToPlaylist = viewModel::openAddToPlaylist,
                    )
                }
            }

            // Frosted Slide-Over Side Navigation Drawer (Appearance + Language + Themes)
            MuvySideNavigationDrawer(
                isOpen = uiState.isSideDrawerOpen,
                activeTab = uiState.activeTab,
                onDismiss = viewModel::closeSideDrawer,
                onNavigateHome = {
                    safelyRunDrawerAction(s.drawerActionUnavailable) {
                        viewModel.selectTab(BottomTab.HOME)
                    }
                },
                onOpenSettings = {
                    safelyRunDrawerAction(s.drawerActionUnavailable, viewModel::openSettings)
                },
                onOpenTimer = {
                    safelyRunDrawerAction(s.drawerTimerUnavailable) {
                        val intent = Intent(AlarmClock.ACTION_SET_TIMER)
                            .putExtra(AlarmClock.EXTRA_LENGTH, 5 * 60)
                            .putExtra(AlarmClock.EXTRA_SKIP_UI, false)
                        if (!launchExternalActivity(intent)) {
                            viewModel.showFeedbackMessage(s.drawerTimerUnavailable)
                        }
                    }
                },
                onOpenQueue = {
                    safelyRunDrawerAction(s.drawerQueueUnavailable) {
                        if (uiState.currentSong == null) {
                            viewModel.showFeedbackMessage(s.drawerQueueUnavailable)
                        } else {
                            viewModel.openQueueLyrics()
                        }
                    }
                },
                onSupportDeveloper = {
                    safelyRunDrawerAction(s.drawerActionUnavailable, ::openStoreListing)
                },
                onToggleLanguage = {
                    safelyRunDrawerAction(s.drawerActionUnavailable) {
                        val nextLanguage = if (uiState.appLanguage == com.example.ui.i18n.AppLanguage.AR) {
                            com.example.ui.i18n.AppLanguage.EN
                        } else {
                            com.example.ui.i18n.AppLanguage.AR
                        }
                        viewModel.setLanguage(nextLanguage)
                    }
                },
                onRateApp = {
                    safelyRunDrawerAction(s.drawerActionUnavailable, ::openStoreListing)
                },
                onPrivacyPolicy = {
                    safelyRunDrawerAction(s.drawerPrivacyUnavailable) {
                        viewModel.showFeedbackMessage(s.drawerPrivacyUnavailable)
                    }
                },
                onShareApp = {
                    safelyRunDrawerAction(s.drawerActionUnavailable) {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, s.drawerShareText)
                        }
                        if (!launchExternalActivity(Intent.createChooser(shareIntent, s.drawerShare))) {
                            viewModel.showFeedbackMessage(s.drawerActionUnavailable)
                        }
                    }
                },
                onContactUs = {
                    safelyRunDrawerAction(s.drawerContactUnavailable) {
                        viewModel.showFeedbackMessage(s.drawerContactUnavailable)
                    }
                },
            )
            }

            // Frosted Toast / Feedback Pill
            AnimatedVisibility(
                visible = uiState.feedbackMessage != null,
                enter = slideInVertically { -it } + fadeIn(),
                exit = slideOutVertically { -it } + fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 12.dp, start = 24.dp, end = 24.dp),
            ) {
                uiState.feedbackMessage?.let { msg ->
                    GlassCard(
                        shape = RoundedCornerShape(24.dp),
                        fillAlphaTop = p.sheetTop,
                        fillAlphaBottom = p.sheetBottom,
                        borderColor = p.glassBorderGlow,
                    ) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = p.textPrimary,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = showSplash,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.fillMaxSize().zIndex(1f),
            ) {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() },
                            onClick = {},
                        )
                        .testTag("muvy_splash_overlay"),
                ) {
                    MuvySplashScreen()
                }
            }
        }

        // Dialogs & Frosted Bottom Sheets
        if (uiState.showCreatePlaylistDialog) {
            CreatePlaylistDialog(
                onDismiss = viewModel::dismissCreatePlaylistDialog,
                onCreate = viewModel::createPlaylist,
            )
        }

        if (uiState.showEqualizerSheet) {
            EqualizerBottomSheet(
                uiState = uiState,
                onDismiss = viewModel::closeEqualizer,
                onSelectPreset = viewModel::selectEqPreset,
                onUpdateBand = viewModel::updateEqBand,
                onToggleBassBoost = viewModel::toggleBassBoost,
                onToggleAudioOutput = viewModel::toggleAudioOutput,
            )
        }

        uiState.currentSong?.let { currentSong ->
            if (uiState.showQueueLyricsSheet) {
                QueueLyricsBottomSheet(
                    uiState = uiState,
                    currentSong = currentSong,
                    onDismiss = viewModel::closeQueueLyrics,
                    onSelectSong = { song ->
                        viewModel.playQueueSong(song)
                        viewModel.closeQueueLyrics()
                    },
                )
            }

            if (uiState.showAddToPlaylistSheet) {
                AddToPlaylistBottomSheet(
                    uiState = uiState,
                    currentSong = currentSong,
                    onDismiss = viewModel::closeAddToPlaylist,
                    onAddToPlaylist = viewModel::addCurrentSongToPlaylist,
                    onCreateNew = viewModel::openCreatePlaylistDialog,
                )
            }
        }

        uiState.activePlaylistDetail?.let { pl ->
            PlaylistDetailBottomSheet(
                playlist = pl,
                uiState = uiState,
                onDismiss = viewModel::closePlaylistDetail,
                onPlayAll = {
                    viewModel.closePlaylistDetail()
                    viewModel.playPlaylist(pl, openPlayer = true)
                },
                onPlaySong = { song ->
                    viewModel.closePlaylistDetail()
                    viewModel.playSong(
                        song = song,
                        contextLabel = "${s.playlistPrefix} · ${pl.title}",
                        openPlayer = true,
                        contextPlaylistId = pl.id,
                        queue = pl.songIds.mapNotNull { id ->
                            uiState.songs.find { it.id == id }
                        },
                    )
                },
                onDelete = if (pl.isCustom) {
                    { viewModel.deletePlaylist(pl.id) }
                } else {
                    null
                },
            )
        }

        if (uiState.showNotificationsSheet) {
            NotificationsBottomSheet(
                uiState = uiState,
                onDismiss = viewModel::closeNotifications,
            )
        }

        if (uiState.showProfileMenuSheet) {
            ProfileMenuBottomSheet(
                uiState = uiState,
                onDismiss = viewModel::closeProfileMenu,
                onOpenEqualizer = viewModel::openEqualizer,
                onOpenPremium = { viewModel.selectTab(BottomTab.PREMIUM) },
                onToggleAudioOutput = viewModel::toggleAudioOutput,
            )
        }
    }
}
