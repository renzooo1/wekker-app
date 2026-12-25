package io.github.renzooo1.alarm.game.skillcheck

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.stringResource
import io.github.renzooo1.alarm.R
import io.github.renzooo1.alarm.game.Game
import io.github.renzooo1.alarm.game.GameControls
import io.github.renzooo1.alarm.game.GameFrame
import io.github.renzooo1.alarm.ui.theme.AlarmColors
import kotlin.random.Random

val SkillCheck = Game { controls -> SkillCheckGame(controls) }

@Composable
private fun SkillCheckGame(controls: GameControls, random: Random = Random.Default) {
    var state by remember { mutableStateOf(SkillCheckState.new(random)) }
    var playing by remember { mutableStateOf(controls.startRightAway) }

    LaunchedEffect(playing) {
        if (!playing) return@LaunchedEffect
        var last = withFrameMillis { it }
        while (true) {
            withFrameMillis { now ->
                // A dropped frame should slow the needle down, not make it jump over the zone
                state = state.advance((now - last).coerceAtMost(50))
                last = now
            }
        }
    }

    fun press() {
        if (!playing) {
            playing = true
            return
        }
        state = state.tap(random)
        state.result?.let {
            playing = false
            controls.onResult(it)
        }
    }

    GameFrame(
        title = stringResource(R.string.skill_check_title),
        hint = if (playing) {
            stringResource(R.string.skill_check_playing)
        } else {
            stringResource(R.string.skill_check_hint, SkillCheckState.HITS_TO_WIN)
        },
        button = stringResource(if (playing) R.string.skill_check_stop else R.string.game_start),
        onButton = ::press,
        onEmergencyStop = controls.onEmergencyStop,
        done = state.hits,
        total = SkillCheckState.HITS_TO_WIN,
        message = stringResource(
            when {
                state.misses > 0 -> R.string.skill_check_missed
                state.hits > 0 -> R.string.skill_check_hit
                else -> R.string.skill_check_rule
            },
        ),
    ) {
        Ring(state)
    }
}

@Composable
private fun Ring(state: SkillCheckState) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            // The design is drawn on a square of 320
            val unit = size.minDimension / 320f
            val radius = 132 * unit
            val corner = Offset(center.x - radius, center.y - radius)
            drawCircle(AlarmColors.Background, 151 * unit, alpha = 0.9f)
            drawCircle(AlarmColors.LineLight, radius, style = Stroke(8 * unit))
            drawArc(
                AlarmColors.Accent,
                // Canvas starts at three o'clock, the game at twelve
                startAngle = state.zone - 90 - state.zoneSize / 2,
                sweepAngle = state.zoneSize,
                useCenter = false,
                topLeft = corner,
                size = Size(radius * 2, radius * 2),
                style = Stroke(26 * unit),
            )
            rotate(state.angle) {
                val from = Offset(center.x, center.y - 110 * unit)
                val to = Offset(center.x, center.y - 152 * unit)
                drawLine(AlarmColors.Background, from, to, 15 * unit, StrokeCap.Round)
                drawLine(AlarmColors.Text, from, to, 8 * unit, StrokeCap.Round)
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("${state.hits}", style = MaterialTheme.typography.displayLarge)
            Text(
                stringResource(R.string.skill_check_count, SkillCheckState.HITS_TO_WIN),
                style = MaterialTheme.typography.bodyLarge,
                color = AlarmColors.TextQuiet,
            )
        }
    }
}
