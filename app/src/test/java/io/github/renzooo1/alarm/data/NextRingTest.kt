package io.github.renzooo1.alarm.data

import java.time.DayOfWeek
import java.time.DayOfWeek.FRIDAY
import java.time.DayOfWeek.MONDAY
import java.time.DayOfWeek.WEDNESDAY
import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class NextRingTest {
    private val zone = ZoneId.of("Europe/Amsterdam")

    private fun next(alarm: Alarm, now: String): String =
        alarm.nextRing(LocalDateTime.parse(now).atZone(zone)).toLocalDateTime().toString()

    private fun at(hour: Int, minute: Int, vararg days: DayOfWeek) =
        Alarm(hour = hour, minute = minute, days = days.toSet())

    @Test
    fun withoutDaysItRingsTodayOrTomorrow() {
        assertEquals("2026-12-25T07:00", next(at(7, 0), "2026-12-25T06:59"))
        assertEquals("2026-12-26T07:00", next(at(7, 0), "2026-12-25T07:00"))
    }

    @Test
    fun picksTheFirstChosenDay() {
        val alarm = at(7, 0, MONDAY, WEDNESDAY, FRIDAY)
        assertEquals("2026-12-25T07:00", next(alarm, "2026-12-24T12:00"))
        assertEquals("2026-12-28T07:00", next(alarm, "2026-12-25T07:01"))
    }

    @Test
    fun waitsAWeekWhenTodaysTimeHasPassed() {
        assertEquals("2027-01-01T07:00", next(at(7, 0, FRIDAY), "2026-12-25T08:00"))
    }

    @Test
    fun crossesMidnight() {
        assertEquals("2026-12-26T00:05", next(at(0, 5), "2026-12-25T23:59"))
        assertEquals("2026-12-26T00:00", next(at(0, 0), "2026-12-25T00:00"))
    }

    @Test
    fun keepsTheSameClockTimeWhenTheClockChanges() {
        assertEquals("2027-03-28T07:00", next(at(7, 0), "2027-03-27T08:00"))
        assertEquals("2027-10-31T07:00", next(at(7, 0), "2027-10-30T08:00"))
    }

    @Test
    fun ringsAnHourLaterWhenItsTimeIsSkipped() {
        assertEquals("2027-03-28T03:30", next(at(2, 30), "2027-03-27T12:00"))
    }

    @Test
    fun ringsOnceWhenItsTimeHappensTwice() {
        val first = at(2, 30).nextRing(LocalDateTime.parse("2027-10-30T12:00").atZone(zone))
        assertEquals("2027-11-01T02:30", at(2, 30).nextRing(first).toLocalDateTime().toString())
    }
}
