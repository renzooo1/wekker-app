package io.github.renzooo1.alarm.schedule

import androidx.datastore.core.DataStoreFactory
import io.github.renzooo1.alarm.data.Alarm
import io.github.renzooo1.alarm.data.AlarmStore
import io.github.renzooo1.alarm.data.SavedAlarmsSerializer
import java.io.File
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
    private val scheduler = object : Scheduler {
        override fun schedule(alarm: Alarm) { scheduled += alarm.id }
        override fun cancel(id: Int) { scheduled -= id }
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
        assertEquals(alarm, alarms.onRing(alarm.id))
        assertEquals(setOf(alarm.id), scheduled)
    }

    @Test
    fun oneTimeAlarmTurnsItselfOff() = runBlocking {
        val alarm = alarms.save(Alarm(days = emptySet()))
        assertEquals(alarm, alarms.onRing(alarm.id))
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
}
