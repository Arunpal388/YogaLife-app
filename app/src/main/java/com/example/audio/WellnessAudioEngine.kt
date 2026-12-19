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
import kotlin.math.exp
import kotlin.math.sin

class WellnessAudioEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var droneJob: Job? = null
    private var chimeJob: Job? = null

    fun startAmbientDrone(baseFrequencyHz: Float = 432f) {
        stopAmbientDrone()
        droneJob = scope.launch {
            val sampleRate = 22050
            val bufferSamples = sampleRate / 2
            val minBuffer = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val track = try {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(maxOf(minBuffer, bufferSamples * 2))
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            } catch (_: Exception) {
                return@launch
            }

            try {
                track.play()
                val samples = ShortArray(bufferSamples)
                var phase1 = 0.0
                var phase2 = 0.0
                var lfoPhase = 0.0
                val f1 = baseFrequencyHz.toDouble()
                val f2 = (baseFrequencyHz * 1.5).toDouble() // Warm fifth overtone
                val lfoFreq = 0.12 // Gentle breathing swell

                while (isActive) {
                    for (i in samples.indices) {
                        val swell = 0.65 + 0.35 * sin(lfoPhase)
                        val wave = (0.65 * sin(phase1) + 0.25 * sin(phase2)) * swell
                        samples[i] = (wave * 3200.0).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                        phase1 += 2.0 * PI * f1 / sampleRate
                        phase2 += 2.0 * PI * f2 / sampleRate
                        lfoPhase += 2.0 * PI * lfoFreq / sampleRate
                        if (phase1 > 2.0 * PI) phase1 -= 2.0 * PI
                        if (phase2 > 2.0 * PI) phase2 -= 2.0 * PI
                        if (lfoPhase > 2.0 * PI) lfoPhase -= 2.0 * PI
                    }
                    track.write(samples, 0, samples.size)
                }
            } catch (_: Exception) {
                // Safe audio fallback
            } finally {
                try {
                    track.stop()
                    track.release()
                } catch (_: Exception) {
                }
            }
        }
    }

    fun stopAmbientDrone() {
        droneJob?.cancel()
        droneJob = null
    }

    fun playSingingBowlChime(frequencyHz: Float = 528f, durationMs: Int = 900) {
        chimeJob?.cancel()
        chimeJob = scope.launch {
            val sampleRate = 22050
            val count = (sampleRate * durationMs) / 1000
            val samples = ShortArray(count)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val env = exp(-3.8 * t)
                val attack = (i / (sampleRate * 0.02)).coerceAtMost(1.0)
                val wave = (0.7 * sin(2.0 * PI * frequencyHz * t) +
                    0.3 * sin(2.0 * PI * frequencyHz * 2.01 * t)) * env * attack
                samples[i] = (wave * 9000.0).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            val track = try {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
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
                    .setBufferSizeInBytes(samples.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
            } catch (_: Exception) {
                return@launch
            }
            try {
                track.write(samples, 0, samples.size)
                track.play()
                kotlinx.coroutines.delay(durationMs.toLong() + 100L)
            } catch (_: Exception) {
            } finally {
                try {
                    track.stop()
                    track.release()
                } catch (_: Exception) {
                }
            }
        }
    }

    fun release() {
        stopAmbientDrone()
        chimeJob?.cancel()
    }
}
