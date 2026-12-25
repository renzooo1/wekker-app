package io.github.renzooo1.alarm.game.skillcheck

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import io.github.renzooo1.alarm.game.GameControls
import io.github.renzooo1.alarm.game.GameResult
import io.github.renzooo1.alarm.ui.theme.AlarmTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SkillCheckTest {
    @get:Rule
    val rule = createComposeRule()

    private val results = mutableListOf<GameResult>()

    private fun press(button: String) {
        rule.onNodeWithText(button).performTouchInput { down(center); up() }
        rule.mainClock.advanceTimeByFrame()
    }

    @Test
    fun tappingTwiceRightAwayLoses() {
        rule.mainClock.autoAdvance = false
        rule.setContent {
            AlarmTheme { SkillCheck.Play(GameControls(false, { results += it }, {})) }
        }
        rule.onNodeWithText("Tap 4 times at the right moment").assertIsDisplayed()
        press("Start")
        rule.mainClock.advanceTimeBy(100)
        // The first zone is never close to the top, where the needle starts
        press("Stop")
        rule.onNodeWithText("You can't miss again").assertIsDisplayed()
        press("Stop")
        assertEquals(listOf(GameResult.LOST), results)
    }
}
