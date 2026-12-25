package io.github.renzooo1.alarm.data

import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import java.io.File
import java.time.DayOfWeek
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class AlarmStoreTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val file by lazy { File(folder.root, "alarms.json") }

    private fun withStore(test: suspend (AlarmStore) -> Unit) = runBlocking {
        val job = Job()
        val data = DataStoreFactory.create(
            serializer = SavedAlarmsSerializer,
            corruptionHandler = ReplaceFileCorruptionHandler { SavedAlarms() },
            scope = CoroutineScope(Dispatchers.IO + job),
            produceFile = { file },
        )
        test(AlarmStore(data))
        job.cancelAndJoin()
    }

    @Test
    fun alarmsSurviveClosingTheApp() {
        val weekend = Alarm(hour = 9, minute = 30, days = setOf(DayOfWeek.SATURDAY), snoozeMinutes = 10, enabled = false)
        withStore { it.save(weekend) }
        withStore { assertEquals(listOf(weekend.copy(id = 1)), it.alarms.first()) }
    }

    @Test
    fun alarmsAreSortedByTime() = withStore { store ->
        store.save(Alarm(hour = 9))
        store.save(Alarm(hour = 6, minute = 45))
        assertEquals(listOf(6, 9), store.alarms.first().map { it.hour })
    }

    @Test
    fun savingAnExistingAlarmReplacesIt() = withStore { store ->
        val saved = store.save(Alarm())
        store.save(saved.copy(hour = 8))
        assertEquals(listOf(saved.copy(hour = 8)), store.alarms.first())
    }

    @Test
    fun idsAreNotReusedAfterDeleting() = withStore { store ->
        val first = store.save(Alarm())
        store.delete(first.id)
        assertNull(store.find(first.id))
        assertEquals(first.id + 1, store.save(Alarm()).id)
    }

    @Test
    fun damagedFileStartsEmpty() {
        file.writeText("{ not json")
        withStore { assertEquals(emptyList<Alarm>(), it.alarms.first()) }
    }
}
