package io.github.renzooo1.alarm.ui.list

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.renzooo1.alarm.R
import io.github.renzooo1.alarm.data.Alarm
import io.github.renzooo1.alarm.data.nextRing
import io.github.renzooo1.alarm.permissions.MissingPermission
import io.github.renzooo1.alarm.permissions.PermissionWarning
import io.github.renzooo1.alarm.ui.components.AlarmSwitch
import io.github.renzooo1.alarm.ui.components.LargeButton
import io.github.renzooo1.alarm.ui.daysLabel
import io.github.renzooo1.alarm.ui.durationLabel
import io.github.renzooo1.alarm.ui.landscape.Daypart
import io.github.renzooo1.alarm.ui.landscape.Landscape
import io.github.renzooo1.alarm.ui.minutesLabel
import io.github.renzooo1.alarm.ui.theme.AlarmColors
import io.github.renzooo1.alarm.ui.timeFormat
import java.time.Duration
import java.time.ZonedDateTime

@Composable
fun AlarmListScreen(
    alarms: List<Alarm>,
    now: ZonedDateTime,
    onOpen: (Alarm) -> Unit,
    onToggle: (Alarm) -> Unit,
    onAdd: () -> Unit,
    snoozedUntil: ZonedDateTime? = null,
    missing: MissingPermission? = null,
    onFixPermission: (MissingPermission) -> Unit = {},
) {
    val next = alarms.filter { it.enabled }.minOfOrNull { it.nextRing(now) }
    Box(Modifier.fillMaxSize()) {
        Landscape(Daypart.NIGHT, Modifier.matchParentSize())
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(R.string.my_alarms), style = MaterialTheme.typography.headlineMedium)
                Text(
                    snoozedUntil?.takeIf { it.isAfter(now) }?.let {
                        stringResource(R.string.snoozed_until, it.format(timeFormat))
                    } ?: next?.let { stringResource(R.string.next_in, durationLabel(Duration.between(now, it))) }
                        ?: stringResource(R.string.no_alarm_on),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                if (missing != null && alarms.isNotEmpty()) {
                    item { PermissionWarning(missing) { onFixPermission(missing) } }
                }
                if (alarms.isEmpty()) item { EmptyCard() }
                items(alarms, key = { it.id }) { alarm ->
                    AlarmCard(alarm, onOpen = { onOpen(alarm) }, onToggle = { onToggle(alarm) })
                }
            }
            LargeButton(stringResource(R.string.add_alarm), onAdd)
        }
    }
}

@Composable
private fun EmptyCard() {
    Text(
        stringResource(R.string.no_alarms),
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(AlarmColors.Surface)
            .padding(20.dp),
    )
}

@Composable
private fun AlarmCard(alarm: Alarm, onOpen: () -> Unit, onToggle: () -> Unit) {
    val time = alarm.time.format(timeFormat)
    val ink = if (alarm.enabled) AlarmColors.Text else AlarmColors.TextQuiet
    val switchLabel = stringResource(R.string.alarm_at, time)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(AlarmColors.Surface)
            .clickable(onClickLabel = stringResource(R.string.edit_alarm), onClick = onOpen),
    ) {
        Landscape(
            Daypart.at(alarm.time),
            Modifier.fillMaxWidth().height(76.dp).alpha(if (alarm.enabled) 1f else 0.4f),
        )
        Row(
            Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(time, style = MaterialTheme.typography.displaySmall, color = ink)
                Text(daysLabel(alarm.days), style = MaterialTheme.typography.bodyLarge, color = ink)
                Text(
                    stringResource(R.string.snooze_for, minutesLabel(alarm.snoozeMinutes)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = AlarmColors.TextQuiet,
                )
            }
            AlarmSwitch(
                checked = alarm.enabled,
                onCheckedChange = { onToggle() },
                modifier = Modifier.semantics { contentDescription = switchLabel },
            )
        }
    }
}
