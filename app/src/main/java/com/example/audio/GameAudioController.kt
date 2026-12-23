package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import com.example.data.AnimalKind
import com.example.data.PositiveFeedback
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Lightweight, 100% offline audio controller combining built-in Android Text-to-Speech
 * with synthesized PCM chimes, silly animal tones, and a gentle looping music-box melody.
 */
class GameAudioController(context: Context) : TextToSpeech.OnInitListener {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22050
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var musicJob: Job? = null
    private var isForeground = true

    @Volatile var voiceEnabled: Boolean = true
    @Volatile var sfxEnabled: Boolean = true
    @Volatile var musicEnabled: Boolean = true
    @Volatile var speechRate: Float = 0.95f

    init {
        runCatching {
            tts = TextToSpeech(context.applicationContext, this)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            runCatching {
                tts?.language = Locale.US
                tts?.setSpeechRate(speechRate)
                tts?.setPitch(1.12f)
                ttsReady = true
            }
        }
    }

    fun applySettings(voice: Boolean, sfx: Boolean, music: Boolean, rate: Float) {
        voiceEnabled = voice
        sfxEnabled = sfx
        musicEnabled = music
        speechRate = rate.coerceIn(0.7f, 1.3f)
        runCatching { tts?.setSpeechRate(speechRate) }
        if (music && isForeground) {
            startMusic()
        } else {
            stopMusic()
        }
    }

    fun onResume() {
        isForeground = true
        if (musicEnabled) startMusic()
    }

    fun onPause() {
        isForeground = false
        stopMusic()
        runCatching { tts?.stop() }
    }

    fun release() {
        stopMusic()
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        ttsReady = false
        scope.cancel()
    }

