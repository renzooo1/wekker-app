package io.github.renzooo1.alarm.ring

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.renzooo1.alarm.AlarmApp
import io.github.renzooo1.alarm.game.skillcheck.SkillCheck
import io.github.renzooo1.alarm.schedule.Alarms
import io.github.renzooo1.alarm.ui.rememberNow
import io.github.renzooo1.alarm.ui.theme.AlarmTheme
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

class RingActivity : ComponentActivity() {
    // Save first, then stop: if the app dies in between, it rings again instead of never
    private fun stopAfter(change: suspend Alarms.() -> Unit) {
        val app = application as AlarmApp
        app.scope.launch {
            app.alarms.change()
            RingService.stop(app)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setShowWhenLocked(true)
        setTurnScreenOn(true)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        enableEdgeToEdge()
        setContent {
            val ringing by RingService.ringing.collectAsState()
            val now by rememberNow()
            // Kept after the sound stops, because "Good morning" still has to be shown
            var shown by rememberSaveable { mutableStateOf(ringing?.let { Json.encodeToString(it) }) }
            var won by rememberSaveable { mutableStateOf(false) }

            LaunchedEffect(ringing) {
                ringing?.let {
                    shown = Json.encodeToString(it)
                    won = false
                }
                if (ringing == null && !won) finishAndRemoveTask()
            }

            shown?.let { Json.decodeFromString<Ringing>(it) }?.let { current ->
                AlarmTheme {
                    // A new ring starts at the choice again, not in an old game
                    key(current.startedAt) {
                        RingFlow(
                            ringing = current,
                            now = now,
                            game = SkillCheck,
                            onTurnedOff = { won = true; stopAfter { endSnooze(current.alarm.id) } },
                            onSnoozed = { won = true; stopAfter { snooze(current.alarm) } },
                            onEmergencyStop = { stopAfter { endSnooze(current.alarm.id) } },
                            onClose = ::finishAndRemoveTask,
                            onGameTap = RingService::onGameTap,
                        )
                    }
                }
            }
        }
    }
}
