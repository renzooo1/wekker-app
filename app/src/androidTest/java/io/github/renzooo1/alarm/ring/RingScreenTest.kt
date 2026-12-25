package io.github.renzooo1.alarm.ring

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.github.renzooo1.alarm.data.Alarm
import io.github.renzooo1.alarm.ui.theme.AlarmTheme
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class RingScreenTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun showsDateTimeAndBothChoices() {
        val pressed = mutableListOf<String>()
        rule.setContent {
            AlarmTheme {
                RingScreen(
                    alarm = Alarm(id = 1, snoozeMinutes = 1),
                    canSnooze = true,
                    now = ZonedDateTime.of(2026, 12, 25, 7, 0, 0, 0, ZoneId.of("Europe/Amsterdam")),
                    onTurnOff = { pressed += "off" },
                    onSnooze = { pressed += "snooze" },
                    onEmergencyStop = {},
                )
            }
        }
        rule.onNodeWithText("Friday, December 25").assertIsDisplayed()
        rule.onNodeWithText("07:00").assertIsDisplayed()
        rule.onNodeWithText("1 minute of quiet", substring = true).performClick()
        rule.onNodeWithText("Turn off", substring = true).performClick()
        assertEquals(listOf("snooze", "off"), pressed)
    }
}