    fun speak(text: String, flush: Boolean = true) {
        if (!voiceEnabled || !ttsReady) return
        runCatching {
            val queueMode = if (flush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            tts?.setSpeechRate(speechRate)
            tts?.speak(text, queueMode, null, "kids_${System.nanoTime()}")
        }
    }

    fun speakPraise() {
        val phrase = PositiveFeedback.praisePhrases[Random.nextInt(PositiveFeedback.praisePhrases.size)]
        speak(phrase)
    }

    fun speakRetry() {
        val phrase = PositiveFeedback.retryPhrases[Random.nextInt(PositiveFeedback.retryPhrases.size)]
        speak(phrase)
    }

    fun playPop() {
        if (!sfxEnabled) return
        playToneSequence(listOf(Tone(520f, 55, 0.20f), Tone(760f, 65, 0.14f)))
    }

    fun playCatchFruit(isGolden: Boolean = false) {
        if (!sfxEnabled) return
        if (isGolden) {
            playToneSequence(
                listOf(
                    Tone(659f, 70, 0.22f),
                    Tone(880f, 70, 0.22f),
                    Tone(1174f, 130, 0.25f)
                )
            )
        } else {
            playToneSequence(listOf(Tone(587f, 60, 0.19f), Tone(880f, 80, 0.17f)))
        }
    }

    fun playRottenBoop() {
        if (!sfxEnabled) return
        playToneSequence(listOf(Tone(260f, 110, 0.24f), Tone(175f, 150, 0.22f)))
    }

    fun playCorrectChime() {
        if (!sfxEnabled) return
        playToneSequence(
            listOf(
                Tone(523f, 80, 0.22f),
                Tone(659f, 80, 0.22f),
                Tone(784f, 100, 0.24f),
                Tone(1046f, 160, 0.25f)
            )
        )
    }

    fun playWrongBoop() {
        if (!sfxEnabled) return
        playToneSequence(listOf(Tone(310f, 120, 0.20f), Tone(250f, 150, 0.18f)))
    }

    fun playCardFlip() {
        if (!sfxEnabled) return
        playToneSequence(listOf(Tone(440f, 45, 0.14f), Tone(620f, 55, 0.14f)))
    }

    fun playWinFanfare() {
        if (!sfxEnabled) return
        playToneSequence(
            listOf(
                Tone(523f, 95, 0.24f),
                Tone(659f, 95, 0.24f),
                Tone(784f, 95, 0.24f),
                Tone(1046f, 220, 0.28f),
                Tone(784f, 90, 0.22f),
                Tone(1046f, 300, 0.30f)
            )
        )
    }

    fun playAnimalSound(animal: AnimalKind) {
        if (sfxEnabled) {
            val sequence = when (animal) {
                AnimalKind.CAT -> listOf(Tone(760f, 90, 0.20f), Tone(640f, 160, 0.20f))
                AnimalKind.DOG -> listOf(Tone(290f, 80, 0.26f), Tone(220f, 70, 0.20f), Tone(290f, 90, 0.24f))
                AnimalKind.COW -> listOf(Tone(190f, 260, 0.22f), Tone(170f, 220, 0.20f))
                AnimalKind.LION -> listOf(Tone(145f, 180, 0.28f), Tone(115f, 240, 0.24f))
                AnimalKind.DUCK -> listOf(Tone(520f, 85, 0.22f), Tone(470f, 95, 0.20f))
                AnimalKind.FROG -> listOf(Tone(220f, 80, 0.22f), Tone(310f, 90, 0.22f))
                AnimalKind.ELEPHANT -> listOf(Tone(240f, 120, 0.22f), Tone(480f, 240, 0.24f))
                AnimalKind.PIG -> listOf(Tone(340f, 70, 0.22f), Tone(270f, 70, 0.20f), Tone(360f, 80, 0.22f))
                AnimalKind.SHEEP -> listOf(Tone(430f, 110, 0.19f), Tone(410f, 90, 0.18f), Tone(430f, 110, 0.19f))
                AnimalKind.OWL -> listOf(Tone(392f, 180, 0.20f), Tone(0f, 80, 0f), Tone(330f, 220, 0.20f))
                AnimalKind.PANDA -> listOf(Tone(310f, 70, 0.18f), Tone(390f, 90, 0.18f))
                AnimalKind.MONKEY -> listOf(Tone(580f, 75, 0.21f), Tone(740f, 75, 0.21f), Tone(620f, 75, 0.21f))
            }
            playToneSequence(sequence)
        }
        speak(animal.soundWord, flush = true)
    }

    private fun startMusic() {
        if (musicJob?.isActive == true) return
        musicJob = scope.launch {
            // Soft cheerful pentatonic music-box melody (C5-E5-G5-A5)
            val melody = listOf(
                523.25f to 360L, 659.25f to 360L, 783.99f to 360L, 659.25f to 360L,
                880.00f to 360L, 783.99f to 360L, 659.25f to 360L, 587.33f to 360L,
                523.25f to 360L, 587.33f to 360L, 659.25f to 360L, 523.25f to 520L,
                0f to 320L
            )
            var index = 0
            while (isActive && musicEnabled && isForeground) {
                val (freq, durationMs) = melody[index % melody.size]
                if (freq > 0f) {
                    writePcmSync(listOf(Tone(freq, (durationMs * 0.85).toInt(), 0.045f)), isSoftMusic = true)
                } else {
                    delay(durationMs)
                }
                delay((durationMs * 0.15).toLong().coerceAtLeast(35L))
                index++
            }
        }
    }

    private fun stopMusic() {
        musicJob?.cancel()
        musicJob = null
    }

    private data class Tone(val freqHz: Float, val durationMs: Int, val volume: Float)

    private fun playToneSequence(tones: List<Tone>) {
        scope.launch {
            writePcmSync(tones, isSoftMusic = false)
        }
    }

    private fun writePcmSync(tones: List<Tone>, isSoftMusic: Boolean) {
        val totalSamples = tones.sumOf { (sampleRate * it.durationMs) / 1000 }
        if (totalSamples <= 0) return
        val buffer = ShortArray(totalSamples)
        var offset = 0
        for (tone in tones) {
            val count = (sampleRate * tone.durationMs) / 1000
            for (i in 0 until count) {
                if (tone.freqHz <= 0f) {
                    buffer[offset + i] = 0
                } else {
                    val t = i.toDouble() / sampleRate.toDouble()
                    val attack = (i.toDouble() / (sampleRate * 0.012)).coerceIn(0.0, 1.0)
                    val release = ((count - i).toDouble() / (sampleRate * (if (isSoftMusic) 0.16 else 0.04))).coerceIn(0.0, 1.0)
                    val env = attack * release
                    val wave = if (isSoftMusic) {
                        // Gentle music-box sine + tiny 2nd harmonic
                        0.82 * sin(2.0 * PI * tone.freqHz * t) + 0.18 * sin(4.0 * PI * tone.freqHz * t)
                    } else {
                        sin(2.0 * PI * tone.freqHz * t)
                    }
                    val sample = (wave * env * tone.volume * Short.MAX_VALUE).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    buffer[offset + i] = sample.toShort()
                }
            }
            offset += count
        }

        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(buffer.size * 2)

        runCatching {
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(if (isSoftMusic) AudioAttributes.CONTENT_TYPE_MUSIC else AudioAttributes.CONTENT_TYPE_SONIFICATION)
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
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(buffer, 0, buffer.size)
            track.play()
            val waitMs = tones.sumOf { it.durationMs }.toLong() + 40L
            Thread.sleep(waitMs)
            track.stop()
            track.release()
        }
    }
}
