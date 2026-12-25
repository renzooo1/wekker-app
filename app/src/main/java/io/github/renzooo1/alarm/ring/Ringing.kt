package io.github.renzooo1.alarm.ring

import io.github.renzooo1.alarm.data.Alarm
import io.github.renzooo1.alarm.data.Snooze
import kotlinx.serialization.Serializable

// The start time tells two rings of the same alarm apart
@Serializable
data class Ringing(
    val alarm: Alarm,
    val snoozes: Int = 0,
    val startedAt: Long = System.currentTimeMillis(),
) {
    val canSnooze: Boolean get() = snoozes < Snooze.MAX
}
