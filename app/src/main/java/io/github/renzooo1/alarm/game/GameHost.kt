package io.github.renzooo1.alarm.game

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import io.github.renzooo1.alarm.R

@Composable
fun GameHost(
    game: Game,
    wonHint: String,
    onWon: () -> Unit,
    onClose: () -> Unit,
    onEmergencyStop: () -> Unit,
) {
    var result by rememberSaveable { mutableStateOf<GameResult?>(null) }
    var attempt by rememberSaveable { mutableIntStateOf(0) }

    when (result) {
        // A new key gives every attempt a fresh game
        null -> key(attempt) {
            game.Play(
                GameControls(
                    startRightAway = attempt > 0,
                    onResult = {
                        result = it
                        if (it == GameResult.WON) onWon()
                    },
                    onEmergencyStop = onEmergencyStop,
                ),
            )
        }
        GameResult.WON -> GameFrame(
            title = stringResource(R.string.game_won),
            hint = wonHint,
            button = stringResource(R.string.close),
            onButton = onClose,
            onEmergencyStop = null,
            done = 1,
            total = 1,
        )
        GameResult.LOST -> GameFrame(
            title = stringResource(R.string.game_lost),
            hint = stringResource(R.string.game_lost_hint),
            button = stringResource(R.string.try_again),
            onButton = { attempt++; result = null },
            onEmergencyStop = onEmergencyStop,
        )
    }
}
