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
import org.junit.Rule
import org.junit.Test

class RingFlowTest {
    @get:Rule
    val rule = createComposeRule()

    private val events = mutableListOf<String>()
    private var back: () -> Unit = {}

    private fun tap(text: String) = rule.onNodeWithText(text, substring = true).performClick()

    private fun show(snoozes: Int = 0) = rule.setContent {
        val dispatcher = LocalOnBackPressedDispatcherOwner.current!!.onBackPressedDispatcher
        back = { rule.runOnUiThread { dispatcher.onBackPressed() } }
        AlarmTheme {
            RingFlow(
                ringing = Ringing(Alarm(id = 1), snoozes),
                now = ZonedDateTime.now(),
                game = fakeGame,
                onTurnedOff = { events += "off" },
                onSnoozed = { events += "snooze" },
                onEmergencyStop = { events += "emergency" },
                onClose = { events += "close" },
            )
        }
    }

    @Test
    fun onlyWinningTurnsTheAlarmOff() {
        show()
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
        show()
        back()
        rule.onNodeWithText("Turn off", substring = true).assertIsDisplayed()
        tap("Turn off")
        back()
        rule.onNodeWithText("Turn off", substring = true).assertIsDisplayed()
        assertTrue(events.isEmpty())
    }

    @Test
    fun snoozingShowsUntilWhenItIsQuiet() {
        show(snoozes = 1)
        tap("Snooze")
        tap("Win")
        rule.onNodeWithText("Quiet until", substring = true).assertIsDisplayed()
        assertEquals(listOf("snooze"), events)
    }

    @Test
    fun aThirdSnoozeIsNotPossible() {
        show(snoozes = 2)
        rule.onNodeWithText("Snooze", substring = true).assertDoesNotExist()
        rule.onNodeWithText("Turn off", substring = true).assertIsDisplayed()
    }
}
