package io.github.renzooo1.alarm.ring

import android.accessibilityservice.AccessibilityService
import android.view.KeyEvent
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import io.github.renzooo1.alarm.MainActivity
import io.github.renzooo1.alarm.data.Alarm
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test

class RingActivityTest {
    @get:Rule
    val rule = createEmptyComposeRule()

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext

    @After
    fun cleanUp() = RingService.stop(context)

    @Test
    fun leavingTheGameKeepsTheAlarmRinging() {
        // Android only allows starting the service while the app is open
        ActivityScenario.launch(MainActivity::class.java).use {
            RingService.start(context, Ringing(Alarm(id = 1)))
            rule.waitUntil(5_000) { RingService.ringing.value != null }
            ActivityScenario.launch(RingActivity::class.java).use { screen ->
                rule.onNodeWithText("Turn off", substring = true).performClick()
                rule.onNodeWithText("Stop the needle in the zone").assertExists()

                instrumentation.uiAutomation.performGlobalAction(AccessibilityService.GLOBAL_ACTION_HOME)
                rule.waitUntil(10_000) { !screen.state.isAtLeast(Lifecycle.State.STARTED) }
                assertNotNull(RingService.ringing.value)

                instrumentation.uiAutomation.executeShellCommand("input keyevent ${KeyEvent.KEYCODE_SLEEP}").close()
                Thread.sleep(2_000)
                assertNotNull(RingService.ringing.value)
                instrumentation.uiAutomation.executeShellCommand("input keyevent ${KeyEvent.KEYCODE_WAKEUP}").close()
                instrumentation.uiAutomation.executeShellCommand("wm dismiss-keyguard").close()
            }
        }
    }
}
