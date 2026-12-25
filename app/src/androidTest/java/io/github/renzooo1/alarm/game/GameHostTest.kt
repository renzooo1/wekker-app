package io.github.renzooo1.alarm.game

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.github.renzooo1.alarm.ui.components.SmallButton
import io.github.renzooo1.alarm.ui.theme.AlarmTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

// A game you can win or lose on command
val fakeGame = Game { controls ->
    Column {
        Text(if (controls.startRightAway) "Second try" else "First try")
        SmallButton("Win", onClick = { controls.onResult(GameResult.WON) })
        SmallButton("Lose", onClick = { controls.onResult(GameResult.LOST) })
    }
}

class GameHostTest {
    @get:Rule
    val rule = createComposeRule()

    private val events = mutableListOf<String>()
    private var taps = 0

    @Test
    fun losingGivesANewTryAndWinningIsReportedOnce() {
        val restoration = StateRestorationTester(rule)
        restoration.setContent {
            AlarmTheme {
                GameHost(
                    game = fakeGame,
                    wonHint = "The alarm is off",
                    onWon = { events += "won" },
                    onClose = { events += "close" },
                    onEmergencyStop = {},
                    onTap = { taps++ },
                )
            }
        }
        rule.onNodeWithText("First try").assertIsDisplayed()
        rule.onNodeWithText("Lose").performClick()
        rule.onNodeWithText("Not yet").assertIsDisplayed()
        assertEquals(1, taps)
        rule.onNodeWithText("Emergency stop").assertIsDisplayed()
        rule.onNodeWithText("Try again").performClick()
        rule.onNodeWithText("Second try").assertIsDisplayed()
        rule.onNodeWithText("Win").performClick()

        restoration.emulateSavedInstanceStateRestore()
        rule.onNodeWithText("Good morning").assertIsDisplayed()
        rule.onNodeWithText("The alarm is off").assertIsDisplayed()
        rule.onNodeWithText("Close").performClick()
        assertEquals(listOf("won", "close"), events)
    }
}
