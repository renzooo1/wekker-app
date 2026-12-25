package io.github.renzooo1.alarm.schedule

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import io.github.renzooo1.alarm.AlarmApp
import io.github.renzooo1.alarm.ring.RingService

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val (action, id) = intent.action?.split(SEPARATOR) ?: return
        val app = context.applicationContext as AlarmApp
        runAsync {
            val ringing = when (action) {
                SNOOZE -> app.alarms.onSnoozeOver(id.toInt())
                else -> app.alarms.onRing(id.toInt())
            }
            ringing?.let { RingService.start(app, it) }
        }
    }

    companion object {
        private const val RING = "ring"
        private const val SNOOZE = "snooze"
        private const val SEPARATOR = ":"

        fun intent(context: Context, id: Int): Intent = create(context, RING, id)

        fun snoozeIntent(context: Context, id: Int): Intent = create(context, SNOOZE, id)

        // In the action, because Android ignores extras when it decides if two intents are the same
        private fun create(context: Context, action: String, id: Int) =
            Intent(context, AlarmReceiver::class.java).setAction(action + SEPARATOR + id)
    }
}
