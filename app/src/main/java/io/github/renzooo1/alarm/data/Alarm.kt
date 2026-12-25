package io.github.renzooo1.alarm.data

import java.time.DayOfWeek
import java.time.LocalTime
import kotlinx.serialization.Serializable

@Serializable
data class Alarm(
    val id: Int = NEW,
    val hour: Int = 7,
    val minute: Int = 0,
    val days: Set<DayOfWeek> = workdays,
    val snoozeMinutes: Int = 5,
    val enabled: Boolean = true,
) {
    val time: LocalTime get() = LocalTime.of(hour, minute)

    companion object {
        const val NEW = 0
        val snoozeRange = 1..30
        val workdays: Set<DayOfWeek> = DayOfWeek.entries.take(5).toSet()
    }
}
