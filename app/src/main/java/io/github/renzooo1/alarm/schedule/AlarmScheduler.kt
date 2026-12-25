package io.github.renzooo1.alarm.schedule

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import io.github.renzooo1.alarm.MainActivity
import io.github.renzooo1.alarm.data.Alarm
import io.github.renzooo1.alarm.data.nextRing
import java.time.ZonedDateTime

interface Scheduler {
    fun schedule(alarm: Alarm)
    fun cancel(id: Int)
}

class AlarmScheduler(private val context: Context) : Scheduler {
    private val manager = context.getSystemService(AlarmManager::class.java)

    override fun schedule(alarm: Alarm) {
        // Android 12 lets the user take this permission away; scheduling would then crash
        if (!manager.canScheduleExactAlarms()) return
        val at = alarm.nextRing(ZonedDateTime.now()).toInstant().toEpochMilli()
        val open = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE,
        )
        // setAlarmClock instead of setExact: only this one is never delayed in sleep mode
        manager.setAlarmClock(AlarmManager.AlarmClockInfo(at, open), ringIntent(alarm.id))
    }

    override fun cancel(id: Int) = manager.cancel(ringIntent(id))

    private fun ringIntent(id: Int): PendingIntent = PendingIntent.getBroadcast(
        context,
        id,
        AlarmReceiver.intent(context, id),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
}
