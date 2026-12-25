package io.github.renzooo1.alarm

import android.Manifest
import android.os.Build
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class EditAlarmTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val app = instrumentation.targetContext.applicationContext as AlarmApp

    init {
        // Otherwise Android's permission question covers the app after saving
        if (Build.VERSION.SDK_INT >= 33) {
            instrumentation.uiAutomation.grantRuntimePermission(app.packageName, Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val saved get() = runBlocking { app.alarms.all.first() }

    private fun tap(description: String) = rule.onNodeWithContentDescription(description).performScrollTo().performClick()

    @Before
    fun startEmpty() {
        runBlocking { saved.forEach { app.alarms.delete(it.id) } }
        rule.waitUntil { saved.isEmpty() }
        rule.onNodeWithText("Add alarm").performClick()
    }

    @Test
    fun addChangeAndDeleteAnAlarm() {
        tap("Hour later")
        tap("Minute earlier")
        tap("Longer snooze")
        rule.onNode(isToggleable() and hasContentDescription("Friday")).performScrollTo().performClick()
        rule.onNodeWithText("Mon, Tue, Wed, Thu").assertIsDisplayed()
        rule.onNodeWithText("Save").performClick()

        rule.waitUntil(5_000) { saved.size == 1 }
        val alarm = saved.single()
        assertEquals("08:55", alarm.time.toString())
        assertEquals(6, alarm.snoozeMinutes)
        assertEquals(4, alarm.days.size)
        assertTrue(alarm.enabled)

        rule.onNodeWithText("08:55", substring = true).performClick()
        rule.onNodeWithText("Delete alarm").performScrollTo().performClick()
        rule.waitUntil(5_000) { saved.isEmpty() }
    }

    @Test
    fun rotatingKeepsTheEdit() {
        tap("Hour later")
        rule.activityRule.scenario.recreate()
        rule.onNodeWithContentDescription("Hour 8").assertExists()
    }

    @Test
    fun draggingChangesTheMinutes() {
        rule.onNodeWithContentDescription("Minute 0").performTouchInput { swipeUp() }
        rule.onNodeWithContentDescription("Minute 0").assertDoesNotExist()
        rule.onNodeWithText("Save").performClick()
        rule.waitUntil(5_000) { saved.size == 1 }
        assertNotEquals(0, saved.single().minute)
    }

    @Test
    fun snoozeStopsAtOneMinute() {
        repeat(4) { tap("Shorter snooze") }
        rule.onNodeWithContentDescription("Shorter snooze").assertIsNotEnabled()
    }
}
