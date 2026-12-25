package io.github.renzooo1.alarm.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTouchHeightIsEqualTo
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import io.github.renzooo1.alarm.ui.components.AlarmSwitch
import io.github.renzooo1.alarm.ui.components.LargeButton
import io.github.renzooo1.alarm.ui.components.SmallButton
import io.github.renzooo1.alarm.ui.theme.AlarmTheme
import org.junit.Rule
import org.junit.Test

class ButtonsTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun everyControlIsEasyToTap() {
        rule.setContent {
            AlarmTheme {
                Column {
                    LargeButton("Turn off", onClick = {})
                    SmallButton("Delete", onClick = {})
                    AlarmSwitch(checked = true, onCheckedChange = {})
                }
            }
        }
        rule.onNodeWithText("Turn off").assertHeightIsAtLeast(68.dp)
        rule.onNodeWithText("Delete").assertHeightIsAtLeast(48.dp)
        rule.onNode(isToggleable()).assertIsOn().assertTouchHeightIsEqualTo(48.dp)
    }

    @Test
    fun largeButtonGrowsWithLargeFonts() {
        rule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 2f)) {
                AlarmTheme { LargeButton("Snooze", onClick = {}, note = "After 1 game") }
            }
        }
        rule.onNodeWithText("After 1 game", substring = true).assertIsDisplayed().assertHeightIsAtLeast(90.dp)
    }
}
