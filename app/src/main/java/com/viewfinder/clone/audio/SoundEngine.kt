package com.viewfinder.clone.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundEngine {
    private val sampleRate = 22050
    private val pool = Executors.newSingleThreadExecutor()

    fun playSnapChime() = playTone(listOf(523.25, 659.25, 783.99), 0.28f, 0.24f)
    fun playShutter() = playNoiseBurst(0.11f, 0.35f)
    fun playRewind() = playSweep(780.0, 220.0, 0.28f, 0.22f)
    fun playTeleport() = playSweep(220.0, 880.0, 0.36f, 0.25f)
    fun playCatPurr() = playTone(listOf(190.0, 230.0), 0.22f, 0.16f)
    fun playBatteryHum() = playTone(listOf(330.0, 495.0), 0.32f, 0.22f)
    fun playClick() = playTone(listOf(420.0), 0.06f, 0.18f)

    private fun playTone(freqs: List<Double>, durationSec: Float, volume: Float) {
        pool.execute {
            val total = (sampleRate * durationSec).toInt()
            val pcm = ShortArray(total)
            for (i in 0 until total) {
                val t = i.toDouble() / sampleRate
                val env = exp(-t * 6.0 / durationSec)
                var s = 0.0
                for (f in freqs) s += sin(2.0 * PI * f * t)
                s = (s / freqs.size) * env * volume
                pcm[i] = (s * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            writeTrack(pcm)
        }
    }

    private fun playSweep(fStart: Double, fEnd: Double, durationSec: Float, volume: Float) {
        pool.execute {
            val total = (sampleRate * durationSec).toInt()
            val pcm = ShortArray(total)
            var phase = 0.0
            for (i in 0 until total) {
                val p = i.toDouble() / total
                val f = fStart + (fEnd - fStart) * p
                phase += 2.0 * PI * f / sampleRate
                val env = (1.0 - p * 0.65)
                val s = sin(phase) * env * volume
                pcm[i] = (s * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            writeTrack(pcm)
        }
    }

    private fun playNoiseBurst(durationSec: Float, volume: Float) {
        pool.execute {
            val total = (sampleRate * durationSec).toInt()
            val pcm = ShortArray(total)
            for (i in 0 until total) {
                val env = exp(-i.toDouble() / (total * 0.35))
                val s = (Math.random() * 2.0 - 1.0) * env * volume
                pcm[i] = (s * Short.MAX_VALUE).toInt().toShort()
            }
            writeTrack(pcm)
        }
    }

    private fun writeTrack(pcm: ShortArray) {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val fmt = AudioFormat.Builder()
            .setSampleRate(sampleRate)
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .build()
        val track = AudioTrack.Builder()
            .setAudioAttributes(attrs)
            .setAudioFormat(fmt)
            .setBufferSizeInBytes(pcm.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        track.write(pcm, 0, pcm.size)
        track.play()
        try { Thread.sleep((pcm.size * 1000L / sampleRate) + 40L) } catch (_: InterruptedException) {}
        track.release()
    }

    fun release() = pool.shutdownNow()
}
