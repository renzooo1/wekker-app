package io.github.renzooo1.alarm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.renzooo1.alarm.data.Alarm
import io.github.renzooo1.alarm.schedule.Alarms
import io.github.renzooo1.alarm.ui.edit.EditAlarmScreen
import io.github.renzooo1.alarm.ui.list.AlarmListScreen
import io.github.renzooo1.alarm.ui.rememberNow
import io.github.renzooo1.alarm.ui.theme.AlarmColors
import io.github.renzooo1.alarm.ui.theme.AlarmTheme
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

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

    // Saved as text, so an edit survives rotating the phone
    var draft by rememberSaveable { mutableStateOf<String?>(null) }
    val editing = draft?.let { Json.decodeFromString<Alarm>(it) }
    fun edit(alarm: Alarm?) {
        draft = alarm?.let { Json.encodeToString(it) }
    }

    if (editing != null) {
        BackHandler { edit(null) }
        EditAlarmScreen(
            alarm = editing,
            now = now,
            onChange = ::edit,
            onSave = {
                scope.launch { alarms.save(editing.copy(enabled = true)) }
                edit(null)
            },
            onDelete = {
                scope.launch { alarms.delete(editing.id) }
                edit(null)
            },
            onBack = { edit(null) },
        )
        return
    }

    list?.let { loaded ->
        AlarmListScreen(
            alarms = loaded,
            now = now,
            onOpen = ::edit,
            onToggle = { scope.launch { alarms.save(it.copy(enabled = !it.enabled)) } },
            onAdd = { edit(Alarm()) },
        )
    }
}
