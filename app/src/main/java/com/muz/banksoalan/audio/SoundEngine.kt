package com.muz.banksoalan.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.sin

class SoundEngine(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val sfxExecutor = Executors.newSingleThreadExecutor()

    private val isBgmPlaying = AtomicBoolean(false)
    @Volatile
    private var bgmThread: Thread? = null

    var bgmEnabled: Boolean
        get() = prefs.getBoolean(KEY_BGM_ENABLED, true)
        set(value) {
            prefs.edit().putBoolean(KEY_BGM_ENABLED, value).apply()
            if (value) startBgm() else stopBgm()
        }

    var sfxEnabled: Boolean
        get() = prefs.getBoolean(KEY_SFX_ENABLED, true)
        set(value) {
            prefs.edit().putBoolean(KEY_SFX_ENABLED, value).apply()
        }

    fun startBgm() {
        if (!bgmEnabled) return
        if (isBgmPlaying.getAndSet(true)) return

        val thread = Thread {
            val sampleRate = 22050
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(2048)

            val track = try {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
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
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            } catch (_: Exception) {
                isBgmPlaying.set(false)
                return@Thread
            }

            // Melodi pentatonik lembut & ceria untuk kanak-kanak (Hz, durasi ms)
            val melody = arrayOf(
                523.25 to 360, // C5
                587.33 to 360, // D5
                659.25 to 360, // E5
                783.99 to 480, // G5
                659.25 to 360, // E5
                587.33 to 360, // D5
                523.25 to 600, // C5
                0.0 to 240,    // Rehat
                659.25 to 360, // E5
                783.99 to 360, // G5
                880.00 to 360, // A5
                783.99 to 480, // G5
                659.25 to 360, // E5
                587.33 to 360, // D5
                523.25 to 640, // C5
                0.0 to 320     // Rehat
            )

            try {
                track.play()
                var idx = 0
                while (isBgmPlaying.get() && !Thread.currentThread().isInterrupted) {
                    val (freq, ms) = melody[idx % melody.size]
                    idx++
                    val numSamples = (sampleRate * ms) / 1000
                    val pcm = ShortArray(numSamples)
                    if (freq > 0.0) {
                        val fadeSamples = (sampleRate * 0.035).toInt().coerceAtMost(numSamples / 3)
                        for (i in 0 until numSamples) {
                            val env = when {
                                i < fadeSamples -> i.toDouble() / fadeSamples
                                i > numSamples - fadeSamples -> (numSamples - i).toDouble() / fadeSamples
                                else -> 1.0
                            }
                            val t = i.toDouble() / sampleRate
                            // Gabungan gelombang sinus lembut + harmonik ringan (seperti kotak muzik)
                            val wave = 0.80 * sin(2.0 * PI * freq * t) + 0.20 * sin(2.0 * PI * (freq * 2.0) * t)
                            pcm[i] = (wave * env * 2200.0).toInt().toShort()
                        }
                    }
                    if (!isBgmPlaying.get()) break
                    track.write(pcm, 0, pcm.size)
                }
            } catch (_: Exception) {
                // Abaikan jika berhenti secara normal
            } finally {
                try {
                    track.stop()
                } catch (_: Exception) {
                }
                try {
                    track.release()
                } catch (_: Exception) {
                }
                isBgmPlaying.set(false)
            }
        }
        thread.isDaemon = true
        bgmThread = thread
        thread.start()
    }

    fun stopBgm() {
        isBgmPlaying.set(false)
        bgmThread?.interrupt()
        bgmThread = null
    }

    fun playClick() {
        if (!sfxEnabled) return
        playSequence(listOf(620.0 to 35, 820.0 to 35), amplitude = 5200.0)
    }

    fun playCorrect() {
        if (!sfxEnabled) return
        playSequence(
            listOf(523.25 to 90, 659.25 to 90, 783.99 to 150),
            amplitude = 7500.0
        )
    }

    fun playWrong() {
        if (!sfxEnabled) return
        playSequence(
            listOf(330.0 to 130, 261.63 to 200),
            amplitude = 6200.0
        )
    }

    fun playFanfare() {
        if (!sfxEnabled) return
        playSequence(
            listOf(
                523.25 to 100,
                659.25 to 100,
                783.99 to 100,
                1046.50 to 260
            ),
            amplitude = 8200.0
        )
    }

    private fun playSequence(notes: List<Pair<Double, Int>>, amplitude: Double) {
        sfxExecutor.execute {
            val sampleRate = 22050
            val totalSamples = notes.sumOf { (sampleRate * it.second) / 1000 }
            if (totalSamples <= 0) return@execute

            val pcm = ShortArray(totalSamples)
            var offset = 0
            for ((freq, ms) in notes) {
                val count = (sampleRate * ms) / 1000
                val fade = (count * 0.15).toInt().coerceAtLeast(1)
                for (i in 0 until count) {
                    val env = when {
                        i < fade -> i.toDouble() / fade
                        i > count - fade -> (count - i).toDouble() / fade
                        else -> 1.0
                    }
                    val t = i.toDouble() / sampleRate
                    val sample = if (freq > 0.0) sin(2.0 * PI * freq * t) else 0.0
                    if (offset + i < pcm.size) {
                        pcm[offset + i] = (sample * env * amplitude).toInt().toShort()
                    }
                }
                offset += count
            }

            val bufBytes = (pcm.size * 2).coerceAtLeast(
                AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
            )
            var track: AudioTrack? = null
            try {
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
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
                    .setBufferSizeInBytes(bufBytes)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                val durationMs = notes.sumOf { it.second }.toLong() + 40L
                Thread.sleep(durationMs)
            } catch (_: Exception) {
            } finally {
                try {
                    track?.stop()
                } catch (_: Exception) {
                }
                try {
                    track?.release()
                } catch (_: Exception) {
                }
            }
        }
    }

    fun release() {
        stopBgm()
        sfxExecutor.shutdownNow()
    }

    companion object {
        private const val PREFS_NAME = "bank_soalan_audio_prefs"
        private const val KEY_BGM_ENABLED = "bgm_enabled"
        private const val KEY_SFX_ENABLED = "sfx_enabled"
    }
}
