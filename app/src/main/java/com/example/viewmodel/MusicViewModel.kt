package com.example.viewmodel

import android.Manifest
import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.core.content.ContextCompat
import com.example.audio.MusicPlaybackService
import com.example.audio.PlaybackListener
import com.example.audio.PlaybackSnapshot
import com.example.data.AppNotification
import com.example.data.ArtworkType
import com.example.data.BottomTab
import com.example.data.MusicRepository
import com.example.data.Playlist
import com.example.data.RepeatMode
import com.example.data.Song
import com.example.data.SongDisplayMode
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
    val librarySearchQuery: String = "",
    val isLibrarySearchExpanded: Boolean = false,
    val songs: List<Song> = emptyList(),
    val playbackQueue: List<Song> = emptyList(),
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
    val songDisplayMode: SongDisplayMode = SongDisplayMode.STANDARD,
    val isSettingsScreenOpen: Boolean = false,
    val currentContextPlaylistId: String? = null,
    val activePlaylistDetail: Playlist? = null,
    val feedbackMessage: String? = null,
) {
    val unreadNotificationCount: Int
        get() = notifications.count { it.unread }

    val filteredLibraryPlaylists: List<Playlist>
        get() {
            val q = librarySearchQuery.trim()
            if (q.isEmpty()) return playlists
            return playlists.filter {
                it.title.contains(q, ignoreCase = true) ||
                    it.subtitle.contains(q, ignoreCase = true)
            }
        }

    fun displaySongCount(playlist: Playlist): Int {
        val availableSongIds = songs.mapTo(mutableSetOf()) { it.id }
        return playlist.songIds.count(availableSongIds::contains)
    }
}

class MusicViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private var tickerJob: Job? = null
    private var playbackService: MusicPlaybackService? = null
    private var pendingPlayback: Pair<List<Song>, Int>? = null
    private var pendingPlaybackPlayWhenReady = true
    private var pendingSeekMillis: Int? = null
    private var isServiceBound = false
    private var audioPermissionDenied = false

    private val _uiState = MutableStateFlow(MusicUiState())
    val uiState: StateFlow<MusicUiState> = _uiState.asStateFlow()

    private val playbackListener = object : PlaybackListener {
        override fun onPlaybackChanged(snapshot: PlaybackSnapshot) {
            val song = snapshot.queue.getOrNull(snapshot.currentIndex)
            if (song != null && _uiState.value.currentSong?.id != song.id) {
                MusicRepository.saveLastPlayedSongId(appContext, song.id)
            }
            _uiState.update { state ->
                state.copy(
                    playbackQueue = snapshot.queue,
                    currentSong = song ?: state.currentSong,
                    isPlaying = snapshot.isPlaying,
                    positionSeconds = (snapshot.positionMillis / 1000)
                        .coerceAtLeast(0)
                        .let { position ->
                            val duration = song?.durationSeconds ?: state.currentSong?.durationSeconds ?: 0
                            if (duration > 0) position.coerceAtMost(duration) else position
                        },
                )
            }
            updatePlaybackLoop(snapshot.isPlaying)
        }

        override fun onPlaybackError(song: Song, exception: Exception) {
            reportPlaybackError(song, exception)
        }
    }

    private val playbackConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            val serviceBinder = binder as? MusicPlaybackService.LocalBinder
            if (serviceBinder == null) {
                Log.e(TAG, "Playback service returned an unexpected binder.")
                val pendingSong = pendingPlayback?.let { (queue, index) -> queue.getOrNull(index) }
                pendingPlayback = null
                unbindPlaybackService()
                pendingSong?.let {
                    reportPlaybackError(it, IllegalStateException("Invalid playback service binder."))
                }
                return
            }
            playbackService = serviceBinder.service
            val service = serviceBinder.service
            try {
                service.setAudioEnabled(_uiState.value.isAudioEnabled)
                service.setRepeatMode(_uiState.value.repeatMode)
                service.setShuffleEnabled(_uiState.value.shuffleEnabled)
                service.addListener(playbackListener)
                if (audioPermissionDenied) {
                    service.stopPlayback()
                    return
                }
                pendingPlayback?.let { (queue, index) ->
                    service.playQueue(queue, index, pendingPlaybackPlayWhenReady)
                    pendingPlayback = null
                    pendingPlaybackPlayWhenReady = true
                }
                pendingSeekMillis?.let(service::seekTo)
                pendingSeekMillis = null
            } catch (exception: SecurityException) {
                handleServiceConnectionFailure(service, exception)
            } catch (exception: IllegalStateException) {
                handleServiceConnectionFailure(service, exception)
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            playbackService?.removeListener(playbackListener)
            playbackService = null
            _uiState.update { it.copy(isPlaying = false) }
            updatePlaybackLoop(false)
        }
    }

    init {
        val loadedFavs = MusicRepository.loadFavoriteIds(appContext)
        val loadedCustom = MusicRepository.loadCustomPlaylists(appContext)
        val loadedPlan = MusicRepository.loadActivePlanId(appContext)
        val loadedModeKey = MusicRepository.loadThemeMode(appContext)
        val loadedThemeId = MusicRepository.loadAccentThemeId(appContext)
        val loadedLangCode = MusicRepository.loadLanguage(appContext)
        val loadedDisplayModeKey = MusicRepository.loadSongDisplayMode(appContext)
        val mode = AppThemeMode.entries.find { it.storageKey == loadedModeKey } ?: AppThemeMode.LIGHT
        val accent = AppAccentTheme.entries.find { it.id == loadedThemeId } ?: AppAccentTheme.LAVENDER
        val lang = AppLanguage.entries.find { it.code == loadedLangCode } ?: AppLanguage.EN
        val displayMode = SongDisplayMode.entries.find { it.storageKey == loadedDisplayModeKey }
            ?: SongDisplayMode.STANDARD
        _uiState.update { state ->
            state.copy(
                favoriteSongIds = loadedFavs,
                playlists = loadedCustom,
                activePlanId = loadedPlan,
                themeMode = mode,
                accentTheme = accent,
                appLanguage = lang,
                songDisplayMode = displayMode,
            )
        }
        bindPlaybackService()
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
            audioPermissionDenied = false
            _uiState.update {
                it.copy(audioPermissionGranted = true, audioLoadError = null)
            }
            loadDeviceSongs()
        } else {
            audioPermissionDenied = true
            playbackService?.stopPlayback()
            pendingPlayback = null
            updatePlaybackLoop(false)
            _uiState.update {
                it.copy(
                    songs = emptyList(),
                    playbackQueue = emptyList(),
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
                    playbackService?.stopPlayback()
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

    fun openSettings() {
        _uiState.update {
            it.copy(
                isSideDrawerOpen = false,
                isNowPlayingOpen = false,
                isSettingsScreenOpen = true,
            )
        }
    }

    fun closeSettings() {
        _uiState.update { it.copy(isSettingsScreenOpen = false) }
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

    fun setSongDisplayMode(mode: SongDisplayMode) {
        MusicRepository.saveSongDisplayMode(appContext, mode.storageKey)
        _uiState.update { it.copy(songDisplayMode = mode) }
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

    fun playSong(
        song: Song,
        contextLabel: String = "On device",
        openPlayer: Boolean = false,
        contextPlaylistId: String? = null,
        queue: List<Song>? = null,
    ) {
        val previousState = _uiState.value
        val requestedQueue = queue
            ?: contextPlaylistId?.let { playlistId ->
                previousState.playlists.find { it.id == playlistId }?.songIds
                    ?.mapNotNull { id -> previousState.songs.find { it.id == id } }
            }
            ?: previousState.songs
        val playbackQueue = if (requestedQueue.any { it.id == song.id }) requestedQueue else listOf(song)
        val songIndex = playbackQueue.indexOfFirst { it.id == song.id }
        val isSame = previousState.currentSong?.id == song.id
        val shouldPlay = if (isSame && !openPlayer) !previousState.isPlaying else true
        val serviceQueueIds = playbackService?.currentQueueIds()
            ?: pendingPlayback?.first?.map(Song::id)
        val alreadyLoaded = playbackService?.currentSongId() == song.id &&
            serviceQueueIds == playbackQueue.map(Song::id)
        MusicRepository.saveLastPlayedSongId(appContext, song.id)
        _uiState.update { state ->
            state.copy(
                currentSong = song,
                playbackQueue = playbackQueue,
                currentContextLabel = contextLabel,
                currentContextPlaylistId = contextPlaylistId,
                positionSeconds = if (isSame) state.positionSeconds else 0,
                isPlaying = shouldPlay,
                isNowPlayingOpen = openPlayer || state.isNowPlayingOpen,
            )
        }
        if (!shouldPlay) {
            playbackService?.pausePlayback()
            pendingPlayback = null
        } else if (alreadyLoaded && isSame) {
            playbackService?.resumePlayback()
        } else {
            startPlayback(playbackQueue, songIndex)
        }
        updatePlaybackLoop(shouldPlay)
    }

    fun playPlaylist(playlist: Playlist, openPlayer: Boolean = true) {
        val state = _uiState.value
        val playlistQueue = playlist.songIds.mapNotNull { id ->
            state.songs.find { it.id == id }
        }
        val firstSong = playlistQueue.firstOrNull()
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
            queue = playlistQueue,
        )
    }

    fun playQueueSong(song: Song, openPlayer: Boolean = true) {
        val state = _uiState.value
        playSong(
            song = song,
            contextLabel = state.currentContextLabel,
            openPlayer = openPlayer,
            contextPlaylistId = state.currentContextPlaylistId,
            queue = state.playbackQueue.ifEmpty { state.songs },
        )
    }

    fun togglePlayPause() {
        val state = _uiState.value
        val song = state.currentSong ?: return
        val next = !state.isPlaying
        if (next) {
            if (playbackService?.currentSongId() == song.id) {
                playbackService?.resumePlayback()
            } else {
                val queue = state.playbackQueue.ifEmpty { state.songs.ifEmpty { listOf(song) } }
                val index = queue.indexOfFirst { it.id == song.id }.coerceAtLeast(0)
                startPlayback(queue, index)
            }
        } else {
            playbackService?.pausePlayback()
            pendingPlayback = null
        }
        _uiState.update { it.copy(isPlaying = next) }
        updatePlaybackLoop(next)
    }

    fun seekTo(seconds: Int) {
        val song = _uiState.value.currentSong ?: return
        val position = seconds.coerceIn(0, song.durationSeconds)
        val positionMillis = position * 1000
        playbackService?.seekTo(positionMillis) ?: run { pendingSeekMillis = positionMillis }
        _uiState.update { it.copy(positionSeconds = position) }
    }

    fun skipNext() {
        skipInQueue(forward = true)
    }

    fun skipPrevious() {
        skipInQueue(forward = false)
    }

    private fun skipInQueue(forward: Boolean) {
        val state = _uiState.value
        val currentSong = state.currentSong ?: return
        val queue = state.playbackQueue.ifEmpty { state.songs.ifEmpty { listOf(currentSong) } }
        val service = playbackService
        if (service != null) {
            if (forward) service.skipNext() else service.skipPrevious()
            return
        }

        val currentIndex = queue.indexOfFirst { it.id == currentSong.id }
        val targetIndex = when {
            currentIndex < 0 -> if (forward) 0 else queue.lastIndex
            forward -> (currentIndex + 1) % queue.size
            else -> (currentIndex - 1 + queue.size) % queue.size
        }
        val playWhenReady = state.isPlaying
        _uiState.update {
            it.copy(
                currentSong = queue[targetIndex],
                playbackQueue = queue,
                positionSeconds = 0,
                isPlaying = playWhenReady,
            )
        }
        startPlayback(queue, targetIndex, playWhenReady)
        updatePlaybackLoop(playWhenReady)
    }

    fun toggleShuffle() {
        _uiState.update { state ->
            val next = !state.shuffleEnabled
            playbackService?.setShuffleEnabled(next)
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
            playbackService?.setRepeatMode(next)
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
                isLibrarySearchExpanded = false,
                librarySearchQuery = "",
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
        playbackService?.setAudioEnabled(next)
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
                feedbackMessage = "MUVY $planName trial activated!",
            )
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }

    fun showFeedbackMessage(message: String) {
        _uiState.update { it.copy(feedbackMessage = message) }
    }

    private fun startPlayback(queue: List<Song>, index: Int, playWhenReady: Boolean = true) {
        if (queue.isEmpty() || index !in queue.indices) return
        if (!bindPlaybackService()) {
            reportPlaybackError(queue[index], IllegalStateException("Unable to bind to the playback service."))
            return
        }

        pendingPlayback = queue.toList() to index
        pendingPlaybackPlayWhenReady = playWhenReady
        try {
            ContextCompat.startForegroundService(
                appContext,
                Intent(appContext, MusicPlaybackService::class.java)
                    .setAction(MusicPlaybackService.ACTION_START),
            )
            playbackService?.let { service ->
                service.playQueue(queue, index, playWhenReady)
                pendingPlayback = null
                pendingPlaybackPlayWhenReady = true
            }
        } catch (exception: SecurityException) {
            pendingPlayback = null
            pendingPlaybackPlayWhenReady = true
            reportPlaybackError(queue[index], exception)
        } catch (exception: IllegalStateException) {
            pendingPlayback = null
            pendingPlaybackPlayWhenReady = true
            reportPlaybackError(queue[index], exception)
        }
    }

    private fun bindPlaybackService(): Boolean {
        if (isServiceBound) return true
        return try {
            isServiceBound = appContext.bindService(
                Intent(appContext, MusicPlaybackService::class.java),
                playbackConnection,
                Context.BIND_AUTO_CREATE,
            )
            if (!isServiceBound) {
                Log.e(TAG, "Unable to bind to the media playback service.")
            }
            isServiceBound
        } catch (exception: SecurityException) {
            Log.e(TAG, "Permission denied while binding to the media playback service.", exception)
            false
        } catch (exception: IllegalStateException) {
            Log.e(TAG, "Unable to bind to the media playback service in the current state.", exception)
            false
        }
    }

    private fun handleServiceConnectionFailure(
        service: MusicPlaybackService,
        exception: Exception,
    ) {
        service.removeListener(playbackListener)
        playbackService = null
        val pendingSong = pendingPlayback?.let { (queue, index) -> queue.getOrNull(index) }
        pendingPlayback = null
        unbindPlaybackService()
        if (pendingSong != null) {
            reportPlaybackError(pendingSong, exception)
        } else {
            Log.e(TAG, "Unable to initialize the media playback service.", exception)
            _uiState.update { it.copy(isPlaying = false, feedbackMessage = currentStrings.trackPlaybackFailed) }
            updatePlaybackLoop(false)
        }
    }

    private fun unbindPlaybackService() {
        if (!isServiceBound) return
        try {
            appContext.unbindService(playbackConnection)
        } catch (exception: IllegalArgumentException) {
            Log.e(TAG, "Playback service connection was already unbound.", exception)
        } finally {
            isServiceBound = false
        }
    }

    private fun reportPlaybackError(song: Song, exception: Exception) {
        Log.e(TAG, "Unable to play device audio ${song.uri}.", exception)
        val isCurrentSong = _uiState.value.currentSong?.id == song.id
        _uiState.update { state ->
            state.copy(
                isPlaying = if (isCurrentSong) false else state.isPlaying,
                feedbackMessage = currentStrings.trackPlaybackFailed,
            )
        }
        updatePlaybackLoop(_uiState.value.isPlaying)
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
                            val position = (playbackService?.currentPositionMillis() ?: 0) / 1000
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
            tickerJob?.cancel()
            tickerJob = null
        }
    }

    override fun onCleared() {
        tickerJob?.cancel()
        playbackService?.removeListener(playbackListener)
        if (isServiceBound) {
            appContext.unbindService(playbackConnection)
        }
        super.onCleared()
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
