package io.github.renzooo1.alarm.data

import kotlinx.serialization.Serializable

// until is null while the alarm rings; the count stays, or you could snooze forever
@Serializable
data class Snooze(val count: Int, val until: Long?) {
    companion object {
        const val MAX = 2
    }
}
