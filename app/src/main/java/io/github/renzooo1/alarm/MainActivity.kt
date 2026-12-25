package io.github.renzooo1.alarm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import io.github.renzooo1.alarm.data.Alarm
import io.github.renzooo1.alarm.schedule.Alarms
import io.github.renzooo1.alarm.ui.list.AlarmListScreen
import io.github.renzooo1.alarm.ui.rememberNow
import io.github.renzooo1.alarm.ui.theme.AlarmColors
import io.github.renzooo1.alarm.ui.theme.AlarmTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AlarmTheme {
                Box(Modifier.fillMaxSize().background(AlarmColors.Background)) {
                    AppScreens((application as AlarmApp).alarms)
                }
            }
        }
    }
}

@Composable
private fun AppScreens(alarms: Alarms) {
    val scope = rememberCoroutineScope()
    val now by rememberNow()
    // null while loading, so the empty text does not flash for people who do have alarms
    val list by alarms.all.collectAsState(initial = null)

    list?.let { loaded ->
        AlarmListScreen(
            alarms = loaded,
            now = now,
            onOpen = {},
            onToggle = { scope.launch { alarms.save(it.copy(enabled = !it.enabled)) } },
            onAdd = { scope.launch { alarms.save(Alarm()) } },
        )
    }
}
