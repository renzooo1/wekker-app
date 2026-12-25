package io.github.renzooo1.alarm.schedule

import io.github.renzooo1.alarm.data.Alarm
import io.github.renzooo1.alarm.data.AlarmStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

// The only place that changes alarms, so storage and Android's schedule stay the same
class Alarms(private val store: AlarmStore, private val scheduler: Scheduler) {

    val all: Flow<List<Alarm>> = store.alarms

    suspend fun save(alarm: Alarm): Alarm {
        val saved = store.save(alarm)
        if (saved.enabled) scheduler.schedule(saved) else scheduler.cancel(saved.id)
        return saved
    }

    suspend fun delete(id: Int) {
        scheduler.cancel(id)
        store.delete(id)
    }

    suspend fun restore() = all.first().filter { it.enabled }.forEach(scheduler::schedule)

    suspend fun onRing(id: Int): Alarm? {
        val alarm = store.find(id)?.takeIf { it.enabled } ?: return null
        save(alarm.copy(enabled = alarm.days.isNotEmpty()))
        return alarm
    }
}
