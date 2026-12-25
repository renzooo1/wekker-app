package io.github.renzooo1.alarm.ring

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.renzooo1.alarm.R
import io.github.renzooo1.alarm.data.Alarm
import io.github.renzooo1.alarm.ui.components.LargeButton
import io.github.renzooo1.alarm.ui.dateFormat
import io.github.renzooo1.alarm.ui.landscape.Daypart
import io.github.renzooo1.alarm.ui.landscape.Landscape
import io.github.renzooo1.alarm.ui.theme.AlarmColors
import io.github.renzooo1.alarm.ui.timeFormat
import java.time.ZonedDateTime

@Composable
fun RingScreen(
    alarm: Alarm,
    canSnooze: Boolean,
    now: ZonedDateTime,
    onTurnOff: () -> Unit,
    onSnooze: () -> Unit,
    onEmergencyStop: () -> Unit,
) {
    // From the alarm time, so the picture does not change while it rings
    val daypart = Daypart.at(alarm.time)
    val ink = if (daypart == Daypart.DAY) AlarmColors.Background else AlarmColors.Text
    Box(Modifier.fillMaxSize()) {
        Landscape(daypart, Modifier.matchParentSize())
        Column(
            modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 32.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(Modifier.padding(top = 28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(now.format(dateFormat), style = MaterialTheme.typography.titleMedium, color = ink)
                Text(now.format(timeFormat), style = MaterialTheme.typography.displayLarge, color = ink, maxLines = 1)
            }
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                LargeButton(stringResource(R.string.turn_off), onTurnOff, note = stringResource(R.string.after_one_game))
                if (canSnooze) LargeButton(
                    text = stringResource(R.string.snooze),
                    note = pluralStringResource(R.plurals.snooze_note, alarm.snoozeMinutes, alarm.snoozeMinutes),
                    onClick = onSnooze,
                    primary = false,
                )
                EmergencyStop(onEmergencyStop, Modifier.padding(top = 12.dp))
            }
        }
    }
}
