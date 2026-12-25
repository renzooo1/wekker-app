package io.github.renzooo1.alarm.ui

import io.github.renzooo1.alarm.data.Alarm
import java.time.DayOfWeek
import java.time.Duration
import java.time.format.TextStyle
import java.util.Locale

private val weekend = setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)

fun daysLabel(days: Set<DayOfWeek>): String = when (days) {
    emptySet<DayOfWeek>() -> "Once"
    Alarm.workdays -> "Monday to Friday"
    weekend -> "Saturday and Sunday"
    DayOfWeek.entries.toSet() -> "Every day"
    else -> days.sorted().joinToString(", ") { it.getDisplayName(TextStyle.SHORT, Locale.ENGLISH) }
}

fun minutesLabel(minutes: Int): String = count(minutes.toLong(), "minute")

fun durationLabel(duration: Duration): String {
    // Rounded up: with 30 seconds left, "0 minutes" would look like it already rang
    val minutes = duration.plusSeconds(59).toMinutes().coerceAtLeast(1)
    val days = minutes / (24 * 60)
    val hours = minutes / 60 % 24
    val rest = minutes % 60
    return listOfNotNull(
        count(days, "day").takeIf { days > 0 },
        count(hours, "hour").takeIf { hours > 0 },
        // Minutes only matter when the alarm is close
        count(rest, "minute").takeIf { rest > 0 && days == 0L },
    ).joinToString(" and ")
}

private fun count(number: Long, unit: String) = if (number == 1L) "1 $unit" else "$number ${unit}s"
