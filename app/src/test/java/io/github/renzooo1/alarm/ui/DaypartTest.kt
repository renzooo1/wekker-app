package io.github.renzooo1.alarm.ui

import io.github.renzooo1.alarm.ui.landscape.Daypart
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Test

class DaypartTest {
    @Test
    fun changesExactlyOnTheHour() {
        val expected = mapOf(
            "00:00" to Daypart.NIGHT,
            "05:59" to Daypart.NIGHT,
            "06:00" to Daypart.SUNRISE,
            "08:59" to Daypart.SUNRISE,
            "09:00" to Daypart.DAY,
            "20:59" to Daypart.DAY,
            "21:00" to Daypart.NIGHT,
        )
        expected.forEach { (time, daypart) ->
            assertEquals(time, daypart, Daypart.at(LocalTime.parse(time)))
        }
    }
}
