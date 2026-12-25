package io.github.renzooo1.alarm.data

import android.content.Context
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.Serializer
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

@Serializable
data class SavedAlarms(
    val lastId: Int = 0,
    val alarms: List<Alarm> = emptyList(),
    val snoozes: Map<Int, Snooze> = emptyMap(),
)

object SavedAlarmsSerializer : Serializer<SavedAlarms> {
    private val json = Json { ignoreUnknownKeys = true }

    override val defaultValue = SavedAlarms()

    override suspend fun readFrom(input: InputStream): SavedAlarms = try {
        json.decodeFromString(input.readBytes().decodeToString())
    } catch (e: SerializationException) {
        throw CorruptionException("Alarms file is damaged", e)
    }

    override suspend fun writeTo(t: SavedAlarms, output: OutputStream) =
        output.write(json.encodeToString(t).encodeToByteArray())
}

// DataStore instead of Room: a handful of alarms needs no database
class AlarmStore(private val data: DataStore<SavedAlarms>) {

    val alarms: Flow<List<Alarm>> = data.data.map { saved ->
        saved.alarms.sortedWith(compareBy({ it.time }, { it.id }))
    }

    val snoozes: Flow<Map<Int, Snooze>> = data.data.map { it.snoozes }

    suspend fun find(id: Int): Alarm? = data.data.first().alarms.find { it.id == id }

    suspend fun save(alarm: Alarm): Alarm {
        var result = alarm
        data.updateData { saved ->
            if (alarm.id == Alarm.NEW) {
                // Never reuse an id: it also identifies the alarm in Android's schedule
                result = alarm.copy(id = saved.lastId + 1)
                saved.copy(lastId = result.id, alarms = saved.alarms + result)
            } else {
                saved.copy(alarms = saved.alarms.map { if (it.id == alarm.id) alarm else it })
            }
        }
        return result
    }

    suspend fun delete(id: Int) {
        data.updateData { saved -> saved.copy(alarms = saved.alarms.filter { it.id != id }) }
    }

    suspend fun setSnooze(id: Int, snooze: Snooze?) {
        data.updateData { saved ->
            saved.copy(snoozes = if (snooze == null) saved.snoozes - id else saved.snoozes + (id to snooze))
        }
    }

    companion object {
        fun create(context: Context): AlarmStore {
            // Device protected storage can be read after a restart, before the first unlock
            val storage = context.createDeviceProtectedStorageContext()
            return AlarmStore(
                DataStoreFactory.create(
                    serializer = SavedAlarmsSerializer,
                    corruptionHandler = ReplaceFileCorruptionHandler { SavedAlarms() },
                    produceFile = { File(storage.filesDir, "alarms.json") },
                ),
            )
        }
    }
}
