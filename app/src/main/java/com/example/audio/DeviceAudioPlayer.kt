package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.PowerManager
import com.example.data.AudioMediaUri
import com.example.data.Song
import java.io.IOException

class DeviceAudioPlayer(context: Context) {
    private val appContext = context.applicationContext
    private var mediaPlayer: MediaPlayer? = null
    private var isPrepared = false
    private var playWhenReady = false
    private var pendingSeekMillis = 0
    private var audioEnabled = true
    private var playbackError: ((Exception) -> Unit)? = null

    val currentSongUri: String?
        get() = activeSongUri

    private var activeSongUri: String? = null

    fun play(
        song: Song,
        onPrepared: (Int) -> Unit,
        onCompletion: () -> Unit,
        onError: (Exception) -> Unit,
        playWhenReady: Boolean = true,
    ) {
        release()
        val player = try {
            MediaPlayer()
        } catch (exception: IllegalStateException) {
            onError(exception)
            return
        } catch (exception: SecurityException) {
            onError(exception)
            return
        }
        mediaPlayer = player
        this.playWhenReady = playWhenReady
        isPrepared = false
        pendingSeekMillis = 0
        playbackError = onError
        try {
            val mediaUri = AudioMediaUri.parse(song.uri)
            activeSongUri = mediaUri.toString()
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build(),
            )
            player.setWakeMode(appContext, PowerManager.PARTIAL_WAKE_LOCK)

            player.setOnPreparedListener { preparedPlayer ->
                if (preparedPlayer !== mediaPlayer) return@setOnPreparedListener
                try {
                    isPrepared = true
                    if (pendingSeekMillis > 0) {
                        preparedPlayer.seekTo(pendingSeekMillis)
                        pendingSeekMillis = 0
                    }
                    applyVolume(preparedPlayer)
                    if (this.playWhenReady) preparedPlayer.start()
                    onPrepared(preparedPlayer.duration)
                } catch (exception: IllegalArgumentException) {
                    fail(preparedPlayer, exception, onError)
                } catch (exception: IllegalStateException) {
                    fail(preparedPlayer, exception, onError)
                } catch (exception: SecurityException) {
                    fail(preparedPlayer, exception, onError)
                }
            }
            player.setOnCompletionListener {
                if (it === mediaPlayer) onCompletion()
            }
            player.setOnErrorListener { failedPlayer, what, extra ->
                fail(
                    failedPlayer,
                    IllegalStateException("MediaPlayer failed (what=$what, extra=$extra)."),
                    onError,
                )
                true
            }

            player.setDataSource(appContext, mediaUri)
            player.prepareAsync()
        } catch (exception: IOException) {
            fail(player, exception, onError)
        } catch (exception: IllegalArgumentException) {
            fail(player, exception, onError)
        } catch (exception: SecurityException) {
            fail(player, exception, onError)
        } catch (exception: IllegalStateException) {
            fail(player, exception, onError)
        }
    }

    fun pause() {
        playWhenReady = false
        val player = mediaPlayer
        if (isPrepared && player != null) {
            try {
                if (player.isPlaying) player.pause()
            } catch (exception: IllegalStateException) {
                failCurrentPlayer(exception)
            }
        }
    }

    fun resume() {
        playWhenReady = true
        val player = mediaPlayer
        if (isPrepared && player != null) {
            try {
                if (!player.isPlaying) {
                    if (player.duration > 0 && player.currentPosition >= player.duration) player.seekTo(0)
                    player.start()
                }
            } catch (exception: IllegalArgumentException) {
                failCurrentPlayer(exception)
            } catch (exception: IllegalStateException) {
                failCurrentPlayer(exception)
            } catch (exception: SecurityException) {
                failCurrentPlayer(exception)
            }
        }
    }

    fun seekTo(positionMillis: Int) {
        val safePosition = positionMillis.coerceAtLeast(0)
        val player = mediaPlayer
        if (isPrepared && player != null) {
            try {
                player.seekTo(safePosition)
            } catch (exception: IllegalArgumentException) {
                failCurrentPlayer(exception)
            } catch (exception: IllegalStateException) {
                failCurrentPlayer(exception)
            }
        } else if (mediaPlayer != null) {
            pendingSeekMillis = safePosition
        }
    }

    fun currentPositionMillis(): Int {
        val player = mediaPlayer
        if (!isPrepared || player == null) return pendingSeekMillis
        return try {
            player.currentPosition
        } catch (exception: IllegalStateException) {
            failCurrentPlayer(exception)
            0
        }
    }

    fun setAudioEnabled(enabled: Boolean) {
        audioEnabled = enabled
        mediaPlayer?.let { player ->
            try {
                applyVolume(player)
            } catch (exception: IllegalStateException) {
                failCurrentPlayer(exception)
            }
        }
    }

    fun release() {
        mediaPlayer?.release()
        mediaPlayer = null
        activeSongUri = null
        isPrepared = false
        playWhenReady = false
        pendingSeekMillis = 0
        playbackError = null
    }

    private fun failCurrentPlayer(exception: Exception) {
        val player = mediaPlayer ?: return
        val onError = playbackError ?: return
        fail(player, exception, onError)
    }

    private fun fail(
        player: MediaPlayer,
        exception: Exception,
        onError: (Exception) -> Unit,
    ) {
        if (player !== mediaPlayer) return
        release()
        onError(exception)
    }

    private fun applyVolume(player: MediaPlayer) {
        val volume = if (audioEnabled) 1f else 0f
        player.setVolume(volume, volume)
    }
}
