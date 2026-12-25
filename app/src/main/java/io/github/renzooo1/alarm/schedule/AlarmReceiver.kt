package io.github.renzooo1.alarm.schedule

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import io.github.renzooo1.alarm.AlarmApp
import io.github.renzooo1.alarm.ring.RingService

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra(EXTRA_ID, 0)
        val app = context.applicationContext as AlarmApp
        runAsync { app.alarms.onRing(id)?.let { RingService.start(app, it) } }
    }

    companion object {
        private const val EXTRA_ID = "alarm_id"

        fun intent(context: Context, id: Int): Intent =
            Intent(context, AlarmReceiver::class.java).putExtra(EXTRA_ID, id)
    }
}
