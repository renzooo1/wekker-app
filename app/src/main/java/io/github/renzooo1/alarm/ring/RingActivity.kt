package io.github.renzooo1.alarm.ring

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import io.github.renzooo1.alarm.ui.rememberNow
import io.github.renzooo1.alarm.ui.theme.AlarmTheme

class RingActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setShowWhenLocked(true)
        setTurnScreenOn(true)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        enableEdgeToEdge()
        setContent {
            val alarm by RingService.ringing.collectAsState()
            val now by rememberNow()
            // The service decides when it is over, so the screen never outlives the sound
            LaunchedEffect(alarm) { if (alarm == null) finishAndRemoveTask() }
            alarm?.let {
                AlarmTheme {
                    RingScreen(
                        alarm = it,
                        now = now,
                        onTurnOff = { RingService.stop(this) },
                        onSnooze = { RingService.stop(this) },
                        onEmergencyStop = { RingService.stop(this) },
                    )
                }
            }
        }
    }
}
