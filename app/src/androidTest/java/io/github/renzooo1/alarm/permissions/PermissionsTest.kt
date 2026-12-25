package io.github.renzooo1.alarm.permissions

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import io.github.renzooo1.alarm.data.Alarm
import io.github.renzooo1.alarm.ui.list.AlarmListScreen
import io.github.renzooo1.alarm.ui.theme.AlarmTheme
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test

class PermissionsTest {
    @get:Rule
    val rule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun everySettingsButtonOpensAScreen() {
        // FULL_SCREEN has no own screen before Android 14, but falls back to the app's page
        MissingPermission.entries.forEach {
            assertNotNull(it.name, it.settings(context).resolveActivity(context.packageManager))
        }
    }

    @Test
    fun warningLeadsToTheRightSetting() {
        var opened: MissingPermission? = null
        rule.setContent {
            AlarmTheme {
                AlarmListScreen(
                    alarms = listOf(Alarm(id = 1)),
                    now = ZonedDateTime.now(),
                    onOpen = {},
                    onToggle = {},
                    onAdd = {},
                    missing = MissingPermission.EXACT_ALARMS,
                    onFixPermission = { opened = it },
                )
            }
        }
        rule.onNodeWithText("Your alarms won't ring", substring = true).assertIsDisplayed()
        rule.onNodeWithText("Open settings").performClick()
        assertEquals(MissingPermission.EXACT_ALARMS, opened)
    }
}
