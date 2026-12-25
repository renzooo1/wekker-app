package io.github.renzooo1.alarm.schedule

import androidx.datastore.core.DataStoreFactory
import io.github.renzooo1.alarm.data.Alarm
import io.github.renzooo1.alarm.data.AlarmStore
import io.github.renzooo1.alarm.data.SavedAlarmsSerializer
import java.io.File
import java.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class AlarmsTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val scheduled = mutableSetOf<Int>()
    private val snoozed = mutableMapOf<Int, Instant>()
    private val now = Instant.parse("2026-12-28T06:00:00Z")
    private val scheduler = object : Scheduler {
        override fun schedule(alarm: Alarm) { scheduled += alarm.id }
        override fun cancel(id: Int) { scheduled -= id }
        override fun scheduleSnooze(id: Int, until: Instant) { snoozed[id] = until }
        override fun cancelSnooze(id: Int) { snoozed -= id }
    }
    private val alarms by lazy {
        Alarms(
            AlarmStore(DataStoreFactory.create(SavedAlarmsSerializer) { File(folder.root, "alarms.json") }),
            scheduler,
        )
    }

    @Test
    fun turningOffAndDeletingRemoveItFromTheSchedule() = runBlocking {
        val first = alarms.save(Alarm())
        val second = alarms.save(Alarm())
        assertEquals(setOf(first.id, second.id), scheduled)
        alarms.save(first.copy(enabled = false))
        alarms.delete(second.id)
        assertTrue(scheduled.isEmpty())
    }

    @Test
    fun repeatingAlarmIsScheduledAgain() = runBlocking {
        val alarm = alarms.save(Alarm())
        scheduled.clear()
        assertEquals(alarm, alarms.onRing(alarm.id)?.alarm)
        assertEquals(setOf(alarm.id), scheduled)
    }

    @Test
    fun oneTimeAlarmTurnsItselfOff() = runBlocking {
        val alarm = alarms.save(Alarm(days = emptySet()))
        assertEquals(alarm, alarms.onRing(alarm.id)?.alarm)
        assertTrue(scheduled.isEmpty())
        assertFalse(alarms.all.first().single().enabled)
    }

    @Test
    fun unknownAlarmDoesNotRing() = runBlocking {
        assertNull(alarms.onRing(99))
    }

    @Test
    fun restoreOnlySchedulesAlarmsThatAreOn() = runBlocking {
        val on = alarms.save(Alarm())
        alarms.save(Alarm(enabled = false))
        scheduled.clear()
        alarms.restore()
        assertEquals(setOf(on.id), scheduled)
    }

    @Test
    fun snoozesAreCountedUntilTheNextRing() = runBlocking {
        val alarm = alarms.save(Alarm(snoozeMinutes = 10))
        alarms.snooze(alarm, now)
        assertEquals(now.plusSeconds(600), snoozed[alarm.id])
        assertEquals(1, alarms.onSnoozeOver(alarm.id)?.snoozes)
        alarms.snooze(alarm, now)
        val second = alarms.onSnoozeOver(alarm.id)!!
        assertEquals(2, second.snoozes)
        assertFalse(second.canSnooze)
        assertTrue(alarms.onRing(alarm.id)!!.canSnooze)
    }

    @Test
    fun oneTimeAlarmCanBeSnoozed() = runBlocking {
        val alarm = alarms.save(Alarm(days = emptySet()))
        alarms.onRing(alarm.id)
        alarms.snooze(alarm, now)
        assertEquals(alarm.id, alarms.onSnoozeOver(alarm.id)?.alarm?.id)
    }

    @Test
    fun turningOffOrDeletingEndsTheSnooze() = runBlocking {
        val first = alarms.save(Alarm())
        val second = alarms.save(Alarm())
        listOf(first, second).forEach { alarms.snooze(it, now) }
        alarms.save(first.copy(enabled = false))
        alarms.delete(second.id)
        assertTrue(snoozed.isEmpty())
        assertNull(alarms.onSnoozeOver(first.id))
    }

    @Test
    fun snoozeSurvivesARestart() = runBlocking {
        val alarm = alarms.save(Alarm(snoozeMinutes = 5))
        alarms.snooze(alarm, now)
        snoozed.clear()
        // The phone came back just after the snooze ended
        alarms.restore(now.plusSeconds(400))
        assertEquals(setOf(alarm.id), snoozed.keys)
        alarms.restore(now.plusSeconds(3 * 3600))
        assertTrue(snoozed.isEmpty())
    }
}
