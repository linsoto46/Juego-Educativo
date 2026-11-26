package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

enum class MusicTrack {
    NONE,
    MENU,
    OFFICE_EXPLORE,
    MISSION_ACTIVE,
    VICTORY
}

/**
 * Motor de audio sintetizado original en tiempo real para Android.
 * Soporta 4 pistas musicales diferenciadas (Menú, Oficina, Misión, Victoria),
 * control independiente de volumen y todos los efectos de sonido del juego.
 */
class SoundEngine {

    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile private var musicEnabled = true
    @Volatile private var sfxEnabled = true
    @Volatile private var musicVolume = 0.75f
    @Volatile private var sfxVolume = 0.85f
    @Volatile private var isPaused = false
    @Volatile private var currentTrack = MusicTrack.NONE

    private var musicJob: Job? = null
    private var musicTrack: AudioTrack? = null
    private var lastStepTimeMs = 0L

    fun setAudioPreferences(
        music: Boolean,
        sfx: Boolean,
        musicVol: Float,
        sfxVol: Float
    ) {
        musicEnabled = music
        sfxEnabled = sfx
        musicVolume = musicVol.coerceIn(0f, 1f)
        sfxVolume = sfxVol.coerceIn(0f, 1f)

        if (!music || musicVolume <= 0.001f) {
            stopMusicLoop()
        } else if (!isPaused && currentTrack != MusicTrack.NONE && musicJob == null) {
            startMusicLoop()
        }
    }

    fun playMusic(track: MusicTrack) {
        if (track == MusicTrack.NONE) {
            stopMusic()
            return
        }
        // Evitar reiniciar la misma pista si ya está sonando
        if (currentTrack == track && musicJob?.isActive == true) return
        currentTrack = track
        if (musicEnabled && musicVolume > 0.001f && !isPaused) {
            stopMusicLoop()
            startMusicLoop()
        }
    }

    fun stopMusic() {
        currentTrack = MusicTrack.NONE
        stopMusicLoop()
    }

    fun startAmbientMusic() = playMusic(MusicTrack.OFFICE_EXPLORE)
    fun playVictoryMusic() = playMusic(MusicTrack.VICTORY)

    fun onAppPause() {
        isPaused = true
        stopMusicLoop()
    }

    fun onAppResume() {
        isPaused = false
        if (musicEnabled && musicVolume > 0.001f && currentTrack != MusicTrack.NONE && musicJob == null) {
            startMusicLoop()
        }
    }

    fun release() {
        stopMusic()
    }

    // =========================================================================
    // EFECTOS DE SONIDO (SFX)
    // =========================================================================

    fun playFootstep(running: Boolean) {
        if (!sfxEnabled || isPaused || sfxVolume <= 0.01f) return
        val now = System.currentTimeMillis()
        val interval = if (running) 260L else 390L
        if (now - lastStepTimeMs < interval) return
        lastStepTimeMs = now

        val pitch = 115.0 + Random.nextDouble(-14.0, 14.0)
        playToneBuffer(durationSec = 0.065, baseVolume = 0.18f * sfxVolume) { t ->
            val env = exp(-t * 48.0)
            (sin(2.0 * PI * pitch * t) + 0.35 * sin(2.0 * PI * pitch * 0.5 * t)) * env
        }
    }

    fun playDoorOpen() {
        if (!sfxEnabled || isPaused || sfxVolume <= 0.01f) return
        // Deslizamiento suave hidráulico de puerta automática tech + tono de bienvenida
        playToneBuffer(durationSec = 0.28, baseVolume = 0.22f * sfxVolume) { t ->
            val freq = 180.0 + 260.0 * (t / 0.28)
            val env = sin(PI * (t / 0.28)) * exp(-t * 3.0)
            (sin(2.0 * PI * freq * t) + 0.25 * sin(2.0 * PI * 520.0 * t)) * env
        }
    }

    fun playJump() {
        if (!sfxEnabled || isPaused || sfxVolume <= 0.01f) return
        playToneBuffer(durationSec = 0.16, baseVolume = 0.24f * sfxVolume) { t ->
            val freq = 240.0 + 420.0 * (t / 0.16)
            val env = exp(-t * 14.0)
            sin(2.0 * PI * freq * t) * env
        }
    }

