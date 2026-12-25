package io.github.renzooo1.alarm.schedule

import io.github.renzooo1.alarm.data.Alarm
import io.github.renzooo1.alarm.data.AlarmStore
import io.github.renzooo1.alarm.data.Snooze
import io.github.renzooo1.alarm.ring.Ringing
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// The only place that changes alarms, so storage and Android's schedule stay the same
class Alarms(private val store: AlarmStore, private val scheduler: Scheduler) {

    val all: Flow<List<Alarm>> = store.alarms

    val snoozedUntil: Flow<Instant?> = store.snoozes.map { snoozes ->
        snoozes.values.mapNotNull { it.until }.minOrNull()?.let(Instant::ofEpochMilli)
    }

    suspend fun save(alarm: Alarm): Alarm {
        val saved = store.save(alarm)
        if (saved.enabled) {
            scheduler.schedule(saved)
        } else {
            scheduler.cancel(saved.id)
            endSnooze(saved.id)
        }
        return saved
    }

    suspend fun delete(id: Int) {
        scheduler.cancel(id)
        endSnooze(id)
        store.delete(id)
    }

    suspend fun onRing(id: Int): Ringing? {
        val alarm = store.find(id)?.takeIf { it.enabled } ?: return null
        endSnooze(id)
        save(alarm.copy(enabled = alarm.days.isNotEmpty()))
        return Ringing(alarm)
    }

    suspend fun snooze(alarm: Alarm, now: Instant = Instant.now()) {
        val count = store.snoozes.first()[alarm.id]?.count ?: 0
        val until = now.plus(Duration.ofMinutes(alarm.snoozeMinutes.toLong()))
        store.setSnooze(alarm.id, Snooze(count + 1, until.toEpochMilli()))
        scheduler.scheduleSnooze(alarm.id, until)
    }

    suspend fun onSnoozeOver(id: Int): Ringing? {
        val snooze = store.snoozes.first()[id]?.takeIf { it.until != null } ?: return null
        val alarm = store.find(id) ?: return null
        store.setSnooze(id, snooze.copy(until = null))
        return Ringing(alarm, snoozes = snooze.count)
    }

    suspend fun endSnooze(id: Int) {
        scheduler.cancelSnooze(id)
        store.setSnooze(id, null)
    }

    suspend fun restore(now: Instant = Instant.now()) {
        all.first().filter { it.enabled }.forEach(scheduler::schedule)
        store.snoozes.first().forEach { (id, snooze) ->
            val until = Instant.ofEpochMilli(snooze.until ?: return@forEach)
            // Just missed still has to ring, but not hours later when the phone was off
            if (until.isBefore(now.minus(Duration.ofHours(1)))) endSnooze(id) else scheduler.scheduleSnooze(id, until)
        }
    }
}
