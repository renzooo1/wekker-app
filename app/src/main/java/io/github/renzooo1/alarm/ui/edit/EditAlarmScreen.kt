package io.github.renzooo1.alarm.ui.edit

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.renzooo1.alarm.R
import io.github.renzooo1.alarm.data.Alarm
import io.github.renzooo1.alarm.data.nextRing
import io.github.renzooo1.alarm.ui.components.LargeButton
import io.github.renzooo1.alarm.ui.components.SmallButton
import io.github.renzooo1.alarm.ui.daysLabel
import io.github.renzooo1.alarm.ui.durationLabel
import io.github.renzooo1.alarm.ui.landscape.Daypart
import io.github.renzooo1.alarm.ui.landscape.Landscape
import io.github.renzooo1.alarm.ui.minutesLabel
import io.github.renzooo1.alarm.ui.theme.AlarmColors
import java.time.DayOfWeek
import java.time.Duration
import java.time.ZonedDateTime
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun EditAlarmScreen(
    alarm: Alarm,
    now: ZonedDateTime,
    onChange: (Alarm) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onBack: () -> Unit,
) {
    val daypart = Daypart.at(alarm.time)
    val ink = if (daypart == Daypart.DAY) AlarmColors.Background else AlarmColors.Text
    Box(Modifier.fillMaxSize()) {
        Landscape(daypart, Modifier.matchParentSize())
        Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 20.dp, vertical = 16.dp)) {
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                TextButton(onBack, Modifier.align(Alignment.Start)) {
                    Icon(painterResource(R.drawable.ic_back), contentDescription = null, tint = ink)
                    Text(stringResource(R.string.my_alarms), style = MaterialTheme.typography.labelLarge, color = ink)
                }
                TimePicker(alarm, ink, onChange)
                Text(
                    stringResource(R.string.rings_in, durationLabel(Duration.between(now, alarm.nextRing(now)))),
                    style = MaterialTheme.typography.bodyLarge,
                    color = ink,
                    textAlign = TextAlign.Center,
                )
                DaysCard(alarm, onChange)
                SnoozeCard(alarm, onChange)
                if (alarm.id != Alarm.NEW) SmallButton(stringResource(R.string.delete_alarm), onDelete)
            }
            LargeButton(stringResource(R.string.save), onSave, Modifier.padding(top = 12.dp))
        }
    }
}

@Composable
private fun TimePicker(alarm: Alarm, ink: Color, onChange: (Alarm) -> Unit) {
    val currentAlarm by rememberUpdatedState(alarm)
    val change by rememberUpdatedState(onChange)
    fun hours(step: Int) = change(currentAlarm.copy(hour = Math.floorMod(currentAlarm.hour + step, 24)))
    fun minutes(step: Int) = change(currentAlarm.copy(minute = Math.floorMod(currentAlarm.minute + step, 60)))

    Row(verticalAlignment = Alignment.CenterVertically) {
        TimePart(alarm.hour, R.string.hour, ink, buttonStep = 1, onStep = ::hours)
        Text(":", style = MaterialTheme.typography.displayLarge, color = ink)
        // Buttons take steps of 5 to be quick; dragging gives every minute
        TimePart(alarm.minute, R.string.minute, ink, buttonStep = 5, onStep = ::minutes)
    }
}

@Composable
private fun TimePart(value: Int, name: Int, ink: Color, buttonStep: Int, onStep: (Int) -> Unit) {
    val step by rememberUpdatedState(onStep)
    val label = stringResource(name)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        StepButton(R.drawable.ic_up, stringResource(R.string.later, label), ink) { step(buttonStep) }
        Text(
            "%02d".format(Locale.ENGLISH, value),
            style = MaterialTheme.typography.displayLarge,
            color = ink,
            maxLines = 1,
            modifier = Modifier
                .clearAndSetSemantics { contentDescription = "$label $value" }
                .pointerInput(Unit) {
                    var moved = 0f
                    detectVerticalDragGestures(onDragStart = { moved = 0f }) { event, amount ->
                        event.consume()
                        moved -= amount
                        val steps = (moved / DRAG_STEP.toPx()).toInt()
                        if (steps != 0) {
                            moved -= steps * DRAG_STEP.toPx()
                            step(steps)
                        }
                    }
                },
        )
        StepButton(R.drawable.ic_down, stringResource(R.string.earlier, label), ink) { step(-buttonStep) }
    }
}

private val DRAG_STEP = 22.dp

@Composable
private fun StepButton(icon: Int, label: String, tint: Color, enabled: Boolean = true, onClick: () -> Unit) {
    IconButton(onClick, Modifier.size(48.dp), enabled = enabled) {
        Icon(painterResource(icon), label, tint = if (enabled) tint else tint.copy(alpha = 0.35f))
    }
}

@Composable
private fun DaysCard(alarm: Alarm, onChange: (Alarm) -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(AlarmColors.Surface)
            .padding(horizontal = 8.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            daysLabel(alarm.days),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(horizontal = 12.dp),
        )
        Row(Modifier.fillMaxWidth()) {
            DayOfWeek.entries.forEach { day ->
                DayToggle(day, day in alarm.days, Modifier.weight(1f)) { on ->
                    onChange(alarm.copy(days = if (on) alarm.days + day else alarm.days - day))
                }
            }
        }
    }
}

@Composable
private fun DayToggle(day: DayOfWeek, on: Boolean, modifier: Modifier, onToggle: (Boolean) -> Unit) {
    val name = day.getDisplayName(TextStyle.FULL, Locale.ENGLISH)
    // The whole square can be tapped, so narrow screens still get a big enough target
    Box(
        modifier
            .aspectRatio(1f)
            .toggleable(on, role = Role.Checkbox, onValueChange = onToggle)
            .padding(2.dp)
            .clip(CircleShape)
            .background(if (on) AlarmColors.Text else Color.Transparent)
            .border(1.dp, if (on) AlarmColors.Text else AlarmColors.Line, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            name.take(2),
            style = MaterialTheme.typography.bodyMedium,
            color = if (on) AlarmColors.Background else AlarmColors.Text,
            modifier = Modifier.clearAndSetSemantics { contentDescription = name },
        )
    }
}

@Composable
private fun SnoozeCard(alarm: Alarm, onChange: (Alarm) -> Unit) {
    val minutes = alarm.snoozeMinutes
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(AlarmColors.Surface)
            .padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(R.string.snooze_time), Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        StepButton(
            R.drawable.ic_minus, stringResource(R.string.snooze_shorter), AlarmColors.Text,
            enabled = minutes > Alarm.snoozeRange.first,
        ) { onChange(alarm.copy(snoozeMinutes = minutes - 1)) }
        Text(minutesLabel(minutes), style = MaterialTheme.typography.bodyLarge)
        StepButton(
            R.drawable.ic_plus, stringResource(R.string.snooze_longer), AlarmColors.Text,
            enabled = minutes < Alarm.snoozeRange.last,
        ) { onChange(alarm.copy(snoozeMinutes = minutes + 1)) }
    }
}
