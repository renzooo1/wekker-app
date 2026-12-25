package io.github.renzooo1.alarm.game

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.renzooo1.alarm.ring.EmergencyStop
import io.github.renzooo1.alarm.ui.landscape.Daypart
import io.github.renzooo1.alarm.ui.landscape.Landscape
import io.github.renzooo1.alarm.ui.theme.AlarmColors

@Composable
fun GameFrame(
    title: String,
    hint: String,
    button: String,
    onButton: () -> Unit,
    onEmergencyStop: (() -> Unit)?,
    done: Int = 0,
    total: Int = 0,
    message: String = "",
    content: @Composable () -> Unit = {},
) {
    val light by animateFloatAsState(if (total == 0) 0f else done.toFloat() / total, label = "light")
    Box(Modifier.fillMaxSize()) {
        Landscape(Daypart.NIGHT, Modifier.matchParentSize())
        Landscape(Daypart.SUNRISE, Modifier.matchParentSize().graphicsLayer { alpha = light })
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(title, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
                Text(hint, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
            }
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { content() }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (total > 1) repeat(total) { step ->
                    Spacer(
                        Modifier
                            .size(width = 28.dp, height = 8.dp)
                            .clip(CircleShape)
                            .background(if (step < done) AlarmColors.Accent else AlarmColors.LineLight),
                    )
                }
            }
            Text(
                message,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
            PressButton(button, onButton)
            if (onEmergencyStop != null) EmergencyStop(onEmergencyStop)
        }
    }
}

// Reacts when the finger goes down. A normal button waits for the release, which feels late in a game
@Composable
private fun PressButton(text: String, onPress: () -> Unit) {
    val press by rememberUpdatedState(onPress)
    Box(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 84.dp)
            .clip(CircleShape)
            .background(AlarmColors.Accent)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown().consume()
                    press()
                }
            }
            .semantics(mergeDescendants = true) {
                role = Role.Button
                onClick { press(); true }
            }
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MaterialTheme.typography.titleLarge, color = AlarmColors.OnAccent)
    }
}
