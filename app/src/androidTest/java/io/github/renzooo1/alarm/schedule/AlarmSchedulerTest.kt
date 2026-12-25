package io.github.renzooo1.alarm.schedule

import android.app.AlarmManager
import androidx.test.platform.app.InstrumentationRegistry
import io.github.renzooo1.alarm.data.Alarm
import io.github.renzooo1.alarm.data.nextRing
import java.time.ZonedDateTime
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class AlarmSchedulerTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val manager = context.getSystemService(AlarmManager::class.java)
    private val scheduler = AlarmScheduler(context)
    private val alarm = Alarm(id = 900)

    private val nextAlarm: Long? get() = manager.nextAlarmClock?.triggerTime

    @After
    fun cleanUp() = scheduler.cancel(alarm.id)

    @Test
    fun androidKnowsTheNextAlarm() {
        val expected = alarm.nextRing(ZonedDateTime.now()).toInstant().toEpochMilli()
        scheduler.schedule(alarm)
        assertEquals(expected, nextAlarm)
        scheduler.cancel(alarm.id)
        assertNotEquals(expected, nextAlarm)
    }
}
