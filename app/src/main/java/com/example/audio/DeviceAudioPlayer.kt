package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.PowerManager
import com.example.data.Song
import java.io.IOException

class DeviceAudioPlayer(context: Context) {
    private val appContext = context.applicationContext
    private var mediaPlayer: MediaPlayer? = null
    private var isPrepared = false
    private var playWhenReady = false
    private var pendingSeekMillis = 0
    private var audioEnabled = true

    val currentSongUri: String?
        get() = activeSongUri

    private var activeSongUri: String? = null

    fun play(
        song: Song,
        onPrepared: (Int) -> Unit,
        onCompletion: () -> Unit,
        onError: (Exception) -> Unit,
    ) {
        release()
        val player = MediaPlayer()
        mediaPlayer = player
        activeSongUri = song.uri
        playWhenReady = true
        isPrepared = false
        pendingSeekMillis = 0
        player.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build(),
        )
        player.setWakeMode(appContext, PowerManager.PARTIAL_WAKE_LOCK)

        player.setOnPreparedListener { preparedPlayer ->
            if (preparedPlayer !== mediaPlayer) return@setOnPreparedListener
            isPrepared = true
            if (pendingSeekMillis > 0) {
                preparedPlayer.seekTo(pendingSeekMillis)
                pendingSeekMillis = 0
            }
            applyVolume(preparedPlayer)
            if (playWhenReady) preparedPlayer.start()
            onPrepared(preparedPlayer.duration)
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

        try {
            player.setDataSource(appContext, Uri.parse(song.uri))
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
        if (isPrepared) {
            mediaPlayer?.let { player ->
                if (player.isPlaying) player.pause()
            }
        }
    }

    fun resume() {
        playWhenReady = true
        if (isPrepared) {
            mediaPlayer?.let { player ->
                if (!player.isPlaying) {
                    if (player.duration > 0 && player.currentPosition >= player.duration) {
                        player.seekTo(0)
                    }
                    player.start()
                }
            }
        }
    }

    fun seekTo(positionMillis: Int) {
        val safePosition = positionMillis.coerceAtLeast(0)
        if (isPrepared) {
            mediaPlayer?.seekTo(safePosition)
        } else if (mediaPlayer != null) {
            pendingSeekMillis = safePosition
        }
    }

    fun currentPositionMillis(): Int =
        if (isPrepared) mediaPlayer?.currentPosition ?: 0 else pendingSeekMillis

    fun setAudioEnabled(enabled: Boolean) {
        audioEnabled = enabled
        mediaPlayer?.let(::applyVolume)
    }

    fun release() {
        mediaPlayer?.release()
        mediaPlayer = null
        activeSongUri = null
        isPrepared = false
        playWhenReady = false
        pendingSeekMillis = 0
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
