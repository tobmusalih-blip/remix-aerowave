package com.example.audio

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.MediaDescription
import android.media.MediaMetadata
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import android.util.Log
import androidx.core.app.ServiceCompat
import com.example.MainActivity
import com.example.R
import com.example.data.AudioArtworkCache
import com.example.data.AudioMediaUri
import com.example.data.RepeatMode
import com.example.data.Song
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

data class PlaybackSnapshot(
    val queue: List<Song>,
    val currentIndex: Int,
    val isPlaying: Boolean,
    val positionMillis: Int,
)

interface PlaybackListener {
    fun onPlaybackChanged(snapshot: PlaybackSnapshot)
    fun onPlaybackError(song: Song, exception: Exception)
}

class MusicPlaybackService : Service() {
    inner class LocalBinder : Binder() {
        val service: MusicPlaybackService
            get() = this@MusicPlaybackService
    }

    private val binder = LocalBinder()
    private val listeners = linkedSetOf<PlaybackListener>()
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val audioPlayer by lazy { DeviceAudioPlayer(this) }
    private var mediaSession: MediaSession? = null
    private var queue: List<Song> = emptyList()
    private var currentIndex = -1
    private var isPlaying = false
    private var repeatMode = RepeatMode.OFF
    private var shuffleEnabled = false
    private var audioEnabled = true
    private var isForeground = false
    private var lastSkipActionAtMillis: Long? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        mediaSession = MediaSession(this, SESSION_TAG).apply {
            setFlags(
                MediaSession.FLAG_HANDLES_MEDIA_BUTTONS or
                    MediaSession.FLAG_HANDLES_TRANSPORT_CONTROLS,
            )
            setCallback(object : MediaSession.Callback() {
                override fun onPlay() = resumePlayback()
                override fun onPause() = pausePlayback()
                override fun onStop() = stopPlayback()
                override fun onSkipToNext() = skipNext()
                override fun onSkipToPrevious() = skipPrevious()
                override fun onSeekTo(pos: Long) = seekTo(pos.toInt())
                override fun onSkipToQueueItem(id: Long) = playQueueItem(id.toInt())
            })
        }
    }

    override fun onBind(intent: Intent?): IBinder = binder

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PLAY_PAUSE -> togglePlayback()
            ACTION_PREVIOUS -> skipPrevious()
            ACTION_NEXT -> skipNext()
            ACTION_START -> {
                if (ensureForeground()) {
                    updateSession()
                } else {
                    stopSelf(startId)
                }
            }
        }
        return START_NOT_STICKY
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        if (!isPlaying) {
            stopForeground(STOP_FOREGROUND_REMOVE)
            isForeground = false
            stopSelf()
        }
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        serviceScope.cancel()
        audioPlayer.release()
        mediaSession?.run {
            isActive = false
            release()
        }
        mediaSession = null
        super.onDestroy()
    }

    fun addListener(listener: PlaybackListener) {
        listeners += listener
        listener.onPlaybackChanged(snapshot())
    }

    fun removeListener(listener: PlaybackListener) {
        listeners -= listener
    }

    fun currentSongId(): String? = queue.getOrNull(currentIndex)?.id

    fun currentQueueIds(): List<String> = queue.map(Song::id)

    fun currentPositionMillis(): Int = audioPlayer.currentPositionMillis()

    fun playQueue(songs: List<Song>, startIndex: Int, playWhenReady: Boolean = true) {
        if (songs.isEmpty()) return
        val safeIndex = startIndex.coerceIn(songs.indices)
        val selectedSong = songs[safeIndex]
        try {
            AudioMediaUri.parse(selectedSong.uri)
        } catch (exception: IllegalArgumentException) {
            reportPlaybackFailure(selectedSong, exception)
            return
        }
        queue = songs.toList()
        currentIndex = safeIndex
        isPlaying = playWhenReady
        playCurrentSong()
    }

    fun pausePlayback() {
        if (currentIndex < 0) return
        isPlaying = false
        audioPlayer.pause()
        updateSession()
        notifyListeners()
    }

    fun resumePlayback() {
        val song = queue.getOrNull(currentIndex) ?: return
        if (audioPlayer.currentSongUri != song.uri) {
            isPlaying = true
            playCurrentSong()
            return
        }
        if (!ensureForeground(song)) return
        isPlaying = true
        audioPlayer.resume()
        updateSession()
        notifyListeners()
    }

    fun togglePlayback() {
        if (isPlaying) pausePlayback() else resumePlayback()
    }

    fun skipNext() {
        if (queue.isEmpty() || !acceptSkipAction()) return
        advanceToNext()
    }

    private fun advanceToNext() {
        if (queue.isEmpty()) return
        currentIndex = when {
            currentIndex !in queue.indices -> 0
            queue.size == 1 -> 0
            shuffleEnabled -> queue.indices.filter { it != currentIndex }.random()
            else -> (currentIndex + 1) % queue.size
        }
        playCurrentSong()
    }

    fun skipPrevious() {
        if (queue.isEmpty() || !acceptSkipAction()) return
        currentIndex = when {
            currentIndex !in queue.indices -> queue.lastIndex
            currentIndex == 0 -> queue.lastIndex
            else -> currentIndex - 1
        }
        playCurrentSong()
    }

    private fun acceptSkipAction(): Boolean {
        val now = SystemClock.elapsedRealtime()
        val previous = lastSkipActionAtMillis
        if (previous != null && now - previous < SKIP_DEBOUNCE_MILLIS) return false
        lastSkipActionAtMillis = now
        return true
    }

    fun seekTo(positionMillis: Int) {
        audioPlayer.seekTo(positionMillis.coerceAtLeast(0))
        updateSession()
        notifyListeners()
    }

    fun setAudioEnabled(enabled: Boolean) {
        audioEnabled = enabled
        audioPlayer.setAudioEnabled(enabled)
    }

    fun setRepeatMode(mode: RepeatMode) {
        repeatMode = mode
        updateSession()
    }

    fun setShuffleEnabled(enabled: Boolean) {
        shuffleEnabled = enabled
        updateSession()
    }

    fun stopPlayback() {
        isPlaying = false
        audioPlayer.release()
        queue = emptyList()
        currentIndex = -1
        mediaSession?.apply {
            setMetadata(null)
        }
        updateSession()
        mediaSession?.isActive = false
        if (isForeground) {
            stopForeground(STOP_FOREGROUND_REMOVE)
            isForeground = false
        }
        stopSelf()
        notifyListeners()
    }

    private fun playQueueItem(index: Int) {
        if (index !in queue.indices) return
        currentIndex = index
        isPlaying = true
        playCurrentSong()
    }

    private fun playCurrentSong() {
        val song = queue.getOrNull(currentIndex) ?: return
        if (!ensureForeground(song)) return
        audioPlayer.setAudioEnabled(audioEnabled)
        audioPlayer.play(
            song = song,
            onPrepared = { durationMillis ->
                val updatedSong = song.copy(durationSeconds = (durationMillis / 1000).coerceAtLeast(0))
                queue = queue.map { if (it.id == song.id) updatedSong else it }
                updateMetadata(updatedSong)
                updateSession()
                notifyListeners()
            },
            onCompletion = ::onSongCompleted,
            onError = { exception ->
                reportPlaybackFailure(song, exception)
            },
            playWhenReady = isPlaying,
        )
        updateMetadata(song)
        updateSession()
        notifyListeners()
    }

    private fun onSongCompleted() {
        when {
            repeatMode == RepeatMode.ONE -> playCurrentSong()
            currentIndex < queue.lastIndex -> advanceToNext()
            repeatMode == RepeatMode.ALL || shuffleEnabled -> advanceToNext()
            else -> {
                isPlaying = false
                updateSession()
                notifyListeners()
            }
        }
    }

    private fun updateMetadata(song: Song) {
        val baseMetadata = MediaMetadata.Builder()
            .putString(MediaMetadata.METADATA_KEY_MEDIA_ID, song.id)
            .putString(MediaMetadata.METADATA_KEY_TITLE, song.title)
            .putString(MediaMetadata.METADATA_KEY_ARTIST, song.artist)
            .putString(MediaMetadata.METADATA_KEY_ALBUM, song.album)
            .putLong(MediaMetadata.METADATA_KEY_DURATION, song.durationSeconds * 1000L)
            .build()
        mediaSession?.setMetadata(baseMetadata)

        serviceScope.launch {
            val artwork = AudioArtworkCache.load(this@MusicPlaybackService, song.uri)
            if (artwork != null && currentSongId() == song.id) {
                val metadataWithArtwork = MediaMetadata.Builder(baseMetadata)
                    .putBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART, artwork)
                    .putBitmap(MediaMetadata.METADATA_KEY_ART, artwork)
                    .build()
                mediaSession?.setMetadata(metadataWithArtwork)
                updateNotification()
            }
        }
    }

    private fun updateSession() {
        val session = mediaSession ?: return
        val queueItems = queue.mapIndexed { index, song ->
            val description = MediaDescription.Builder()
                .setMediaId(song.id)
                .setTitle(song.title)
                .setSubtitle(song.artist)
                .setMediaUri(android.net.Uri.parse(song.uri))
                .build()
            MediaSession.QueueItem(description, index.toLong())
        }
        session.setQueue(queueItems)
        session.setQueueTitle(getString(R.string.on_device_queue))
        val actions = PlaybackState.ACTION_PLAY or
            PlaybackState.ACTION_PAUSE or
            PlaybackState.ACTION_PLAY_PAUSE or
            PlaybackState.ACTION_SKIP_TO_NEXT or
            PlaybackState.ACTION_SKIP_TO_PREVIOUS or
            PlaybackState.ACTION_SEEK_TO or
            PlaybackState.ACTION_SKIP_TO_QUEUE_ITEM
        val playbackState = PlaybackState.Builder()
            .setActions(actions)
            .setActiveQueueItemId(currentIndex.toLong())
            .setState(
                when {
                    queue.isEmpty() -> PlaybackState.STATE_STOPPED
                    isPlaying -> PlaybackState.STATE_PLAYING
                    else -> PlaybackState.STATE_PAUSED
                },
                currentPositionMillis().toLong(),
                if (isPlaying) 1f else 0f,
                SystemClock.elapsedRealtime(),
            )
            .build()
        session.setPlaybackState(playbackState)
        if (queue.isNotEmpty()) session.isActive = true
        updateNotification()
    }

    private fun ensureForeground(song: Song? = queue.getOrNull(currentIndex)): Boolean {
        if (isForeground) return true
        val serviceType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
        } else {
            0
        }
        return try {
            createNotificationChannel()
            ServiceCompat.startForeground(this, NOTIFICATION_ID, buildNotification(), serviceType)
            isForeground = true
            true
        } catch (exception: SecurityException) {
            reportForegroundStartFailure(song, exception)
            false
        } catch (exception: IllegalStateException) {
            reportForegroundStartFailure(song, exception)
            false
        }
    }

    private fun reportForegroundStartFailure(song: Song?, exception: Exception) {
        isPlaying = false
        if (song != null) {
            reportPlaybackFailure(song, exception)
        } else {
            Log.e(TAG, "Unable to start the media playback foreground service.", exception)
            notifyListeners()
        }
    }

    private fun reportPlaybackFailure(song: Song, exception: Exception) {
        val mimeType = resolveAudioMimeType(song.uri)
        Log.e(TAG, "Unable to play device audio uri=${song.uri}, mimeType=${mimeType ?: "unknown"}.", exception)
        isPlaying = false
        updateSession()
        notifyListeners()
        listeners.toList().forEach { it.onPlaybackError(song, exception) }
    }

    private fun resolveAudioMimeType(uriString: String): String? {
        val mediaUri = try {
            AudioMediaUri.parse(uriString)
        } catch (exception: IllegalArgumentException) {
            Log.w(TAG, "Cannot resolve MIME type for invalid audio URI $uriString.", exception)
            return null
        }
        return try {
            contentResolver.getType(mediaUri)
        } catch (exception: SecurityException) {
            Log.w(TAG, "Permission denied while resolving MIME type for $mediaUri.", exception)
            null
        } catch (exception: IllegalArgumentException) {
            Log.w(TAG, "Invalid audio URI while resolving MIME type: $mediaUri.", exception)
            null
        } catch (exception: IllegalStateException) {
            Log.w(TAG, "Unable to resolve MIME type for $mediaUri.", exception)
            null
        }
    }

    private fun updateNotification() {
        val notification = buildNotification()
        if (isForeground) {
            getSystemService(NotificationManager::class.java).notify(NOTIFICATION_ID, notification)
        }
    }

    private fun buildNotification(): Notification {
        val song = queue.getOrNull(currentIndex)
        val playPauseAction = if (isPlaying) {
            Notification.Action.Builder(
                android.R.drawable.ic_media_pause,
                getString(R.string.cd_pause),
                servicePendingIntent(ACTION_PLAY_PAUSE, REQUEST_PLAY_PAUSE),
            ).build()
        } else {
            Notification.Action.Builder(
                android.R.drawable.ic_media_play,
                getString(R.string.cd_play),
                servicePendingIntent(ACTION_PLAY_PAUSE, REQUEST_PLAY_PAUSE),
            ).build()
        }
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            Notification.Builder(this)
        }
        val sessionStyle = mediaSession?.sessionToken?.let { token ->
            Notification.MediaStyle()
                .setMediaSession(token)
                .setShowActionsInCompactView(0, 1, 2)
        }
        return builder
            .setSmallIcon(R.drawable.ic_media_notification)
            .setContentTitle(song?.title ?: getString(R.string.app_name))
            .setContentText(song?.artist ?: getString(R.string.on_device_queue))
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setOngoing(isPlaying)
            .setContentIntent(
                PendingIntent.getActivity(
                    this,
                    REQUEST_OPEN_APP,
                    Intent(this, MainActivity::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                ),
            )
            .addAction(
                Notification.Action.Builder(
                    android.R.drawable.ic_media_previous,
                    getString(R.string.cd_previous),
                    servicePendingIntent(ACTION_PREVIOUS, REQUEST_PREVIOUS),
                ).build(),
            )
            .addAction(playPauseAction)
            .addAction(
                Notification.Action.Builder(
                    android.R.drawable.ic_media_next,
                    getString(R.string.cd_next),
                    servicePendingIntent(ACTION_NEXT, REQUEST_NEXT),
                ).build(),
            )
            .also { if (sessionStyle != null) it.setStyle(sessionStyle) }
            .build()
    }

    private fun servicePendingIntent(action: String, requestCode: Int): PendingIntent =
        PendingIntent.getService(
            this,
            requestCode,
            Intent(this, MusicPlaybackService::class.java).setAction(action),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.media_playback_channel),
                NotificationManager.IMPORTANCE_LOW,
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun notifyListeners() {
        val current = snapshot()
        listeners.toList().forEach { it.onPlaybackChanged(current) }
    }

    private fun snapshot(): PlaybackSnapshot = PlaybackSnapshot(
        queue = queue,
        currentIndex = currentIndex,
        isPlaying = isPlaying,
        positionMillis = currentPositionMillis(),
    )

    companion object {
        const val ACTION_START = "com.example.audio.action.START"
        private const val ACTION_PLAY_PAUSE = "com.example.audio.action.PLAY_PAUSE"
        private const val ACTION_PREVIOUS = "com.example.audio.action.PREVIOUS"
        private const val ACTION_NEXT = "com.example.audio.action.NEXT"
        private const val CHANNEL_ID = "aerowave_media_playback"
        private const val NOTIFICATION_ID = 8201
        private const val REQUEST_OPEN_APP = 1
        private const val REQUEST_PREVIOUS = 2
        private const val REQUEST_PLAY_PAUSE = 3
        private const val REQUEST_NEXT = 4
        private const val SKIP_DEBOUNCE_MILLIS = 250L
        private const val SESSION_TAG = "AeroWavePlayback"
        private const val TAG = "MusicPlaybackService"
    }
}
