package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SynthAudioEngine
import com.example.data.AppNotification
import com.example.data.ArtworkType
import com.example.data.BottomTab
import com.example.data.LibraryFilter
import com.example.data.MusicCategory
import com.example.data.MusicRepository
import com.example.data.Playlist
import com.example.data.RepeatMode
import com.example.data.Song
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.playlistTitle
import com.example.ui.i18n.stringsForLanguage
import com.example.ui.i18n.themeTitle
import com.example.ui.theme.AppAccentTheme
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class MusicUiState(
    val activeTab: BottomTab = BottomTab.HOME,
    val isNowPlayingOpen: Boolean = false,
    val homeSearchQuery: String = "",
    val selectedCategory: MusicCategory? = null,
    val librarySearchQuery: String = "",
    val isLibrarySearchExpanded: Boolean = false,
    val libraryFilter: LibraryFilter = LibraryFilter.PLAYLISTS,
    val songs: List<Song> = MusicRepository.songs,
    val playlists: List<Playlist> = MusicRepository.defaultPlaylists,
    val favoriteSongIds: Set<String> = setOf("blinding_lights", "dreamy_escape_track"),
    val currentSong: Song = MusicRepository.songs.first(),
    val currentContextLabel: String = "Playlist · Chill Vibes",
    val isPlaying: Boolean = false,
    val positionSeconds: Int = 92, // 1:32 matches design reference
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val eqGains: List<Float> = MusicRepository.eqPresets.first().gains,
    val selectedEqPreset: String = MusicRepository.eqPresets.first().name,
    val bassBoostEnabled: Boolean = true,
    val isSynthAudioEnabled: Boolean = true,
    val isAnnualBilling: Boolean = true,
    val selectedPlanId: String = "individual",
    val activePlanId: String? = null,
    val notifications: List<AppNotification> = MusicRepository.defaultNotifications,
    // Modals & sheets
    val showCreatePlaylistDialog: Boolean = false,
    val showEqualizerSheet: Boolean = false,
    val showQueueLyricsSheet: Boolean = false,
    val queueLyricsInitialTab: Int = 0,
    val showAddToPlaylistSheet: Boolean = false,
    val showNotificationsSheet: Boolean = false,
    val showProfileMenuSheet: Boolean = false,
    val isSideDrawerOpen: Boolean = false,
    val themeMode: AppThemeMode = AppThemeMode.LIGHT,
    val accentTheme: AppAccentTheme = AppAccentTheme.LAVENDER,
    val appLanguage: AppLanguage = AppLanguage.EN,
    val currentContextPlaylistId: String? = "chill_vibes",
    val activePlaylistDetail: Playlist? = null,
    val feedbackMessage: String? = null,
) {
    val unreadNotificationCount: Int
        get() = notifications.count { it.unread }

    val filteredHomeSongs: List<Song>
        get() = songs.filter { song ->
            val matchesCat = selectedCategory == null || song.category == selectedCategory
            val q = homeSearchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                song.title.contains(q, ignoreCase = true) ||
                song.artist.contains(q, ignoreCase = true) ||
                song.album.contains(q, ignoreCase = true)
            matchesCat && matchesQuery
        }

    val filteredLibraryPlaylists: List<Playlist>
        get() {
            val q = librarySearchQuery.trim()
            if (q.isEmpty()) return playlists
            return playlists.filter {
                it.title.contains(q, ignoreCase = true) ||
                    it.subtitle.contains(q, ignoreCase = true)
            }
        }

    val filteredLibrarySongs: List<Song>
        get() {
            val q = librarySearchQuery.trim()
            if (q.isEmpty()) return songs
            return songs.filter {
                it.title.contains(q, ignoreCase = true) ||
                    it.artist.contains(q, ignoreCase = true)
            }
        }

    fun displaySongCount(playlist: Playlist): Int {
        return if (playlist.id == "favorites") {
            val delta = favoriteSongIds.size - 2 // initial defaults have 2 favorited songs
            (playlist.baseSongCount + delta).coerceAtLeast(favoriteSongIds.size)
        } else if (playlist.isCustom) {
            playlist.songIds.size
        } else {
            val extra = (playlist.songIds.size - 4).coerceAtLeast(0)
            playlist.baseSongCount + extra
        }
    }
}

class MusicViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val synthEngine = SynthAudioEngine()
    private var tickerJob: Job? = null

    private val _uiState = MutableStateFlow(MusicUiState())
    val uiState: StateFlow<MusicUiState> = _uiState.asStateFlow()

    init {
        val loadedFavs = MusicRepository.loadFavoriteIds(appContext)
        val loadedCustom = MusicRepository.loadCustomPlaylists(appContext)
        val loadedPlan = MusicRepository.loadActivePlanId(appContext)
        val loadedModeKey = MusicRepository.loadThemeMode(appContext)
        val loadedThemeId = MusicRepository.loadAccentThemeId(appContext)
        val loadedLangCode = MusicRepository.loadLanguage(appContext)
        val mode = AppThemeMode.entries.find { it.storageKey == loadedModeKey } ?: AppThemeMode.LIGHT
        val accent = AppAccentTheme.entries.find { it.id == loadedThemeId } ?: AppAccentTheme.LAVENDER
        val lang = AppLanguage.entries.find { it.code == loadedLangCode } ?: AppLanguage.EN
        _uiState.update { state ->
            state.copy(
                favoriteSongIds = loadedFavs,
                playlists = loadedCustom + MusicRepository.defaultPlaylists,
                activePlanId = loadedPlan,
                themeMode = mode,
                accentTheme = accent,
                appLanguage = lang,
            )
        }
        syncSynthParams()
    }

    private val currentStrings: AppStrings
        get() = stringsForLanguage(_uiState.value.appLanguage)

    fun setLanguage(language: AppLanguage) {
        MusicRepository.saveLanguage(appContext, language.code)
        _uiState.update { state ->
            val s = stringsForLanguage(language)
            val updatedContext = state.currentContextPlaylistId?.let { plId ->
                state.playlists.find { it.id == plId }?.let { pl ->
                    "${s.playlistPrefix} · ${s.playlistTitle(pl)}"
                }
            } ?: state.currentContextLabel
            state.copy(
                appLanguage = language,
                currentContextLabel = updatedContext,
                feedbackMessage = if (language == AppLanguage.AR) "تم التبديل إلى العربية" else "Switched to English",
            )
        }
    }

    fun openSideDrawer() {
        _uiState.update { it.copy(isSideDrawerOpen = true) }
    }

    fun closeSideDrawer() {
        _uiState.update { it.copy(isSideDrawerOpen = false) }
    }

    fun setThemeMode(mode: AppThemeMode) {
        MusicRepository.saveThemeMode(appContext, mode.storageKey)
        _uiState.update { it.copy(themeMode = mode) }
    }

    fun setAccentTheme(accent: AppAccentTheme) {
        MusicRepository.saveAccentThemeId(appContext, accent.id)
        _uiState.update {
            it.copy(
                accentTheme = accent,
                feedbackMessage = "${currentStrings.themesTitle} · ${currentStrings.themeTitle(accent)}",
            )
        }
    }

    private fun syncSynthParams() {
        val s = _uiState.value
        synthEngine.updateParameters(s.currentSong.baseFrequencyHz, s.eqGains, s.bassBoostEnabled)
    }

    fun selectTab(tab: BottomTab) {
        _uiState.update { it.copy(activeTab = tab, isNowPlayingOpen = false) }
    }

    fun openNowPlaying() {
        _uiState.update { it.copy(isNowPlayingOpen = true) }
    }

    fun closeNowPlaying() {
        _uiState.update { it.copy(isNowPlayingOpen = false) }
    }

    fun updateHomeSearch(query: String) {
        _uiState.update { it.copy(homeSearchQuery = query) }
    }

    fun toggleCategory(category: MusicCategory) {
        _uiState.update { state ->
            state.copy(selectedCategory = if (state.selectedCategory == category) null else category)
        }
    }

    fun clearCategoryFilter() {
        _uiState.update { it.copy(selectedCategory = null, homeSearchQuery = "") }
    }

    fun toggleLibrarySearch() {
        _uiState.update { state ->
            val next = !state.isLibrarySearchExpanded
            state.copy(
                isLibrarySearchExpanded = next,
                librarySearchQuery = if (!next) "" else state.librarySearchQuery,
            )
        }
    }

    fun updateLibrarySearch(query: String) {
        _uiState.update { it.copy(librarySearchQuery = query) }
    }

    fun selectLibraryFilter(filter: LibraryFilter) {
        _uiState.update { it.copy(libraryFilter = filter) }
    }

    fun playSong(
        song: Song,
        contextLabel: String = "Playlist · Chill Vibes",
        openPlayer: Boolean = false,
        contextPlaylistId: String? = null,
    ) {
        val isSame = _uiState.value.currentSong.id == song.id
        val shouldPlay = if (isSame && !openPlayer) !_uiState.value.isPlaying else true
        _uiState.update { state ->
            state.copy(
                currentSong = song,
                currentContextLabel = contextLabel,
                currentContextPlaylistId = contextPlaylistId,
                positionSeconds = if (isSame) state.positionSeconds else 0,
                isPlaying = shouldPlay,
                isNowPlayingOpen = openPlayer || state.isNowPlayingOpen,
            )
        }
        syncSynthParams()
        updatePlaybackLoop(shouldPlay)
    }

    fun playPlaylist(playlist: Playlist, openPlayer: Boolean = true) {
        val firstSong = playlist.songIds.firstOrNull()
            ?.let { id -> _uiState.value.songs.find { it.id == id } }
            ?: _uiState.value.songs.first()
        val s = currentStrings
        playSong(
            firstSong,
            contextLabel = "${s.playlistPrefix} · ${s.playlistTitle(playlist)}",
            openPlayer = openPlayer,
            contextPlaylistId = playlist.id,
        )
    }

    fun playPlaylistById(playlistId: String, openPlayer: Boolean = true) {
        val pl = _uiState.value.playlists.find { it.id == playlistId } ?: return
        playPlaylist(pl, openPlayer = openPlayer)
    }

    fun togglePlayPause() {
        val next = !_uiState.value.isPlaying
        _uiState.update { it.copy(isPlaying = next) }
        updatePlaybackLoop(next)
    }

    fun seekTo(seconds: Int) {
        val max = _uiState.value.currentSong.durationSeconds
        _uiState.update { it.copy(positionSeconds = seconds.coerceIn(0, max)) }
    }

    fun skipNext() {
        val state = _uiState.value
        val list = state.songs
        if (list.isEmpty()) return
        val nextSong = if (state.shuffleEnabled && list.size > 1) {
            list.filter { it.id != state.currentSong.id }.random()
        } else {
            val idx = list.indexOfFirst { it.id == state.currentSong.id }.coerceAtLeast(0)
            list[(idx + 1) % list.size]
        }
        _uiState.update { it.copy(currentSong = nextSong, positionSeconds = 0, isPlaying = true) }
        syncSynthParams()
        updatePlaybackLoop(true)
    }

    fun skipPrevious() {
        val state = _uiState.value
        if (state.positionSeconds > 4) {
            seekTo(0)
            return
        }
        val list = state.songs
        if (list.isEmpty()) return
        val idx = list.indexOfFirst { it.id == state.currentSong.id }.coerceAtLeast(0)
        val prevSong = list[(idx - 1 + list.size) % list.size]
        _uiState.update { it.copy(currentSong = prevSong, positionSeconds = 0, isPlaying = true) }
        syncSynthParams()
        updatePlaybackLoop(true)
    }

    fun toggleShuffle() {
        _uiState.update { state ->
            val next = !state.shuffleEnabled
            state.copy(
                shuffleEnabled = next,
                feedbackMessage = if (next) "Shuffle enabled" else "Shuffle off",
            )
        }
    }

    fun cycleRepeatMode() {
        _uiState.update { state ->
            val next = when (state.repeatMode) {
                RepeatMode.OFF -> RepeatMode.ALL
                RepeatMode.ALL -> RepeatMode.ONE
                RepeatMode.ONE -> RepeatMode.OFF
            }
            val msg = when (next) {
                RepeatMode.OFF -> "Repeat off"
                RepeatMode.ALL -> "Repeat all"
                RepeatMode.ONE -> "Repeat current track"
            }
            state.copy(repeatMode = next, feedbackMessage = msg)
        }
    }

    fun toggleFavorite(songId: String) {
        _uiState.update { state ->
            val updated = state.favoriteSongIds.toMutableSet()
            val added = if (updated.contains(songId)) {
                updated.remove(songId)
                false
            } else {
                updated.add(songId)
                true
            }
            MusicRepository.saveFavoriteIds(appContext, updated)
            state.copy(
                favoriteSongIds = updated,
                feedbackMessage = if (added) "Added to Favorites" else "Removed from Favorites",
            )
        }
    }

    fun openCreatePlaylistDialog() {
        _uiState.update { it.copy(showCreatePlaylistDialog = true) }
    }

    fun dismissCreatePlaylistDialog() {
        _uiState.update { it.copy(showCreatePlaylistDialog = false) }
    }

    fun createPlaylist(title: String, artwork: ArtworkType) {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return
        val newPlaylist = Playlist(
            id = "custom_${UUID.randomUUID().toString().take(8)}",
            title = trimmed,
            subtitle = "Created by Hitesh",
            baseSongCount = 0,
            artwork = artwork,
            songIds = listOf(_uiState.value.currentSong.id),
            isCustom = true,
        )
        _uiState.update { state ->
            val updated = listOf(newPlaylist) + state.playlists
            MusicRepository.saveCustomPlaylists(appContext, updated)
            state.copy(
                playlists = updated,
                showCreatePlaylistDialog = false,
                activeTab = BottomTab.LIBRARY,
                libraryFilter = LibraryFilter.PLAYLISTS,
                feedbackMessage = "Created \"$trimmed\"",
            )
        }
    }

    fun deletePlaylist(playlistId: String) {
        _uiState.update { state ->
            val target = state.playlists.find { it.id == playlistId } ?: return@update state
            if (!target.isCustom) return@update state.copy(feedbackMessage = "Default playlists can't be deleted")
            val updated = state.playlists.filterNot { it.id == playlistId }
            MusicRepository.saveCustomPlaylists(appContext, updated)
            state.copy(
                playlists = updated,
                activePlaylistDetail = if (state.activePlaylistDetail?.id == playlistId) null else state.activePlaylistDetail,
                feedbackMessage = "Deleted \"${target.title}\"",
            )
        }
    }

    fun addCurrentSongToPlaylist(playlistId: String) {
        val currentSong = _uiState.value.currentSong
        _uiState.update { state ->
            var added = false
            val updated = state.playlists.map { pl ->
                if (pl.id == playlistId && !pl.songIds.contains(currentSong.id)) {
                    added = true
                    pl.copy(songIds = pl.songIds + currentSong.id)
                } else {
                    pl
                }
            }
            MusicRepository.saveCustomPlaylists(appContext, updated)
            val plName = updated.find { it.id == playlistId }?.title ?: "Playlist"
            state.copy(
                playlists = updated,
                showAddToPlaylistSheet = false,
                feedbackMessage = if (added) "Added \"${currentSong.title}\" to $plName" else "Already in $plName",
            )
        }
    }

    fun openEqualizer() {
        _uiState.update { it.copy(showEqualizerSheet = true) }
    }

    fun closeEqualizer() {
        _uiState.update { it.copy(showEqualizerSheet = false) }
    }

    fun updateEqBand(index: Int, value: Float) {
        _uiState.update { state ->
            val gains = state.eqGains.toMutableList()
            if (index in gains.indices) {
                gains[index] = value.coerceIn(-1f, 1f)
            }
            state.copy(eqGains = gains, selectedEqPreset = "Custom")
        }
        syncSynthParams()
    }

    fun selectEqPreset(presetName: String) {
        val preset = MusicRepository.eqPresets.find { it.name == presetName } ?: return
        _uiState.update { it.copy(eqGains = preset.gains, selectedEqPreset = preset.name) }
        syncSynthParams()
    }

    fun toggleBassBoost() {
        _uiState.update { it.copy(bassBoostEnabled = !it.bassBoostEnabled) }
        syncSynthParams()
    }

    fun toggleSynthAudio() {
        val next = !_uiState.value.isSynthAudioEnabled
        _uiState.update {
            it.copy(
                isSynthAudioEnabled = next,
                feedbackMessage = if (next) "Ambient synth audio on" else "Silent playback mode",
            )
        }
        if (next && _uiState.value.isPlaying) {
            synthEngine.start()
        } else {
            synthEngine.stop()
        }
    }

    fun openQueueLyrics(initialTab: Int = 0) {
        _uiState.update { it.copy(showQueueLyricsSheet = true, queueLyricsInitialTab = initialTab) }
    }

    fun closeQueueLyrics() {
        _uiState.update { it.copy(showQueueLyricsSheet = false) }
    }

    fun openAddToPlaylist() {
        _uiState.update { it.copy(showAddToPlaylistSheet = true) }
    }

    fun closeAddToPlaylist() {
        _uiState.update { it.copy(showAddToPlaylistSheet = false) }
    }

    fun openPlaylistDetail(playlist: Playlist) {
        _uiState.update { it.copy(activePlaylistDetail = playlist) }
    }

    fun closePlaylistDetail() {
        _uiState.update { it.copy(activePlaylistDetail = null) }
    }

    fun openNotifications() {
        _uiState.update { state ->
            state.copy(
                showNotificationsSheet = true,
                notifications = state.notifications.map { it.copy(unread = false) },
            )
        }
    }

    fun closeNotifications() {
        _uiState.update { it.copy(showNotificationsSheet = false) }
    }

    fun openProfileMenu() {
        _uiState.update { it.copy(showProfileMenuSheet = true) }
    }

    fun closeProfileMenu() {
        _uiState.update { it.copy(showProfileMenuSheet = false) }
    }

    fun toggleBillingCycle(annual: Boolean) {
        _uiState.update { it.copy(isAnnualBilling = annual) }
    }

    fun selectPlan(planId: String) {
        _uiState.update { it.copy(selectedPlanId = planId) }
    }

    fun activateSelectedPlan() {
        val planId = _uiState.value.selectedPlanId
        val planName = MusicRepository.premiumPlans.find { it.id == planId }?.name ?: "Premium"
        MusicRepository.saveActivePlanId(appContext, planId)
        _uiState.update {
            it.copy(
                activePlanId = planId,
                feedbackMessage = "AeroWave $planName trial activated!",
            )
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }

    private fun updatePlaybackLoop(playing: Boolean) {
        if (playing) {
            if (_uiState.value.isSynthAudioEnabled) {
                synthEngine.start()
            }
            if (tickerJob?.isActive != true) {
                tickerJob = viewModelScope.launch {
                    while (true) {
                        delay(1000L)
                        val s = _uiState.value
                        if (!s.isPlaying) break
                        if (s.positionSeconds + 1 >= s.currentSong.durationSeconds) {
                            when (s.repeatMode) {
                                RepeatMode.ONE -> _uiState.update { it.copy(positionSeconds = 0) }
                                RepeatMode.ALL -> skipNext()
                                RepeatMode.OFF -> {
                                    val idx = s.songs.indexOfFirst { it.id == s.currentSong.id }
                                    if (idx < s.songs.lastIndex || s.shuffleEnabled) {
                                        skipNext()
                                    } else {
                                        _uiState.update { it.copy(isPlaying = false, positionSeconds = 0) }
                                        synthEngine.stop()
                                        break
                                    }
                                }
                            }
                        } else {
                            _uiState.update { it.copy(positionSeconds = it.positionSeconds + 1) }
                        }
                    }
                }
            }
        } else {
            synthEngine.stop()
            tickerJob?.cancel()
            tickerJob = null
        }
    }

    override fun onCleared() {
        super.onCleared()
        synthEngine.stop()
        tickerJob?.cancel()
    }
}

fun formatTime(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return "%d:%02d".format(mins, secs)
}
