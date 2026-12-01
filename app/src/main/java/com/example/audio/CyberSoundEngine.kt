package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.model.CyberSound
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class CyberSoundEngine(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var playbackJob: Job? = null
    private val sampleRate = 44100

    fun preview(sound: CyberSound, onComplete: () -> Unit = {}) {
        stop()
        playbackJob = scope.launch {
            val pcm = synthesizePattern(sound, durationSeconds = 2.4)
            playBufferOnce(pcm, isAlarm = false)
            if (isActive) {
                onComplete()
            }
        }
    }

    fun startLoop(sound: CyberSound, vibrate: Boolean) {
        stop()
        if (vibrate) {
            startVibrationPattern(sound)
        }
        playbackJob = scope.launch {
            val pcm = synthesizePattern(sound, durationSeconds = 3.2)
            playBufferLooping(pcm)
        }
    }

    fun stop() {
        playbackJob?.cancel()
        playbackJob = null
        stopVibration()
    }

    private fun playBufferOnce(pcm: ShortArray, isAlarm: Boolean) {
        val track = createAudioTrack(pcm.size, isAlarm = isAlarm) ?: return
        try {
            track.play()
            var offset = 0
            val chunkSize = 2048
            while (offset < pcm.size && playbackJob?.isActive == true) {
                val count = minOf(chunkSize, pcm.size - offset)
                val written = track.write(pcm, offset, count)
                if (written <= 0) break
                offset += written
            }
        } catch (_: Throwable) {
            // Audio device unavailable in headless or test environment
        } finally {
            runCatching {
                track.stop()
                track.release()
            }
        }
    }

    private fun playBufferLooping(pcm: ShortArray) {
        val track = createAudioTrack(pcm.size, isAlarm = true) ?: return
        try {
            track.play()
            val chunkSize = 2048
            while (playbackJob?.isActive == true) {
                var offset = 0
                while (offset < pcm.size && playbackJob?.isActive == true) {
                    val count = minOf(chunkSize, pcm.size - offset)
                    val written = track.write(pcm, offset, count)
                    if (written <= 0) break
                    offset += written
                }
            }
        } catch (_: Throwable) {
            // Audio device unavailable in headless or test environment
        } finally {
            runCatching {
                track.stop()
                track.release()
            }
        }
    }

    private fun createAudioTrack(sampleCount: Int, isAlarm: Boolean): AudioTrack? = runCatching {
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        ).coerceAtLeast(4096)

        val usage = if (isAlarm) {
            AudioAttributes.USAGE_ALARM
        } else {
            AudioAttributes.USAGE_MEDIA
        }

        val attrs = AudioAttributes.Builder()
            .setUsage(usage)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val format = AudioFormat.Builder()
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setSampleRate(sampleRate)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .build()

        AudioTrack.Builder()
            .setAudioAttributes(attrs)
            .setAudioFormat(format)
            .setBufferSizeInBytes(maxOf(minBuf, minOf(sampleCount * 2, 16384)))
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
    }.getOrNull()

    private fun synthesizePattern(sound: CyberSound, durationSeconds: Double): ShortArray {
        val totalSamples = (sampleRate * durationSeconds).toInt()
        val buffer = ShortArray(totalSamples)
        val twoPi = 2.0 * PI

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            val sample = when (sound) {
                CyberSound.CYBER_PULSE -> {
                    // Sub-bass warm throb + futuristic 4-step cyan arpeggio
                    val step = ((t / 0.20).toInt()) % 8
                    val localT = t % 0.20
                    val freqs = doubleArrayOf(440.0, 554.37, 659.25, 880.0, 659.25, 554.37, 440.0, 0.0)
                    val noteFreq = freqs[step]
                    val noteEnv = exp(-localT * 11.0) * (1.0 - exp(-localT * 180.0))
                    val lead = if (noteFreq > 0.0) {
                        (sin(twoPi * noteFreq * t) * 0.65 +
                            sin(twoPi * noteFreq * 2.0 * t) * 0.25 +
                            sin(twoPi * noteFreq * 0.5 * t) * 0.15) * noteEnv
                    } else 0.0
                    val subT = t % 0.80
                    val subEnv = exp(-subT * 3.5)
                    val sub = sin(twoPi * 110.0 * t) * 0.45 * subEnv
                    (lead * 0.65 + sub * 0.5)
                }

                CyberSound.QUANTUM_CHIME -> {
                    // Crystalline FM synthesis bell chords
                    val notes = listOf(
                        0.0 to 523.25,
                        0.28 to 659.25,
                        0.56 to 783.99,
                        0.84 to 1046.50,
                        1.40 to 783.99,
                        1.75 to 1174.66,
                    )
                    var sum = 0.0
                    for ((start, freq) in notes) {
                        val dt = t - start
                        if (dt >= 0.0 && dt < 1.3) {
                            val env = exp(-dt * 3.4) * (1.0 - exp(-dt * 220.0))
                            val modIndex = 1.6 * exp(-dt * 5.0)
                            val modulator = sin(twoPi * (freq * 2.756) * dt) * modIndex
                            sum += sin(twoPi * freq * dt + modulator) * env * 0.36
                        }
                    }
                    sum
                }

                CyberSound.NEURAL_SIREN -> {
                    // Sci-fi modulated dual-oscillator frequency sweep
                    val cycle = t % 1.6
                    val env = if (cycle < 1.25) {
                        val attack = (cycle / 0.06).coerceAtMost(1.0)
                        val release = ((1.25 - cycle) / 0.18).coerceAtMost(1.0)
                        attack * release
                    } else 0.0
                    val lfo = 0.5 + 0.5 * sin(twoPi * 1.25 * cycle - PI / 2.0)
                    val freq = 340.0 + 420.0 * lfo
                    val phase = twoPi * (340.0 * cycle + 420.0 * (0.5 * cycle - sin(twoPi * 1.25 * cycle) / (2.0 * twoPi * 1.25)))
                    val tremolo = 0.75 + 0.25 * sin(twoPi * 12.0 * t)
                    (sin(phase) * 0.6 + sin(phase * 1.5) * 0.22 + sin(twoPi * freq * 0.5 * t) * 0.18) * env * tremolo * 0.78
                }

                CyberSound.GRID_OVERDRIVE -> {
                    // Tight 132 BPM cyber-tech digital staccato sequence
                    val sixteenth = 60.0 / 132.0 / 4.0
                    val idx = (t / sixteenth).toInt() % 16
                    val localT = t % sixteenth
                    val pattern = doubleArrayOf(
                        587.33, 0.0, 587.33, 880.0,
                        0.0, 739.99, 880.0, 0.0,
                        1174.66, 0.0, 880.0, 739.99,
                        587.33, 0.0, 440.0, 0.0,
                    )
                    val freq = pattern[idx]
                    val gate = if (freq > 0.0) {
                        exp(-localT * 24.0) * (1.0 - exp(-localT * 400.0))
                    } else 0.0
                    val synth = if (freq > 0.0) {
                        // Harmonic-rich cyber lead
                        (sin(twoPi * freq * t) * 0.55 +
                            sin(twoPi * freq * 2.0 * t) * 0.28 +
                            sin(twoPi * freq * 3.0 * t) * 0.12) * gate
                    } else 0.0
                    val kickT = t % (sixteenth * 4.0)
                    val kickPitch = 140.0 * exp(-kickT * 26.0) + 48.0
                    val kick = sin(twoPi * kickPitch * kickT) * exp(-kickT * 14.0) * 0.45
                    synth * 0.68 + kick
                }

                CyberSound.ORBITAL_RADAR -> {
                    // Deep space sonar ping with resonant echo taps
                    val cycle = t % 1.6
                    val echoes = listOf(
                        Triple(0.0, 1.0, 880.0),
                        Triple(0.32, 0.52, 880.0),
                        Triple(0.64, 0.26, 880.0),
                        Triple(0.96, 0.12, 880.0),
                    )
                    var sum = 0.0
                    for ((delay, gain, freq) in echoes) {
                        val dt = cycle - delay
                        if (dt >= 0.0 && dt < 0.7) {
                            val env = exp(-dt * 8.5) * (1.0 - exp(-dt * 250.0))
                            val ping = sin(twoPi * freq * dt) * 0.7 +
                                sin(twoPi * (freq * 1.5) * dt) * 0.22 +
                                sin(twoPi * (freq * 2.0) * dt) * 0.08
                            sum += ping * env * gain * 0.68
                        }
                    }
                    sum
                }
            }

            // Soft clip + smooth fade at loop boundaries to prevent clicks
            val fadeSamples = 600
            val boundaryGain = when {
                i < fadeSamples -> i.toDouble() / fadeSamples
                i > totalSamples - fadeSamples -> (totalSamples - i).toDouble() / fadeSamples
                else -> 1.0
            }
            val clipped = (sample * boundaryGain).coerceIn(-0.95, 0.95)
            buffer[i] = (clipped * Short.MAX_VALUE).toInt().toShort()
        }
        return buffer
    }

    private fun startVibrationPattern(sound: CyberSound) {
        val vibrator = getVibrator() ?: return
        val pattern = when (sound) {
            CyberSound.CYBER_PULSE -> longArrayOf(0, 220, 120, 220, 400)
            CyberSound.QUANTUM_CHIME -> longArrayOf(0, 140, 160, 140, 160, 240, 500)
            CyberSound.NEURAL_SIREN -> longArrayOf(0, 500, 200, 500, 300)
            CyberSound.GRID_OVERDRIVE -> longArrayOf(0, 100, 80, 100, 80, 100, 80, 250, 250)
            CyberSound.ORBITAL_RADAR -> longArrayOf(0, 180, 220, 100, 700)
        }
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(pattern, 0))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(pattern, 0)
            }
        }
    }

    private fun stopVibration() {
        runCatching {
            getVibrator()?.cancel()
        }
    }

    private fun getVibrator(): Vibrator? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }.getOrNull()
}
