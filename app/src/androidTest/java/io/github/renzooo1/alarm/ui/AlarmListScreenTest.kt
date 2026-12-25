package io.github.renzooo1.alarm.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.github.renzooo1.alarm.data.Alarm
import io.github.renzooo1.alarm.ui.list.AlarmListScreen
import io.github.renzooo1.alarm.ui.theme.AlarmTheme
import java.time.DayOfWeek
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AlarmListScreenTest {
    @get:Rule
    val rule = createComposeRule()

    private val friday = ZonedDateTime.of(2026, 12, 25, 19, 0, 0, 0, ZoneId.of("Europe/Amsterdam"))
    private val work = Alarm(id = 1)
    private val weekend = Alarm(
        id = 2, hour = 9, minute = 30, days = setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY), enabled = false,
    )
    private val events = mutableListOf<String>()

    private fun show(vararg alarms: Alarm) = rule.setContent {
        AlarmTheme {
            AlarmListScreen(
                alarms = alarms.toList(),
                now = friday,
                onOpen = { events += "open ${it.id}" },
                onToggle = { events += "toggle ${it.id}" },
                onAdd = { events += "add" },
            )
        }
    }

    @Test
    fun showsAlarmsAndTheTimeUntilTheNextOne() {
        show(work, weekend)
        rule.onNodeWithText("Next one in 2 days and 12 hours").assertIsDisplayed()
        rule.onNodeWithText("Monday to Friday", substring = true).performClick()
        rule.onNodeWithContentDescription("Alarm at 09:30").assertIsOff().performClick()
        assertEquals(listOf("open 1", "toggle 2"), events)
    }

    @Test
    fun explainsWhatToDoWithoutAlarms() {
        show()
        rule.onNodeWithText("You have no alarms yet", substring = true).assertIsDisplayed()
        rule.onNodeWithText("Add alarm").performClick()
        assertEquals(listOf("add"), events)
    }
}
