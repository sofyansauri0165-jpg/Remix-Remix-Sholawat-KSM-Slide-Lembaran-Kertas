package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/**
 * Synthesizes a gentle, tactile paper-turn swish using shaped, bandpass-filtered noise,
 * matching the Web Audio API implementation in paperSound.ts.
 */
class PaperSoundPlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22050
    private val pcmSamples: ShortArray by lazy { synthesizePaperSwish() }

    fun play() {
        scope.launch {
            var track: AudioTrack? = null
            try {
                val samples = pcmSamples
                val bufferBytes = samples.size * 2
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(bufferBytes)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(samples, 0, samples.size)
                track.play()
                kotlinx.coroutines.delay(240)
            } catch (_: Throwable) {
                // Ignore audio playback errors gracefully
            } finally {
                try {
                    track?.stop()
                } catch (_: Throwable) {
                }
                try {
                    track?.release()
                } catch (_: Throwable) {
                }
            }
        }
    }

    private fun synthesizePaperSwish(): ShortArray {
        val durationSec = 0.19
        val totalSamples = (sampleRate * durationSec).toInt()
        val output = ShortArray(totalSamples)
        val rng = Random(42)

        // Biquad bandpass filter state (sweeping 1400 Hz -> 2600 Hz, Q = 0.9)
        var x1 = 0.0
        var x2 = 0.0
        var y1 = 0.0
        var y2 = 0.0
        val q = 0.9

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / totalSamples
            val shapeEnv = sin(PI * t) * (1.0 - t * 0.35)
            val gainEnv = if (t < 0.24) {
                0.01 + (0.22 - 0.01) * (t / 0.24)
            } else {
                0.22 * (0.001 / 0.22).pow((t - 0.24) / (1.0 - 0.24))
            }

            val rawNoise = (rng.nextDouble() * 2.0 - 1.0) * shapeEnv * 0.45

            // Exponential frequency sweep 1400 -> 2600 Hz
            val freq = 1400.0 * (2600.0 / 1400.0).pow(t)
            val omega = 2.0 * PI * freq / sampleRate
            val alpha = sin(omega) / (2.0 * q)
            val cosOmega = cos(omega)

            val b0 = alpha
            val b1 = 0.0
            val b2 = -alpha
            val a0 = 1.0 + alpha
            val a1 = -2.0 * cosOmega
            val a2 = 1.0 - alpha

            val filtered = (b0 / a0) * rawNoise +
                (b1 / a0) * x1 +
                (b2 / a0) * x2 -
                (a1 / a0) * y1 -
                (a2 / a0) * y2

            x2 = x1
            x1 = rawNoise
            y2 = y1
            y1 = filtered

            val sampleValue = (filtered * gainEnv * 3.8).coerceIn(-1.0, 1.0)
            output[i] = (sampleValue * Short.MAX_VALUE).toInt().toShort()
        }

        return output
    }
}
