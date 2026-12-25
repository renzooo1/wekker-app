package io.github.renzooo1.alarm.ring

import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.renzooo1.alarm.R
import io.github.renzooo1.alarm.ui.theme.AlarmColors

private const val HOLD_MILLIS = 30_000L

@Composable
fun EmergencyStop(onStop: () -> Unit, modifier: Modifier = Modifier) {
    var holding by remember { mutableStateOf(false) }
    var held by remember { mutableLongStateOf(0L) }
    val stop by rememberUpdatedState(onStop)

    LaunchedEffect(holding) {
        held = 0
        if (!holding) return@LaunchedEffect
        val start = withFrameMillis { it }
        while (held < HOLD_MILLIS) held = withFrameMillis { it - start }
        stop()
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(CircleShape)
            // Dark behind the text, so it stays readable on the day landscape
            .drawBehind {
                drawRect(AlarmColors.Background)
                drawRect(
                    AlarmColors.Accent,
                    topLeft = Offset(0f, size.height - 4.dp.toPx()),
                    size = Size(size.width * held / HOLD_MILLIS, 4.dp.toPx()),
                )
            }
            .border(1.dp, AlarmColors.Line, CircleShape)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown()
                    holding = true
                    waitForUpOrCancellation()
                    holding = false
                }
            }
            .semantics(mergeDescendants = true) {
                role = Role.Button
                // Screen readers can't hold, so there a tap starts or cancels the 30 seconds
                onClick { holding = !holding; true }
            }
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val left = (HOLD_MILLIS - held + 999) / 1000
        Text(
            stringResource(if (holding) R.string.keep_holding else R.string.emergency_stop),
            style = MaterialTheme.typography.labelLarge,
        )
        Text(
            stringResource(if (holding) R.string.seconds_left else R.string.hold_for, left),
            style = MaterialTheme.typography.bodyMedium,
            color = AlarmColors.TextQuiet,
        )
    }
}
