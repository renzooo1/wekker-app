package io.github.renzooo1.alarm.ring

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import io.github.renzooo1.alarm.R
import io.github.renzooo1.alarm.data.Alarm
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// A foreground service, because Android can kill anything else while it rings
class RingService : Service() {
    private lateinit var ringer: Ringer

    override fun onCreate() {
        super.onCreate()
        ringer = Ringer(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NOTIFICATION_ID, notification())
        ringer.start()
        return START_REDELIVER_INTENT
    }

    override fun onDestroy() {
        ringer.stop()
        _ringing.value = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun notification(): Notification {
        val channel = NotificationChannel(CHANNEL, getString(R.string.ringing_channel), NotificationManager.IMPORTANCE_HIGH)
        // The service plays the sound itself; two sounds at once would clash
        channel.setSound(null, null)
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        return Notification.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_alarm)
            .setContentTitle(getString(R.string.ringing_title))
            .setCategory(Notification.CATEGORY_ALARM)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .build()
    }

    companion object {
        private const val CHANNEL = "ringing"
        private const val NOTIFICATION_ID = 1

        private val _ringing = MutableStateFlow<Alarm?>(null)
        val ringing: StateFlow<Alarm?> = _ringing.asStateFlow()

        fun start(context: Context, alarm: Alarm) {
            _ringing.value = alarm
            context.startForegroundService(Intent(context, RingService::class.java))
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, RingService::class.java))
        }
    }
}
