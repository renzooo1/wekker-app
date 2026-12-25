package io.github.renzooo1.alarm.ring

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import io.github.renzooo1.alarm.ui.theme.AlarmTheme
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class EmergencyStopTest {
    @get:Rule
    val rule = createComposeRule()

    private var stops = 0
    private val button get() = rule.onNode(hasText("Emergency stop") or hasText("Keep holding"))

    @Before
    fun show() {
        rule.mainClock.autoAdvance = false
        rule.setContent { AlarmTheme { EmergencyStop(onStop = { stops++ }) } }
        rule.mainClock.advanceTimeByFrame()
    }

    private fun press() = button.performTouchInput { down(center) }
    private fun release() = button.performTouchInput { up() }

    @Test
    fun stopsAfterHoldingFor30Seconds() {
        press()
        rule.mainClock.advanceTimeBy(29_000)
        assertEquals(0, stops)
        rule.mainClock.advanceTimeBy(1_500)
        assertEquals(1, stops)
    }

    @Test
    fun lettingGoStartsAgain() {
        press()
        rule.mainClock.advanceTimeBy(20_000)
        release()
        rule.mainClock.advanceTimeBy(1_000)
        press()
        rule.mainClock.advanceTimeBy(20_000)
        assertEquals(0, stops)
    }

    @Test
    fun worksWithAScreenReader() {
        button.performSemanticsAction(SemanticsActions.OnClick)
        rule.mainClock.advanceTimeBy(31_000)
        assertEquals(1, stops)
    }
}
