package com.example.aapatmitra.data.cloud

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import kotlinx.coroutines.*
import kotlin.math.PI
import kotlin.math.sin

/**
 * Dedicated Emergency Siren & Haptic Vibration Engine for AapatMitra Driver Emergency Dispatch.
 * Plays realistic Ambulance dual-tone emergency siren sound (960Hz <-> 770Hz)
 * with a safety timeout (max 25s) and cleanly controlled non-locking vibration pulses.
 */
object EmergencySirenPlayer {

    private const val TAG = "EmergencySiren"
    private var sirenJob: Job? = null
    private var vibrationJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    @Volatile
    private var isSirenActive = false
    private var audioTrack: AudioTrack? = null

    fun startSiren(context: Context) {
        if (isSirenActive) return
        isSirenActive = true

        val appContext = context.applicationContext ?: context

        // Start controlled haptic vibration in coroutine with clean cancellation
        startControlledVibration(appContext)

        sirenJob?.cancel()
        sirenJob = scope.launch {
            try {
                // Safety Auto-Timeout: Automatically stop siren and vibration after 25 seconds if unattended
                val timeoutJob = launch {
                    delay(25_000L)
                    if (isSirenActive) {
                        Log.d(TAG, "Emergency siren reached 25s safety timeout, auto-stopping.")
                        stopSiren(appContext)
                    }
                }

                // Play authentic ambulance siren sound
                playAmbulanceSirenLoop()

                timeoutJob.cancel()
            } catch (e: Exception) {
                Log.e(TAG, "Error in siren engine: ${e.message}")
            }
        }
    }

    /**
     * Synthesizes and streams authentic ambulance siren tones.
     * Generates rich two-tone (Hi: 960 Hz, Lo: 770 Hz) siren audio with harmonics for realistic acoustic depth.
     */
    private suspend fun playAmbulanceSirenLoop() = withContext(Dispatchers.IO) {
        val sampleRate = 44100
        val toneDurationMs = 380 // 380ms per pitch for authentic ambulance cadence
        val numSamples = (sampleRate * (toneDurationMs / 1000.0)).toInt()

        val toneHigh = 960.0 // 960 Hz High tone
        val toneLow = 770.0  // 770 Hz Low tone

        // High tone buffer with fundamental + 2nd harmonic
        val highBuffer = ShortArray(numSamples) { i ->
            val t = i.toDouble() / sampleRate
            val fundamental = sin(2.0 * PI * toneHigh * t)
            val harmonic2 = 0.25 * sin(4.0 * PI * toneHigh * t)
            val envelope = when {
                i < 100 -> i / 100.0
                i > numSamples - 100 -> (numSamples - i) / 100.0
                else -> 1.0
            }
            ((fundamental + harmonic2) * 24000.0 * envelope).toInt().coerceIn(-32767, 32767).toShort()
        }

        // Low tone buffer
        val lowBuffer = ShortArray(numSamples) { i ->
            val t = i.toDouble() / sampleRate
            val fundamental = sin(2.0 * PI * toneLow * t)
            val harmonic2 = 0.25 * sin(4.0 * PI * toneLow * t)
            val envelope = when {
                i < 100 -> i / 100.0
                i > numSamples - 100 -> (numSamples - i) / 100.0
                else -> 1.0
            }
            ((fundamental + harmonic2) * 24000.0 * envelope).toInt().coerceIn(-32767, 32767).toShort()
        }

        val minBufferSize = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )

        try {
            val track = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                val audioAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                val audioFormat = AudioFormat.Builder()
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .build()
                AudioTrack(
                    audioAttributes,
                    audioFormat,
                    minBufferSize.coerceAtLeast(numSamples * 2),
                    AudioTrack.MODE_STREAM,
                    AudioManager.AUDIO_SESSION_ID_GENERATE
                )
            } else {
                @Suppress("DEPRECATION")
                AudioTrack(
                    AudioManager.STREAM_ALARM,
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    minBufferSize.coerceAtLeast(numSamples * 2),
                    AudioTrack.MODE_STREAM
                )
            }

            audioTrack = track
            track.play()

            while (isActive && isSirenActive) {
                // High tone (Hi)
                track.write(highBuffer, 0, highBuffer.size)
                delay(toneDurationMs.toLong())
                if (!isActive || !isSirenActive) break

                // Low tone (Lo)
                track.write(lowBuffer, 0, lowBuffer.size)
                delay(toneDurationMs.toLong())
            }
        } catch (e: Exception) {
            Log.w(TAG, "Ambulance AudioTrack note: ${e.message}")
        } finally {
            try {
                audioTrack?.stop()
                audioTrack?.release()
                audioTrack = null
            } catch (_: Exception) {}
        }
    }

    private fun startControlledVibration(context: Context) {
        vibrationJob?.cancel()
        vibrationJob = scope.launch {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }

            try {
                // Controlled, discrete emergency pulses (not system-infinite loop)
                while (isActive && isSirenActive) {
                    if (vibrator != null && vibrator.hasVibrator()) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            val effect = VibrationEffect.createOneShot(450, VibrationEffect.DEFAULT_AMPLITUDE)
                            vibrator.vibrate(effect)
                        } else {
                            @Suppress("DEPRECATION")
                            vibrator.vibrate(450)
                        }
                    }
                    delay(800) // Pause between pulses
                }
            } catch (e: Exception) {
                Log.w(TAG, "Vibrator exception: ${e.message}")
            } finally {
                try {
                    vibrator?.cancel()
                } catch (_: Exception) {}
            }
        }
    }

    fun stopSiren(context: Context) {
        isSirenActive = false
        sirenJob?.cancel()
        sirenJob = null
        vibrationJob?.cancel()
        vibrationJob = null

        try {
            audioTrack?.stop()
            audioTrack?.release()
            audioTrack = null
        } catch (_: Exception) {}

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator?.cancel()
            } else {
                @Suppress("DEPRECATION")
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                vibrator?.cancel()
            }
        } catch (_: Exception) {}
    }
}
