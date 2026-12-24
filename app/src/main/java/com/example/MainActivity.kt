package com.example

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.BottomTab
import com.example.data.LibraryFilter
import com.example.ui.components.FrostedBottomNavBar
import com.example.ui.components.FrostedSideDrawerOverlay
import com.example.ui.components.GlassCard
import com.example.ui.components.IridescentBackground
import com.example.ui.components.MiniPlayerBar
import com.example.ui.screens.AddToPlaylistBottomSheet
import com.example.ui.screens.CreatePlaylistDialog
import com.example.ui.screens.EqualizerBottomSheet
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.NotificationsBottomSheet
import com.example.ui.screens.NowPlayingScreen
import com.example.ui.screens.PlaylistDetailBottomSheet
import com.example.ui.screens.PremiumScreen
import com.example.ui.screens.ProfileMenuBottomSheet
import com.example.ui.screens.QueueLyricsBottomSheet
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
    val view = LocalView.current
    val isDark = uiState.themeMode == AppThemeMode.DARK

    // Keep system status/navigation bar icon colors synced with Light/Dark mode
    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = !isDark
        controller.isAppearanceLightNavigationBars = !isDark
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
        val progressFraction = if (uiState.currentSong.durationSeconds > 0) {
            uiState.positionSeconds.toFloat() / uiState.currentSong.durationSeconds.toFloat()
        } else {
            0f
        }
        val listBottomPadding = PaddingValues(bottom = 176.dp)

        IridescentBackground(modifier = Modifier.fillMaxSize()) {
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
                        onSearchChange = viewModel::updateHomeSearch,
                        onFilterClick = viewModel::openEqualizer,
                        onHeroPlayClick = { pick ->
                            viewModel.playPlaylistById(pick.targetPlaylistId, openPlayer = true)
                        },
                        onCategoryClick = viewModel::toggleCategory,
                        onSeeAllCategoriesClick = { viewModel.selectTab(BottomTab.EXPLORE) },
                        onSeeAllRecentClick = {
                            viewModel.selectTab(BottomTab.LIBRARY)
                            viewModel.selectLibraryFilter(LibraryFilter.SONGS)
                        },
                        onTrackClick = { song ->
                            viewModel.playSong(song, contextLabel = "${s.nowPlaying} · ${song.category.label}", openPlayer = true)
                        },
                        onTrackPlayClick = { song ->
                            viewModel.playSong(song, contextLabel = "${s.nowPlaying} · ${song.category.label}", openPlayer = false)
                        },
                    )

                    BottomTab.EXPLORE -> ExploreScreen(
                        uiState = uiState,
                        bottomPadding = listBottomPadding,
                        onMoodClick = { category ->
                            viewModel.toggleCategory(category)
                            viewModel.selectTab(BottomTab.HOME)
                        },
                        onSongClick = { song ->
                            viewModel.playSong(song, contextLabel = "${s.explorePrefix} · ${song.category.label}", openPlayer = true)
                        },
                        onSongPlayClick = { song ->
                            viewModel.playSong(song, contextLabel = "${s.explorePrefix} · ${song.category.label}", openPlayer = false)
                        },
                    )

                    BottomTab.LIBRARY -> LibraryScreen(
                        uiState = uiState,
                        bottomPadding = listBottomPadding,
                        onSearchToggle = viewModel::toggleLibrarySearch,
                        onSearchChange = viewModel::updateLibrarySearch,
                        onCreatePlaylistClick = viewModel::openCreatePlaylistDialog,
                        onSelectFilter = viewModel::selectLibraryFilter,
                        onPlaylistClick = viewModel::openPlaylistDetail,
                        onPlaylistPlayClick = { pl -> viewModel.playPlaylist(pl, openPlayer = true) },
                        onDeletePlaylist = { pl -> viewModel.deletePlaylist(pl.id) },
                        onAddCurrentSongToPlaylist = { pl -> viewModel.addCurrentSongToPlaylist(pl.id) },
                        onTrackClick = { song ->
                            viewModel.playSong(song, contextLabel = "${s.libraryPrefix} · ${s.tabSongs}", openPlayer = true)
                        },
                        onTrackPlayClick = { song ->
                            viewModel.playSong(song, contextLabel = "${s.libraryPrefix} · ${s.tabSongs}", openPlayer = false)
                        },
                        onAlbumClick = { album ->
                            val song = uiState.songs.find { it.id == album.primarySongId } ?: uiState.songs.first()
                            viewModel.playSong(song, contextLabel = "${s.albumPrefix} · ${album.title}", openPlayer = true)
                        },
                        onArtistClick = { artist ->
                            val song = uiState.songs.find { it.id == artist.primarySongId } ?: uiState.songs.first()
                            viewModel.playSong(song, contextLabel = "${s.artistPrefix} · ${artist.name}", openPlayer = true)
                        },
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
                    MiniPlayerBar(
                        song = uiState.currentSong,
                        isPlaying = uiState.isPlaying,
                        isFavorite = uiState.favoriteSongIds.contains(uiState.currentSong.id),
                        progressFraction = progressFraction,
                        onOpenNowPlaying = viewModel::openNowPlaying,
                        onTogglePlay = viewModel::togglePlayPause,
                        onToggleFavorite = { viewModel.toggleFavorite(uiState.currentSong.id) },
                    )
                    FrostedBottomNavBar(
                        activeTab = uiState.activeTab,
                        onSelectTab = viewModel::selectTab,
                    )
                }
            }

            // Full-Screen Slide-Up Now Playing Overlay
            AnimatedVisibility(
                visible = uiState.isNowPlayingOpen,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                modifier = Modifier.fillMaxSize(),
            ) {
                NowPlayingScreen(
                    uiState = uiState,
                    onCollapse = viewModel::closeNowPlaying,
                    onTogglePlayPause = viewModel::togglePlayPause,
                    onSeekTo = viewModel::seekTo,
                    onPrevious = viewModel::skipPrevious,
                    onNext = viewModel::skipNext,
                    onToggleShuffle = viewModel::toggleShuffle,
                    onCycleRepeat = viewModel::cycleRepeatMode,
                    onToggleFavorite = { viewModel.toggleFavorite(uiState.currentSong.id) },
                    onOpenQueueLyrics = viewModel::openQueueLyrics,
                    onOpenEqualizer = viewModel::openEqualizer,
                    onOpenAddToPlaylist = viewModel::openAddToPlaylist,
                )
            }

            // Frosted Slide-Over Side Navigation Drawer (Appearance + Language + Themes)
            FrostedSideDrawerOverlay(
                isOpen = uiState.isSideDrawerOpen,
                activeTab = uiState.activeTab,
                themeMode = uiState.themeMode,
                accentTheme = uiState.accentTheme,
                language = uiState.appLanguage,
                isPremiumActive = uiState.activePlanId != null,
                onDismiss = viewModel::closeSideDrawer,
                onSelectMode = viewModel::setThemeMode,
                onSelectLanguage = viewModel::setLanguage,
                onSelectTheme = viewModel::setAccentTheme,
                onNavigateTab = viewModel::selectTab,
                onOpenEqualizer = viewModel::openEqualizer,
                onOpenSettings = viewModel::openProfileMenu,
            )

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
                onToggleSynthAudio = viewModel::toggleSynthAudio,
            )
        }

        if (uiState.showQueueLyricsSheet) {
            QueueLyricsBottomSheet(
                uiState = uiState,
                onDismiss = viewModel::closeQueueLyrics,
                onSelectSong = { song ->
                    viewModel.playSong(song, contextLabel = "Up Next Queue", openPlayer = true)
                    viewModel.closeQueueLyrics()
                },
            )
        }

        if (uiState.showAddToPlaylistSheet) {
            AddToPlaylistBottomSheet(
                uiState = uiState,
                onDismiss = viewModel::closeAddToPlaylist,
                onAddToPlaylist = viewModel::addCurrentSongToPlaylist,
                onCreateNew = viewModel::openCreatePlaylistDialog,
            )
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
                    viewModel.playSong(song, contextLabel = "Playlist · ${pl.title}", openPlayer = true)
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
                onToggleSynth = viewModel::toggleSynthAudio,
            )
        }
    }
}
