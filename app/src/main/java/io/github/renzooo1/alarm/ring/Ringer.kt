package io.github.renzooo1.alarm.ring

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.VibratorManager
import io.github.renzooo1.alarm.R

class Ringer(private val context: Context) {
    // The alarm stream instead of media, so the alarm also sounds in silent mode
    private val attributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ALARM)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()
    private val vibrator = context.getSystemService(VibratorManager::class.java).defaultVibrator
    private var player: MediaPlayer? = null

    fun start() {
        if (player != null) return
        player = MediaPlayer().apply {
            setAudioAttributes(attributes)
            // Without this the sound stops when the phone falls asleep
            setWakeMode(context, PowerManager.PARTIAL_WAKE_LOCK)
            context.resources.openRawResourceFd(R.raw.sunrise).use {
                setDataSource(it.fileDescriptor, it.startOffset, it.length)
            }
            isLooping = true
            prepare()
            start()
        }
        vibrate()
    }

    fun setSoft(soft: Boolean) {
        val volume = if (soft) SOFT_VOLUME else 1f
        player?.setVolume(volume, volume) ?: return
        // A shaking phone makes a game of timing unfair
        if (soft) vibrator.cancel() else vibrate()
    }

    @Suppress("DEPRECATION") // Its replacement does not exist on Android 12
    private fun vibrate() =
        vibrator.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 600, 900), 0), attributes)

    fun stop() {
        player?.release()
        player = null
        vibrator.cancel()
    }

    private companion object {
        const val SOFT_VOLUME = 0.2f
    }
}
