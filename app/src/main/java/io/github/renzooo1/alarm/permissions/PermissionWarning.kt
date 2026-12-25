package io.github.renzooo1.alarm.permissions

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.renzooo1.alarm.R
import io.github.renzooo1.alarm.ui.components.SmallButton
import io.github.renzooo1.alarm.ui.theme.AlarmColors

@Composable
fun PermissionWarning(missing: MissingPermission, onFix: () -> Unit) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(AlarmColors.Surface)
            .border(1.dp, AlarmColors.Accent, shape)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(missing.message), style = MaterialTheme.typography.bodyLarge)
        SmallButton(stringResource(R.string.open_settings), onFix)
    }
}
