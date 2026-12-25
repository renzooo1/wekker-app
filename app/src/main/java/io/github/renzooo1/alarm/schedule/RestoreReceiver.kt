package io.github.renzooo1.alarm.schedule

import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import io.github.renzooo1.alarm.AlarmApp

class RestoreReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // This receiver is open to other apps, so only react to what Android itself sends
        if (intent.action !in actions) return
        val app = context.applicationContext as AlarmApp
        runAsync { app.alarms.restore() }
    }

    companion object {
        private val actions = setOf(
            // Not BOOT_COMPLETED: that one waits until the phone is unlocked
            Intent.ACTION_LOCKED_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
            AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED,
        )
    }
}
