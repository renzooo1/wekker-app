package io.github.renzooo1.alarm.game

import androidx.compose.runtime.Composable

enum class GameResult { WON, LOST }

// All a game gets: it can report a result, but never touch the alarm itself
class GameControls(
    val startRightAway: Boolean,
    val onResult: (GameResult) -> Unit,
    val onEmergencyStop: () -> Unit,
)

fun interface Game {
    @Composable
    fun Play(controls: GameControls)
}
