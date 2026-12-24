package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

/**
 * Gentle, permission-free ambient synth chord engine using Android AudioTrack.
 * Safely catches device audio initialization failures so headless emulators never crash.
 */
class SynthAudioEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var playbackJob: Job? = null

    @Volatile
    private var baseFreqHz: Double = 174.61

    @Volatile
    private var bassGain: Float = 1.0f

    @Volatile
    private var warmthGain: Float = 1.0f

    @Volatile
    private var shimmerGain: Float = 1.0f

    fun updateParameters(baseFrequencyHz: Double, eqGains: List<Float>, bassBoost: Boolean) {
        baseFreqHz = baseFrequencyHz.coerceIn(110.0, 330.0)
        val low = ((eqGains.getOrNull(0) ?: 0f) + (eqGains.getOrNull(1) ?: 0f)) * 0.5f
        val mid = eqGains.getOrNull(2) ?: 0f
        val high = ((eqGains.getOrNull(3) ?: 0f) + (eqGains.getOrNull(4) ?: 0f)) * 0.5f
        bassGain = (1.0f + low * 0.45f + if (bassBoost) 0.25f else 0f).coerceIn(0.25f, 1.8f)
        warmthGain = (1.0f + mid * 0.35f).coerceIn(0.3f, 1.6f)
        shimmerGain = (1.0f + high * 0.4f).coerceIn(0.25f, 1.6f)
    }

    fun start() {
        if (playbackJob?.isActive == true) return
        playbackJob = scope.launch {
            val sampleRate = 22050
            val chunkSamples = 1024
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            )
            if (minBuf <= 0) return@launch

            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build(),
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build(),
                    )
                    .setBufferSizeInBytes(maxOf(minBuf, chunkSamples * 4))
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull() ?: return@launch

            try {
                track.play()
                val buffer = ShortArray(chunkSamples)
                var sampleIndex = 0L
                val chordSemitones = arrayOf(
                    doubleArrayOf(0.0, 4.0, 7.0, 11.0),   // maj7
                    doubleArrayOf(-3.0, 0.0, 4.0, 7.0),   // min7
                    doubleArrayOf(-5.0, -1.0, 2.0, 5.0),  // maj7-ish
                    doubleArrayOf(-7.0, -3.0, 0.0, 4.0),  // add9 feel
                )
                val samplesPerChord = sampleRate * 4 // smooth 4-second chord progression
                while (isActive) {
                    val chordIdx = ((sampleIndex / samplesPerChord) % chordSemitones.size).toInt()
                    val intervals = chordSemitones[chordIdx]
                    val chordPos = (sampleIndex % samplesPerChord).toDouble() / samplesPerChord
                    val envelope = when {
                        chordPos < 0.08 -> chordPos / 0.08
                        chordPos > 0.88 -> (1.0 - chordPos) / 0.12
                        else -> 1.0
                    }
                    val root = baseFreqHz
                    val f1 = root * Math.pow(2.0, intervals[0] / 12.0)
                    val f2 = root * Math.pow(2.0, intervals[1] / 12.0)
                    val f3 = root * Math.pow(2.0, intervals[2] / 12.0)
                    val f4 = root * Math.pow(2.0, intervals[3] / 12.0)

                    for (i in 0 until chunkSamples) {
                        val t = (sampleIndex + i).toDouble() / sampleRate
                        val lfo = 0.82 + 0.18 * sin(2.0 * PI * 0.25 * t)
                        val pad = (
                            sin(2.0 * PI * f1 * t) * 0.34 * bassGain +
                                sin(2.0 * PI * f2 * t) * 0.24 * warmthGain +
                                sin(2.0 * PI * f3 * t) * 0.22 * warmthGain +
                                sin(2.0 * PI * f4 * t) * 0.14 * shimmerGain
                            ) * envelope * lfo
                        // Soft gentle output level
                        val scaled = (pad * 3600.0).coerceIn(-28000.0, 28000.0)
                        buffer[i] = scaled.toInt().toShort()
                    }
                    sampleIndex += chunkSamples
                    track.write(buffer, 0, chunkSamples)
                }
            } catch (_: Exception) {
                // Swallow audio errors gracefully on devices without audio sink
            } finally {
                runCatching { track.pause() }
                runCatching { track.flush() }
                runCatching { track.release() }
            }
        }
    }

    fun stop() {
        playbackJob?.cancel()
        playbackJob = null
    }
}
