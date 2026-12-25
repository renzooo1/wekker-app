package io.github.renzooo1.alarm.schedule

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import io.github.renzooo1.alarm.MainActivity
import io.github.renzooo1.alarm.data.Alarm
import io.github.renzooo1.alarm.data.nextRing
import java.time.Instant
import java.time.ZonedDateTime

interface Scheduler {
    fun schedule(alarm: Alarm)
    fun cancel(id: Int)
    fun scheduleSnooze(id: Int, until: Instant)
    fun cancelSnooze(id: Int)
}

class AlarmScheduler(private val context: Context) : Scheduler {
    private val manager = context.getSystemService(AlarmManager::class.java)

    override fun schedule(alarm: Alarm) =
        ringAt(alarm.nextRing(ZonedDateTime.now()).toInstant(), AlarmReceiver.intent(context, alarm.id))

    override fun cancel(id: Int) = manager.cancel(pending(AlarmReceiver.intent(context, id)))

    override fun scheduleSnooze(id: Int, until: Instant) = ringAt(until, AlarmReceiver.snoozeIntent(context, id))

    override fun cancelSnooze(id: Int) = manager.cancel(pending(AlarmReceiver.snoozeIntent(context, id)))

    private fun ringAt(time: Instant, intent: Intent) {
        // Android 12 lets the user take this permission away; scheduling would then crash
        if (!manager.canScheduleExactAlarms()) return
        val open = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE,
        )
        // setAlarmClock instead of setExact: only this one is never delayed in sleep mode
        manager.setAlarmClock(AlarmManager.AlarmClockInfo(time.toEpochMilli(), open), pending(intent))
    }

    private fun pending(intent: Intent): PendingIntent = PendingIntent.getBroadcast(
        context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
}
