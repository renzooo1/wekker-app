package io.github.renzooo1.alarm.ui.landscape

import java.time.LocalTime

enum class Daypart {
    NIGHT, SUNRISE, DAY;

    companion object {
        // Fixed hours instead of the real sunrise, which would need the user's location
        fun at(time: LocalTime): Daypart = when (time.hour) {
            in 6..8 -> SUNRISE
            in 9..20 -> DAY
            else -> NIGHT
        }
    }
}
