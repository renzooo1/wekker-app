package io.github.renzooo1.alarm.data

import java.time.ZonedDateTime

fun Alarm.nextRing(now: ZonedDateTime): ZonedDateTime =
    // 0..7 instead of 0..6: today's time may have passed for an alarm that only rings today
    (0L..7L).asSequence()
        .map { now.toLocalDate().plusDays(it) }
        .filter { days.isEmpty() || it.dayOfWeek in days }
        // Built from date and time, because adding 24 hours is wrong when the clock changes
        .map { it.atTime(time).atZone(now.zone) }
        .first { it.isAfter(now) }
