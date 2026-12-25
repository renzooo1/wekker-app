package io.github.renzooo1.alarm.ring

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import io.github.renzooo1.alarm.R
import io.github.renzooo1.alarm.data.Alarm
import io.github.renzooo1.alarm.game.Game
import io.github.renzooo1.alarm.game.GameHost
import java.time.ZonedDateTime

@Composable
fun RingFlow(
    alarm: Alarm,
    now: ZonedDateTime,
    game: Game,
    onTurnedOff: () -> Unit,
    onSnooze: () -> Unit,
    onEmergencyStop: () -> Unit,
    onClose: () -> Unit,
) {
    var playing by rememberSaveable { mutableStateOf(false) }
    var won by rememberSaveable { mutableStateOf(false) }
    // Back must not hide a ringing alarm; from a game it goes back to the choice
    BackHandler { if (won) onClose() else playing = false }

    if (playing) {
        GameHost(
            game = game,
            wonHint = stringResource(R.string.alarm_is_off),
            onWon = { won = true; onTurnedOff() },
            onClose = onClose,
            onEmergencyStop = onEmergencyStop,
        )
    } else {
        RingScreen(
            alarm = alarm,
            now = now,
            onTurnOff = { playing = true },
            onSnooze = onSnooze,
            onEmergencyStop = onEmergencyStop,
        )
    }
}
