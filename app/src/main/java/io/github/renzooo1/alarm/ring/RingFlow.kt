package io.github.renzooo1.alarm.ring

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import io.github.renzooo1.alarm.R
import io.github.renzooo1.alarm.game.Game
import io.github.renzooo1.alarm.game.GameHost
import io.github.renzooo1.alarm.ui.timeFormat
import java.time.LocalTime
import java.time.ZonedDateTime

private enum class Goal { TURN_OFF, SNOOZE }

@Composable
fun RingFlow(
    ringing: Ringing,
    now: ZonedDateTime,
    game: Game,
    onTurnedOff: () -> Unit,
    onSnoozed: () -> Unit,
    onEmergencyStop: () -> Unit,
    onClose: () -> Unit,
    onGameTap: () -> Unit = {},
) {
    var goal by rememberSaveable { mutableStateOf<Goal?>(null) }
    var quietUntil by rememberSaveable { mutableStateOf("") }
    var won by rememberSaveable { mutableStateOf(false) }
    // Back must not hide a ringing alarm; from a game it goes back to the choice
    BackHandler { if (won) onClose() else goal = null }

    if (goal != null) {
        GameHost(
            game = game,
            wonHint = if (goal == Goal.SNOOZE) {
                stringResource(R.string.quiet_until, quietUntil)
            } else {
                stringResource(R.string.alarm_is_off)
            },
            onWon = {
                won = true
                if (goal == Goal.SNOOZE) {
                    quietUntil = LocalTime.now().plusMinutes(ringing.alarm.snoozeMinutes.toLong()).format(timeFormat)
                    onSnoozed()
                } else {
                    onTurnedOff()
                }
            },
            onClose = onClose,
            onTap = onGameTap,
            onEmergencyStop = onEmergencyStop,
        )
    } else {
        RingScreen(
            alarm = ringing.alarm,
            canSnooze = ringing.canSnooze,
            now = now,
            onTurnOff = { goal = Goal.TURN_OFF },
            onSnooze = { goal = Goal.SNOOZE },
            onEmergencyStop = onEmergencyStop,
        )
    }
}
