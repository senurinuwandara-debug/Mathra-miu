package com.mathra.keyboard

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Lightweight, zero-asset, zero-permission PCM synthesized keyboard sound engine.
 * Runs playback on a single background executor so keypresses never block the main thread.
 */
class KeyboardSoundEngine {

    private val executor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "MathraSoundFx").apply { isDaemon = true }
    }
    private val waveformCache = ConcurrentHashMap<KeyboardSoundStyle, ShortArray>()

    @Volatile
    private var released = false

    fun playKeySound(style: KeyboardSoundStyle, volume: Float, enabled: Boolean) {
        if (released || !enabled || style == KeyboardSoundStyle.NONE || volume <= 0.01f) return
        val safeVolume = volume.coerceIn(0f, 1f)
        runCatching {
            executor.execute {
                if (released) return@execute
                val samples = synthesizeWaveform(style)
                val scaled = ShortArray(samples.size) { i ->
                    (samples[i] * safeVolume).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                playPcmBuffer(scaled)
            }
        }
    }

    /**
     * Generates a crisp, pleasant, original short waveform (12–48ms) for each keyboard sound style.
     * Pure Kotlin so it is fast, cached, and directly unit-testable.
     */
    fun synthesizeWaveform(style: KeyboardSoundStyle): ShortArray {
        waveformCache[style]?.let { return it }
        val pcm = when (style) {
            KeyboardSoundStyle.NONE -> ShortArray(0)
            KeyboardSoundStyle.SOFT_CLICK -> makeTone(durationMs = 16, startFreq = 1800.0, endFreq = 650.0, decay = 9.0, noiseMix = 0.25)
            KeyboardSoundStyle.BUBBLE_POP -> makeTone(durationMs = 34, startFreq = 320.0, endFreq = 1150.0, decay = 6.5, noiseMix = 0.05)
            KeyboardSoundStyle.TEDDY_POP -> makeTone(durationMs = 38, startFreq = 440.0, endFreq = 860.0, decay = 6.0, noiseMix = 0.04)
            KeyboardSoundStyle.MECHANICAL -> makeTone(durationMs = 24, startFreq = 2600.0, endFreq = 220.0, decay = 11.0, noiseMix = 0.55)
            KeyboardSoundStyle.SOFT_TAP -> makeTone(durationMs = 18, startFreq = 520.0, endFreq = 190.0, decay = 10.0, noiseMix = 0.08)
            KeyboardSoundStyle.CUSTOM_CHIME -> makeChime()
        }
        waveformCache[style] = pcm
        return pcm
    }

    private fun makeTone(
        durationMs: Int,
        startFreq: Double,
        endFreq: Double,
        decay: Double,
        noiseMix: Double
    ): ShortArray {
        val sampleCount = (SAMPLE_RATE * durationMs) / 1000
        val out = ShortArray(sampleCount)
        val rng = Random(42)
        var phase = 0.0
        for (i in 0 until sampleCount) {
            val t = i.toDouble() / sampleCount.toDouble()
            val freq = startFreq + (endFreq - startFreq) * t
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = exp(-decay * t) * (if (t < 0.04) t / 0.04 else 1.0)
            val sine = sin(phase)
            val noise = rng.nextDouble(-1.0, 1.0)
            val mixed = (sine * (1.0 - noiseMix) + noise * noiseMix) * env
            out[i] = (mixed * 26000.0).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun makeChime(): ShortArray {
        val sampleCount = (SAMPLE_RATE * 46) / 1000
        val out = ShortArray(sampleCount)
        for (i in 0 until sampleCount) {
            val t = i.toDouble() / sampleCount.toDouble()
            val env = exp(-5.0 * t) * (if (t < 0.05) t / 0.05 else 1.0)
            val s = 0.6 * sin(2.0 * PI * 987.77 * i / SAMPLE_RATE) +
                0.4 * sin(2.0 * PI * 1479.98 * i / SAMPLE_RATE)
            out[i] = (s * env * 22000.0).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun playPcmBuffer(samples: ShortArray) {
        if (samples.isEmpty()) return
        val byteSize = samples.size * 2
        runCatching {
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(byteSize)
                .build()
            track.write(samples, 0, samples.size)
            track.play()
            Thread.sleep((samples.size * 1000L / SAMPLE_RATE) + 18L)
            track.stop()
            track.release()
        }
    }

    fun release() {
        released = true
        waveformCache.clear()
        executor.shutdownNow()
    }

    companion object {
        const val SAMPLE_RATE = 22050
    }
}
