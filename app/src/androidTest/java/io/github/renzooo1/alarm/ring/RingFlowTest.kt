package io.github.renzooo1.alarm.ring

import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.github.renzooo1.alarm.data.Alarm
import io.github.renzooo1.alarm.game.fakeGame
import io.github.renzooo1.alarm.ui.theme.AlarmTheme
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class RingFlowTest {
    @get:Rule
    val rule = createComposeRule()

    private val events = mutableListOf<String>()
    private var back: () -> Unit = {}

    private fun tap(text: String) = rule.onNodeWithText(text, substring = true).performClick()

    @Before
    fun show() = rule.setContent {
        val dispatcher = LocalOnBackPressedDispatcherOwner.current!!.onBackPressedDispatcher
        back = { rule.runOnUiThread { dispatcher.onBackPressed() } }
        AlarmTheme {
            RingFlow(
                alarm = Alarm(id = 1),
                now = ZonedDateTime.now(),
                game = fakeGame,
                onTurnedOff = { events += "off" },
                onSnooze = { events += "snooze" },
                onEmergencyStop = { events += "emergency" },
                onClose = { events += "close" },
            )
        }
    }

    @Test
    fun onlyWinningTurnsTheAlarmOff() {
        tap("Turn off")
        tap("Lose")
        tap("Try again")
        assertTrue(events.isEmpty())
        tap("Win")
        rule.onNodeWithText("The alarm is off").assertIsDisplayed()
        back()
        rule.waitForIdle()
        assertEquals(listOf("off", "close"), events)
    }

    @Test
    fun backNeverStopsTheAlarm() {
        back()
        rule.onNodeWithText("Turn off", substring = true).assertIsDisplayed()
        tap("Turn off")
        back()
        rule.onNodeWithText("Turn off", substring = true).assertIsDisplayed()
        assertTrue(events.isEmpty())
    }
}
