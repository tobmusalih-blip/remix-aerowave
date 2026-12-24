package com.example.viewmodel

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.core.content.ContextCompat
import com.example.audio.DeviceAudioPlayer
import com.example.data.AlbumInfo
import com.example.data.AppNotification
import com.example.data.ArtworkType
import com.example.data.ArtistInfo
import com.example.data.BottomTab
import com.example.data.LibraryFilter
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
import java.io.IOException
import java.util.UUID

data class MusicUiState(
    val activeTab: BottomTab = BottomTab.HOME,
    val isNowPlayingOpen: Boolean = false,
    val homeSearchQuery: String = "",
    val librarySearchQuery: String = "",
    val isLibrarySearchExpanded: Boolean = false,
    val libraryFilter: LibraryFilter = LibraryFilter.PLAYLISTS,
    val songs: List<Song> = emptyList(),
    val playlists: List<Playlist> = emptyList(),
    val favoriteSongIds: Set<String> = emptySet(),
    val currentSong: Song? = null,
    val currentContextLabel: String = "On device",
    val isPlaying: Boolean = false,
    val positionSeconds: Int = 0,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val eqGains: List<Float> = MusicRepository.eqPresets.first().gains,
    val selectedEqPreset: String = MusicRepository.eqPresets.first().name,
    val bassBoostEnabled: Boolean = true,
    val isAudioEnabled: Boolean = true,
    val isAnnualBilling: Boolean = true,
    val selectedPlanId: String = "individual",
    val activePlanId: String? = null,
    val notifications: List<AppNotification> = emptyList(),
    val audioPermissionGranted: Boolean = false,
    val isLoadingSongs: Boolean = false,
    val audioLoadError: String? = null,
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
    val currentContextPlaylistId: String? = null,
    val activePlaylistDetail: Playlist? = null,
    val feedbackMessage: String? = null,
) {
    val unreadNotificationCount: Int
        get() = notifications.count { it.unread }

    val filteredHomeSongs: List<Song>
        get() = songs.filter { song ->
            val q = homeSearchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                song.title.contains(q, ignoreCase = true) ||
                song.artist.contains(q, ignoreCase = true) ||
                song.album.contains(q, ignoreCase = true)
            matchesQuery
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

    val albums: List<AlbumInfo>
        get() = songs.groupBy { it.albumId to it.artistId }.map { (key, tracks) ->
            val first = tracks.first()
            AlbumInfo(
                id = "${key.first}_${key.second}",
                title = first.album,
                artist = first.artist,
                trackCount = tracks.size,
                artwork = first.artwork,
                primarySongId = first.id,
            )
        }

    val artists: List<ArtistInfo>
        get() = songs.groupBy { it.artistId }.map { (artistId, tracks) ->
            val first = tracks.first()
            ArtistInfo(
                id = artistId,
                name = first.artist,
                trackCount = tracks.size,
                artwork = first.artwork,
                primarySongId = first.id,
            )
        }

    fun displaySongCount(playlist: Playlist): Int {
        val availableSongIds = songs.mapTo(mutableSetOf()) { it.id }
        return playlist.songIds.count(availableSongIds::contains)
    }
}

class MusicViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val audioPlayer = DeviceAudioPlayer(appContext)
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
                playlists = loadedCustom,
                activePlanId = loadedPlan,
                themeMode = mode,
                accentTheme = accent,
                appLanguage = lang,
            )
        }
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

    fun onAudioPermissionResult(granted: Boolean) {
        if (granted) {
            _uiState.update {
                it.copy(audioPermissionGranted = true, audioLoadError = null)
            }
            loadDeviceSongs()
        } else {
            audioPlayer.release()
            updatePlaybackLoop(false)
            _uiState.update {
                it.copy(
                    songs = emptyList(),
                    currentSong = null,
                    isPlaying = false,
                    isNowPlayingOpen = false,
                    audioPermissionGranted = false,
                    isLoadingSongs = false,
                )
            }
        }
    }

    fun loadDeviceSongs() {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        if (ContextCompat.checkSelfPermission(appContext, permission) != PackageManager.PERMISSION_GRANTED) {
            onAudioPermissionResult(false)
            return
        }
        if (_uiState.value.isLoadingSongs) return

        _uiState.update {
            it.copy(audioPermissionGranted = true, isLoadingSongs = true, audioLoadError = null)
        }
        viewModelScope.launch {
            try {
                val songs = MusicRepository.loadDeviceSongs(appContext)
                val storedLastPlayedId = MusicRepository.loadLastPlayedSongId(appContext)
                val state = _uiState.value
                val currentSong = state.currentSong
                    ?.let { previous -> songs.find { it.id == previous.id } }
                    ?: songs.find { it.id == storedLastPlayedId }
                val validSongIds = songs.mapTo(mutableSetOf()) { it.id }
                val validFavorites = state.favoriteSongIds.intersect(validSongIds)
                if (validFavorites != state.favoriteSongIds) {
                    MusicRepository.saveFavoriteIds(appContext, validFavorites)
                }
                if (storedLastPlayedId != null && currentSong == null) {
                    MusicRepository.saveLastPlayedSongId(appContext, null)
                }
                _uiState.update {
                    it.copy(
                        songs = songs,
                        currentSong = currentSong,
                        isPlaying = it.isPlaying && currentSong != null,
                        positionSeconds = if (currentSong == null) 0 else it.positionSeconds,
                        favoriteSongIds = validFavorites,
                        isLoadingSongs = false,
                        audioLoadError = null,
                    )
                }
                if (currentSong == null) {
                    audioPlayer.release()
                    updatePlaybackLoop(false)
                }
            } catch (exception: SecurityException) {
                Log.e(TAG, "Audio permission was revoked while reading MediaStore.", exception)
                onAudioPermissionResult(false)
            } catch (exception: IOException) {
                Log.e(TAG, "Unable to load audio files from MediaStore.", exception)
                _uiState.update {
                    it.copy(
                        isLoadingSongs = false,
                        audioLoadError = exception.message ?: "MediaStore audio query failed.",
                    )
                }
            }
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

    fun selectTab(tab: BottomTab) {
        _uiState.update { it.copy(activeTab = tab, isNowPlayingOpen = false) }
    }

    fun openNowPlaying() {
        if (_uiState.value.currentSong == null) return
        _uiState.update { it.copy(isNowPlayingOpen = true) }
    }

    fun closeNowPlaying() {
        _uiState.update { it.copy(isNowPlayingOpen = false) }
    }

    fun updateHomeSearch(query: String) {
        _uiState.update { it.copy(homeSearchQuery = query) }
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
        contextLabel: String = "On device",
        openPlayer: Boolean = false,
        contextPlaylistId: String? = null,
    ) {
        val previousState = _uiState.value
        val isSame = previousState.currentSong?.id == song.id
        val shouldPlay = if (isSame && !openPlayer) !previousState.isPlaying else true
        val needsPlayerLoad = !isSame || audioPlayer.currentSongUri != song.uri
        MusicRepository.saveLastPlayedSongId(appContext, song.id)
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
        if (needsPlayerLoad) {
            startPlayback(song)
        } else if (shouldPlay) {
            audioPlayer.resume()
        } else {
            audioPlayer.pause()
        }
        updatePlaybackLoop(shouldPlay)
    }

    fun playPlaylist(playlist: Playlist, openPlayer: Boolean = true) {
        val state = _uiState.value
        val firstSong = playlist.songIds.firstNotNullOfOrNull { id ->
            state.songs.find { it.id == id }
        }
        if (firstSong == null) {
            _uiState.update { it.copy(feedbackMessage = currentStrings.emptyPlaylist) }
            return
        }
        val s = currentStrings
        playSong(
            firstSong,
            contextLabel = "${s.playlistPrefix} · ${s.playlistTitle(playlist)}",
            openPlayer = openPlayer,
            contextPlaylistId = playlist.id,
        )
    }

    fun togglePlayPause() {
        val state = _uiState.value
        val song = state.currentSong ?: return
        val next = !state.isPlaying
        if (next) {
            if (audioPlayer.currentSongUri == song.uri) {
                audioPlayer.resume()
            } else {
                startPlayback(song)
            }
        } else {
            audioPlayer.pause()
        }
        _uiState.update { it.copy(isPlaying = next) }
        updatePlaybackLoop(next)
    }

    fun seekTo(seconds: Int) {
        val song = _uiState.value.currentSong ?: return
        val position = seconds.coerceIn(0, song.durationSeconds)
        audioPlayer.seekTo(position * 1000)
        _uiState.update { it.copy(positionSeconds = position) }
    }

    fun skipNext() {
        val state = _uiState.value
        val list = state.songs
        val currentSong = state.currentSong ?: return
        if (list.size <= 1) {
            seekTo(0)
            return
        }
        val nextSong = if (state.shuffleEnabled && list.size > 1) {
            list.filter { it.id != currentSong.id }.random()
        } else {
            val idx = list.indexOfFirst { it.id == currentSong.id }.coerceAtLeast(0)
            list[(idx + 1) % list.size]
        }
        playSong(
            nextSong,
            contextLabel = state.currentContextLabel,
            openPlayer = state.isNowPlayingOpen,
            contextPlaylistId = state.currentContextPlaylistId,
        )
    }

    fun skipPrevious() {
        val state = _uiState.value
        if (state.positionSeconds > 4) {
            seekTo(0)
            return
        }
        val list = state.songs
        val currentSong = state.currentSong ?: return
        if (list.size <= 1) {
            seekTo(0)
            return
        }
        val idx = list.indexOfFirst { it.id == currentSong.id }.coerceAtLeast(0)
        val prevSong = list[(idx - 1 + list.size) % list.size]
        playSong(
            prevSong,
            contextLabel = state.currentContextLabel,
            openPlayer = state.isNowPlayingOpen,
            contextPlaylistId = state.currentContextPlaylistId,
        )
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
            subtitle = currentStrings.plCustomSub,
            artwork = artwork,
            songIds = listOfNotNull(_uiState.value.currentSong?.id),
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
        val currentSong = _uiState.value.currentSong ?: return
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
    }

    fun selectEqPreset(presetName: String) {
        val preset = MusicRepository.eqPresets.find { it.name == presetName } ?: return
        _uiState.update { it.copy(eqGains = preset.gains, selectedEqPreset = preset.name) }
    }

    fun toggleBassBoost() {
        _uiState.update { it.copy(bassBoostEnabled = !it.bassBoostEnabled) }
    }

    fun toggleAudioOutput() {
        val next = !_uiState.value.isAudioEnabled
        audioPlayer.setAudioEnabled(next)
        _uiState.update {
            it.copy(
                isAudioEnabled = next,
                feedbackMessage = if (next) currentStrings.audioOutputOn else currentStrings.audioOutputOff,
            )
        }
    }

    fun openQueueLyrics(initialTab: Int = 0) {
        if (_uiState.value.currentSong == null) return
        _uiState.update { it.copy(showQueueLyricsSheet = true, queueLyricsInitialTab = initialTab) }
    }

    fun closeQueueLyrics() {
        _uiState.update { it.copy(showQueueLyricsSheet = false) }
    }

    fun openAddToPlaylist() {
        if (_uiState.value.currentSong == null) return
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

    private fun startPlayback(song: Song) {
        audioPlayer.play(
            song = song,
            onPrepared = { durationMillis ->
                val durationSeconds = (durationMillis / 1000).coerceAtLeast(0)
                _uiState.update { state ->
                    val currentSong = state.currentSong
                    if (currentSong?.id != song.id || durationSeconds == 0) {
                        state
                    } else {
                        val updatedSong = currentSong.copy(durationSeconds = durationSeconds)
                        state.copy(
                            currentSong = updatedSong,
                            songs = state.songs.map { if (it.id == updatedSong.id) updatedSong else it },
                        )
                    }
                }
            },
            onCompletion = ::onSongCompleted,
            onError = { exception ->
                Log.e(TAG, "Unable to play device audio ${song.uri}.", exception)
                _uiState.update { state ->
                    if (state.currentSong?.id == song.id) {
                        state.copy(isPlaying = false, feedbackMessage = currentStrings.trackPlaybackFailed)
                    } else {
                        state
                    }
                }
                updatePlaybackLoop(false)
            },
        )
    }

    private fun onSongCompleted() {
        val state = _uiState.value
        val currentSong = state.currentSong ?: return
        if (state.repeatMode == RepeatMode.ONE ||
            state.repeatMode == RepeatMode.ALL && state.songs.size == 1
        ) {
            audioPlayer.seekTo(0)
            audioPlayer.resume()
            _uiState.update { it.copy(isPlaying = true, positionSeconds = 0) }
            return
        }

        val currentIndex = state.songs.indexOfFirst { it.id == currentSong.id }
        val hasNext = state.repeatMode == RepeatMode.ALL ||
            state.shuffleEnabled && state.songs.size > 1 ||
            currentIndex in 0 until state.songs.lastIndex
        if (hasNext) {
            skipNext()
        } else {
            _uiState.update {
                it.copy(isPlaying = false, positionSeconds = currentSong.durationSeconds)
            }
            updatePlaybackLoop(false)
        }
    }

    private fun updatePlaybackLoop(playing: Boolean) {
        if (playing) {
            if (tickerJob?.isActive != true) {
                tickerJob = viewModelScope.launch {
                    while (_uiState.value.isPlaying) {
                        delay(500L)
                        val state = _uiState.value
                        val song = state.currentSong ?: break
                        if (state.isPlaying) {
                            val position = audioPlayer.currentPositionMillis() / 1000
                            _uiState.update {
                                if (it.currentSong?.id == song.id && it.isPlaying) {
                                    it.copy(positionSeconds = position.coerceIn(0, song.durationSeconds))
                                } else {
                                    it
                                }
                            }
                        }
                    }
                }
            }
        } else {
            audioPlayer.pause()
            tickerJob?.cancel()
            tickerJob = null
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.release()
        tickerJob?.cancel()
    }

    private companion object {
        const val TAG = "MusicViewModel"
    }
}

fun formatTime(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return "%d:%02d".format(mins, secs)
}
