package io.github.renzooo1.alarm.ui

import java.time.DayOfWeek
import java.time.Duration
import org.junit.Assert.assertEquals
import org.junit.Test

class LabelsTest {
    @Test
    fun daysAreShortWherePossible() {
        val days = DayOfWeek.entries
        assertEquals("Once", daysLabel(emptySet()))
        assertEquals("Monday to Friday", daysLabel(days.take(5).toSet()))
        assertEquals("Saturday and Sunday", daysLabel(days.takeLast(2).toSet()))
        assertEquals("Every day", daysLabel(days.toSet()))
        assertEquals("Mon, Wed, Fri", daysLabel(setOf(days[4], days[0], days[2])))
    }

    @Test
    fun durationsAreEasyToRead() {
        assertEquals("1 minute", durationLabel(Duration.ofSeconds(1)))
        assertEquals("1 hour", durationLabel(Duration.ofMinutes(60)))
        assertEquals("8 hours and 5 minutes", durationLabel(Duration.ofMinutes(485)))
        assertEquals("2 days and 12 hours", durationLabel(Duration.ofMinutes(60 * 60 + 5)))
        assertEquals("1 day", durationLabel(Duration.ofMinutes(24 * 60 + 5)))
    }
}