    fun playInteract() {
        if (!sfxEnabled || isPaused || sfxVolume <= 0.01f) return
        playNotesSequence(
            freqs = listOf(523.25, 783.99),
            noteDurationSec = 0.09,
            baseVolume = 0.26f * sfxVolume
        )
    }

    fun playUiClick() {
        if (!sfxEnabled || isPaused || sfxVolume <= 0.01f) return
        playToneBuffer(durationSec = 0.045, baseVolume = 0.18f * sfxVolume) { t ->
            val env = exp(-t * 55.0)
            sin(2.0 * PI * 660.0 * t) * env
        }
    }

    fun playMissionStart() {
        if (!sfxEnabled || isPaused || sfxVolume <= 0.01f) return
        playNotesSequence(
            freqs = listOf(440.0, 554.37, 659.25),
            noteDurationSec = 0.10,
            baseVolume = 0.28f * sfxVolume
        )
    }

    fun playCorrect() {
        if (!sfxEnabled || isPaused || sfxVolume <= 0.01f) return
        playNotesSequence(
            freqs = listOf(523.25, 659.25, 783.99),
            noteDurationSec = 0.10,
            baseVolume = 0.30f * sfxVolume
        )
    }

    fun playIncorrect() {
        if (!sfxEnabled || isPaused || sfxVolume <= 0.01f) return
        playNotesSequence(
            freqs = listOf(260.0, 210.0),
            noteDurationSec = 0.14,
            baseVolume = 0.28f * sfxVolume
        )
    }

    fun playMissionComplete() {
        if (!sfxEnabled || isPaused || sfxVolume <= 0.01f) return
        playNotesSequence(
            freqs = listOf(523.25, 659.25, 783.99, 1046.50),
            noteDurationSec = 0.12,
            baseVolume = 0.32f * sfxVolume
        )
    }

    fun playStarEarned() {
        if (!sfxEnabled || isPaused || sfxVolume <= 0.01f) return
        playNotesSequence(
            freqs = listOf(880.0, 1174.66, 1318.51),
            noteDurationSec = 0.09,
            baseVolume = 0.26f * sfxVolume
        )
    }

    fun playGameVictorySfx() {
        if (!sfxEnabled || isPaused || sfxVolume <= 0.01f) return
        playNotesSequence(
            freqs = listOf(523.25, 659.25, 783.99, 1046.50, 1318.51),
            noteDurationSec = 0.13,
            baseVolume = 0.34f * sfxVolume
        )
    }

    // =========================================================================
    // SÍNTESIS PCM INTERNA
    // =========================================================================

