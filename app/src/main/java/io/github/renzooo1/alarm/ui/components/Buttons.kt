package io.github.renzooo1.alarm.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.renzooo1.alarm.ui.theme.AlarmColors

@Composable
fun LargeButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    note: String? = null,
    primary: Boolean = true,
) {
    // heightIn instead of height, so large system fonts are not cut off
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = 68.dp),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (primary) AlarmColors.Accent else AlarmColors.Surface,
            contentColor = if (primary) AlarmColors.OnAccent else AlarmColors.Text,
        ),
        border = if (primary) null else BorderStroke(1.dp, AlarmColors.Line),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(text, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            if (note != null) {
                Text(note, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
fun SmallButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    container: Color = AlarmColors.Background,
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = AlarmColors.Text,
        ),
        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 8.dp),
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun AlarmSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        colors = SwitchDefaults.colors(
            checkedThumbColor = AlarmColors.Background,
            checkedTrackColor = AlarmColors.Accent,
            uncheckedThumbColor = AlarmColors.Text,
            uncheckedTrackColor = AlarmColors.Line,
            uncheckedBorderColor = AlarmColors.Line,
        ),
    )
}
