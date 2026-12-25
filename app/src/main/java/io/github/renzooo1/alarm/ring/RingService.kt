package io.github.renzooo1.alarm.ring

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import io.github.renzooo1.alarm.R
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

// A foreground service, because Android can kill anything else while it rings
class RingService : Service() {
    private lateinit var ringer: Ringer
    private val scope = MainScope()

    override fun onCreate() {
        super.onCreate()
        ringer = Ringer(this)
        scope.launch { softenOnTap(taps, ringer::setSoft) }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Read from the intent, so the right alarm is still known if Android restarts the service
        _ringing.value = intent?.getStringExtra(EXTRA_RINGING)?.let { Json.decodeFromString<Ringing>(it) }
        startForeground(NOTIFICATION_ID, notification())
        ringer.start()
        return START_REDELIVER_INTENT
    }

    override fun onDestroy() {
        scope.cancel()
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
        val screen = PendingIntent.getActivity(
            this, 0, Intent(this, RingActivity::class.java), PendingIntent.FLAG_IMMUTABLE,
        )
        return Notification.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_alarm)
            .setContentTitle(getString(R.string.ringing_title))
            .setCategory(Notification.CATEGORY_ALARM)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setContentIntent(screen)
            // Opens over the lock screen; when the phone is in use Android shows the notification
            .setFullScreenIntent(screen, true)
            .build()
    }

    companion object {
        private const val CHANNEL = "ringing"
        private const val NOTIFICATION_ID = 1
        private const val EXTRA_RINGING = "ringing"

        private val _ringing = MutableStateFlow<Ringing?>(null)
        val ringing: StateFlow<Ringing?> = _ringing.asStateFlow()

        private val taps = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

        fun onGameTap() {
            taps.tryEmit(Unit)
        }

        fun start(context: Context, ringing: Ringing) {
            val intent = Intent(context, RingService::class.java)
                .putExtra(EXTRA_RINGING, Json.encodeToString(ringing))
            context.startForegroundService(intent)
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, RingService::class.java))
        }
    }
}