    private fun startMusicLoop() {
        musicJob?.cancel()
        musicJob = scope.launch {
            val bufferSamples = sampleRate / 4 // 0.25s chunks para ajuste de volumen ágil
            val minBufBytes = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(bufferSamples * 2)

            val track = AudioTrack.Builder()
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
                .setBufferSizeInBytes(minBufBytes)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            musicTrack = track
            try {
                track.play()
                val pcm = ShortArray(bufferSamples)
                var globalSample = 0L

                val officeChords = arrayOf(
                    doubleArrayOf(261.63, 329.63, 392.00, 587.33),
                    doubleArrayOf(220.00, 261.63, 329.63, 392.00),
                    doubleArrayOf(174.61, 220.00, 261.63, 329.63),
                    doubleArrayOf(196.00, 246.94, 293.66, 329.63)
                )
                val menuMelody = doubleArrayOf(293.66, 369.99, 440.00, 587.33, 440.00, 369.99)
                val missionPulse = doubleArrayOf(329.63, 392.00, 493.88, 659.25)
                val victoryMelody = doubleArrayOf(
                    523.25, 659.25, 783.99, 1046.50,
                    783.99, 880.00, 987.77, 1046.50
                )

                while (isActive && musicEnabled && !isPaused && currentTrack != MusicTrack.NONE) {
                    val activeTrack = currentTrack
                    val vol = musicVolume
                    for (i in 0 until bufferSamples) {
                        val t = (globalSample + i).toDouble() / sampleRate
                        val rawSample = when (activeTrack) {
                            MusicTrack.VICTORY -> {
                                val step = ((t / 0.32).toInt()) % victoryMelody.size
                                val stepT = t % 0.32
                                val noteFreq = victoryMelody[step]
                                val env = exp(-stepT * 4.5)
                                val bass = sin(2.0 * PI * 130.81 * t) * 0.25
                                val lead = (sin(2.0 * PI * noteFreq * t) + 0.3 * sin(2.0 * PI * noteFreq * 2.0 * t)) * env * 0.45
                                (bass + lead) * 0.26
                            }
                            MusicTrack.MISSION_ACTIVE -> {
                                val step = ((t / 0.28).toInt()) % missionPulse.size
                                val stepT = t % 0.28
                                val noteFreq = missionPulse[step]
                                val arp = sin(2.0 * PI * noteFreq * t) * exp(-stepT * 6.5) * 0.38
                                val bass = sin(2.0 * PI * 110.0 * t) * 0.22
                                (arp + bass) * 0.22
                            }
                            MusicTrack.MENU -> {
                                val step = ((t / 0.45).toInt()) % menuMelody.size
                                val stepT = t % 0.45
                                val note = menuMelody[step]
                                val chime = sin(2.0 * PI * note * t) * exp(-stepT * 5.0) * 0.42
                                val pad = sin(2.0 * PI * 146.83 * t) * 0.20
                                (chime + pad) * 0.22
                            }
                            MusicTrack.OFFICE_EXPLORE -> {
                                val chordIdx = ((t / 3.2).toInt()) % officeChords.size
                                val chordT = t % 3.2
                                val chord = officeChords[chordIdx]
                                val padEnv = sin(PI * (chordT / 3.2)).coerceAtLeast(0.15)
                                var pad = 0.0
                                for (f in chord) {
                                    pad += sin(2.0 * PI * (f * 0.5) * t)
                                }
                                pad /= chord.size
                                val arpIdx = ((t / 0.4).toInt()) % chord.size
                                val arpT = t % 0.4
                                val arp = sin(2.0 * PI * chord[arpIdx] * t) * exp(-arpT * 7.5) * 0.40
                                (pad * padEnv * 0.55 + arp) * 0.20
                            }
                            MusicTrack.NONE -> 0.0
                        }
                        val scaled = (rawSample * vol).coerceIn(-0.95, 0.95)
                        pcm[i] = (scaled * Short.MAX_VALUE).toInt().toShort()
                    }
                    globalSample += bufferSamples
                    track.write(pcm, 0, pcm.size)
                }
            } catch (_: Throwable) {
            } finally {
                try {
                    track.pause()
                    track.flush()
                    track.release()
                } catch (_: Throwable) {
                }
                if (musicTrack === track) musicTrack = null
            }
        }
    }

    private fun stopMusicLoop() {
        musicJob?.cancel()
        musicJob = null
    }

    private fun playToneBuffer(
        durationSec: Double,
        baseVolume: Float,
        generator: (Double) -> Double
    ) {
        scope.launch {
            val count = (sampleRate * durationSec).toInt().coerceAtLeast(64)
            val pcm = ShortArray(count)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val s = (generator(t) * baseVolume).coerceIn(-0.95, 0.95)
                pcm[i] = (s * Short.MAX_VALUE).toInt().toShort()
            }
            writeStaticPcm(pcm)
        }
    }

    private fun playNotesSequence(
        freqs: List<Double>,
        noteDurationSec: Double,
        baseVolume: Float
    ) {
        scope.launch {
            val perNote = (sampleRate * noteDurationSec).toInt()
            val pcm = ShortArray(perNote * freqs.size)
            freqs.forEachIndexed { idx, freq ->
                val offset = idx * perNote
                for (i in 0 until perNote) {
                    val t = i.toDouble() / sampleRate
                    val env = exp(-t * 10.0)
                    val s = (sin(2.0 * PI * freq * t) + 0.25 * sin(2.0 * PI * freq * 2.0 * t)) * env * baseVolume
                    pcm[offset + i] = (s.coerceIn(-0.95, 0.95) * Short.MAX_VALUE).toInt().toShort()
                }
            }
            writeStaticPcm(pcm)
        }
    }

    private suspend fun writeStaticPcm(pcm: ShortArray) {
        val track = AudioTrack.Builder()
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
            .setBufferSizeInBytes(pcm.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        try {
            track.write(pcm, 0, pcm.size)
            track.play()
            delay((pcm.size * 1000L) / sampleRate + 60L)
        } catch (_: Throwable) {
        } finally {
            try {
                track.stop()
                track.release()
            } catch (_: Throwable) {
            }
        }
    }
}
