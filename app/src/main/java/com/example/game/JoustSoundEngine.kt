package com.example.game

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
import kotlin.random.Random

/**
 * Pure Kotlin procedural PCM medieval SFX engine (zero bundled binary audio required).
 */
class JoustSoundEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sampleRate = 22050
    @Volatile var enabled: Boolean = true
    @Volatile var ambientEnabled: Boolean = false
        private set
    private var ambientJob: Job? = null
    private var ambientTrack: AudioTrack? = null

    fun playFanfare() {
        if (!enabled) return
        // Warm brass C5 - G5 - C6 horn triad
        playSequence(
            listOf(
                ToneSpec(392.0, 140, 0.28f, brass = true),
                ToneSpec(523.25, 160, 0.30f, brass = true),
                ToneSpec(659.25, 320, 0.34f, brass = true),
            )
        )
    }

    fun playVictoryFanfare() {
        if (!enabled) return
        playSequence(
            listOf(
                ToneSpec(392.0, 120, 0.28f, brass = true),
                ToneSpec(523.25, 120, 0.30f, brass = true),
                ToneSpec(659.25, 120, 0.30f, brass = true),
                ToneSpec(783.99, 420, 0.38f, brass = true),
            )
        )
    }

    fun playCardSnap() {
        if (!enabled) return
        playNoiseBurst(durationMs = 55, gain = 0.25f, decay = 9.0, lowPassAlpha = 0.45f)
    }

    fun playDiceRoll() {
        if (!enabled) return
        scope.launch {
            repeat(3) { idx ->
                val pitch = 680.0 + idx * 140.0
                playPcm(synthTone(pitch, 32, 0.22f, brass = false, decay = 11.0))
                Thread.sleep(36)
            }
        }
    }

    fun playHoofbeat() {
        if (!enabled) return
        scope.launch {
            playPcm(synthTone(165.0, 48, 0.32f, brass = false, decay = 10.0))
            Thread.sleep(95)
            playPcm(synthTone(195.0, 44, 0.26f, brass = false, decay = 11.0))
        }
    }

    fun playLanceBreak() {
        if (!enabled) return
        scope.launch {
            val crack = synthNoise(150, 0.50f, decay = 6.5, lowPassAlpha = 0.65f)
            val thud = synthTone(110.0, 150, 0.42f, brass = false, decay = 5.5)
            val mix = ShortArray(crack.size) { i ->
                (crack[i] + thud.getOrElse(i) { 0 }).coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            playPcm(mix)
        }
    }

    fun playShieldClang() {
        if (!enabled) return
        scope.launch {
            val a = synthTone(880.0, 220, 0.25f, brass = false, decay = 4.5)
            val b = synthTone(1318.0, 220, 0.18f, brass = false, decay = 5.2)
            val mix = ShortArray(a.size) { i ->
                (a[i] + b[i]).coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            playPcm(mix)
        }
    }

    fun playHeavyImpact() {
        if (!enabled) return
        scope.launch {
            val sub = synthTone(88.0, 240, 0.50f, brass = false, decay = 4.0)
            val crunch = synthNoise(120, 0.35f, decay = 6.0, lowPassAlpha = 0.3f)
            val mix = ShortArray(sub.size) { i ->
                (sub[i] + crunch.getOrElse(i) { 0 }).coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            playPcm(mix)
        }
    }

    fun playCrowdCheer() {
        if (!enabled) return
        playNoiseBurst(durationMs = 520, gain = 0.28f, decay = 2.0, lowPassAlpha = 0.14f)
    }

    fun playCrowdGasp() {
        if (!enabled) return
        playSequence(
            listOf(
                ToneSpec(260.0, 120, 0.26f, brass = true),
                ToneSpec(207.0, 220, 0.24f, brass = true),
            )
        )
    }

    fun playBowRelease() {
        if (!enabled) return
        scope.launch {
            val twang = synthTone(210.0, 95, 0.26f, brass = true, decay = 8.5)
            val whoosh = synthNoise(110, 0.18f, decay = 6.0, lowPassAlpha = 0.55f)
            val mix = ShortArray(maxOf(twang.size, whoosh.size)) { i ->
                (twang.getOrElse(i) { 0 } + whoosh.getOrElse(i) { 0 })
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            playPcm(mix)
        }
    }

    fun playArrowHit(bullseye: Boolean) {
        if (!enabled) return
        scope.launch {
            val thwack = synthNoise(65, 0.42f, decay = 9.0, lowPassAlpha = 0.48f)
            val thud = synthTone(if (bullseye) 520.0 else 145.0, if (bullseye) 180 else 75, 0.30f, brass = bullseye, decay = 6.0)
            val mix = ShortArray(maxOf(thwack.size, thud.size)) { i ->
                (thwack.getOrElse(i) { 0 } + thud.getOrElse(i) { 0 })
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            playPcm(mix)
        }
    }

    fun playSwordClash() {
        if (!enabled) return
        scope.launch {
            val ring1 = synthTone(1480.0, 160, 0.22f, brass = false, decay = 6.5)
            val ring2 = synthTone(2120.0, 140, 0.15f, brass = false, decay = 7.5)
            val scrape = synthNoise(95, 0.28f, decay = 7.5, lowPassAlpha = 0.72f)
            val len = maxOf(ring1.size, maxOf(ring2.size, scrape.size))
            val mix = ShortArray(len) { i ->
                (ring1.getOrElse(i) { 0 } + ring2.getOrElse(i) { 0 } + scrape.getOrElse(i) { 0 })
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            playPcm(mix)
        }
    }

    fun playBadgeUnlock() {
        if (!enabled) return
        // Shimmering medieval harp-brass ascending honor chime
        playSequence(
            listOf(
                ToneSpec(523.25, 110, 0.24f, brass = false),
                ToneSpec(659.25, 110, 0.26f, brass = false),
                ToneSpec(783.99, 130, 0.28f, brass = true),
                ToneSpec(1046.50, 340, 0.30f, brass = true),
            )
        )
    }

    fun playRoyalFavorChime() {
        if (!enabled) return
        playSequence(
            listOf(
                ToneSpec(440.0, 95, 0.26f, brass = true),
                ToneSpec(554.37, 95, 0.28f, brass = true),
                ToneSpec(659.25, 120, 0.30f, brass = true),
                ToneSpec(880.0, 340, 0.34f, brass = true),
            )
        )
    }

    fun setAmbientEnabled(on: Boolean) {
        if (ambientEnabled == on) return
        ambientEnabled = on
        if (on) startAmbientLoop() else stopAmbientLoop()
    }

    fun stopAmbientLoop() {
        ambientEnabled = false
        ambientJob?.cancel()
        ambientJob = null
        try {
            ambientTrack?.stop()
            ambientTrack?.release()
        } catch (_: Exception) {
        }
        ambientTrack = null
    }

    private fun startAmbientLoop() {
        if (ambientJob?.isActive == true) return
        ambientJob = scope.launch {
            try {
                // Build a seamless 2.4-second tourney breeze + subtle kettle-drum drone loop
                val durationSec = 2.4
                val count = (sampleRate * durationSec).toInt()
                val loop = ShortArray(count)
                var lp = 0f
                val rng = Random(42)
                for (i in 0 until count) {
                    val t = i.toDouble() / sampleRate
                    val raw = rng.nextFloat() * 2f - 1f
                    lp += 0.045f * (raw - lp)
                    val swell = 0.65f + 0.35f * sin(2.0 * PI * (t / durationSec)).toFloat()
                    // Gentle warm crowd murmur
                    val crowd = lp * 0.22f * swell
                    // Very soft distant low festival drum heartbeat every 1.2s
                    val beatT = t % 1.2
                    val drum = if (beatT < 0.26) {
                        sin(2.0 * PI * 72.0 * beatT) * exp(-14.0 * beatT) * 0.065
                    } else 0.0
                    // Whisper of warm open fifth drone
                    val drone = (sin(2.0 * PI * 146.83 * t) * 0.012 + sin(2.0 * PI * 220.0 * t) * 0.008) * swell
                    val sample = ((crowd + drum + drone) * Short.MAX_VALUE).toInt()
                    loop[i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                )
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setSampleRate(sampleRate)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(maxOf(minBuf, loop.size * 2))
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
                ambientTrack = track
                track.play()
                while (isActive && ambientEnabled) {
                    track.write(loop, 0, loop.size)
                }
            } catch (_: Exception) {
                // Ignore cleanly on headless/unsupported devices
            } finally {
                try {
                    ambientTrack?.stop()
                    ambientTrack?.release()
                } catch (_: Exception) {
                }
                ambientTrack = null
            }
        }
    }

    private data class ToneSpec(val freq: Double, val durationMs: Int, val gain: Float, val brass: Boolean)

    private fun playSequence(specs: List<ToneSpec>) {
        scope.launch {
            val chunks = specs.map { synthTone(it.freq, it.durationMs, it.gain, it.brass, decay = 3.2) }
            val total = chunks.sumOf { it.size }
            val out = ShortArray(total)
            var offset = 0
            chunks.forEach { c ->
                c.copyInto(out, offset)
                offset += c.size
            }
            playPcm(out)
        }
    }

    private fun playNoiseBurst(durationMs: Int, gain: Float, decay: Double, lowPassAlpha: Float) {
        scope.launch {
            playPcm(synthNoise(durationMs, gain, decay, lowPassAlpha))
        }
    }

    private fun synthTone(freq: Double, durationMs: Int, gain: Float, brass: Boolean, decay: Double): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / count.toDouble()
            val env = (if (t < 0.06) t / 0.06 else exp(-decay * (t - 0.06))).toFloat()
            val phase = 2.0 * PI * freq * i / sampleRate
            val wave = if (brass) {
                (sin(phase) * 0.65 + sin(phase * 2.0) * 0.25 + sin(phase * 3.0) * 0.10)
            } else {
                sin(phase)
            }
            val sample = (wave * env * gain * Short.MAX_VALUE).toInt()
            out[i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun synthNoise(durationMs: Int, gain: Float, decay: Double, lowPassAlpha: Float): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        var last = 0f
        for (i in 0 until count) {
            val t = i.toDouble() / count.toDouble()
            val env = (if (t < 0.05) t / 0.05 else exp(-decay * (t - 0.05))).toFloat()
            val raw = (Random.nextFloat() * 2f - 1f)
            last += lowPassAlpha * (raw - last)
            val sample = (last * env * gain * Short.MAX_VALUE).toInt()
            out[i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun playPcm(samples: ShortArray) {
        try {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            )
            val bufBytes = maxOf(minBuf, samples.size * 2)
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setSampleRate(sampleRate)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bufBytes)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(samples, 0, samples.size)
            track.play()
            val sleepMs = (samples.size * 1000L) / sampleRate + 60L
            Thread.sleep(sleepMs)
            track.release()
        } catch (_: Exception) {
            // Silently ignore if audio device is unavailable (e.g., headless tests)
        }
    }
}
