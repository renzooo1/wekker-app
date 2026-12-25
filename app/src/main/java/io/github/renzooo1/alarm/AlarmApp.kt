package io.github.renzooo1.alarm

import android.app.Application
import io.github.renzooo1.alarm.data.AlarmStore
import io.github.renzooo1.alarm.schedule.AlarmScheduler
import io.github.renzooo1.alarm.schedule.Alarms
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class AlarmApp : Application() {
    // For work that must finish even when its screen closes
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    // One shared store: two DataStores on the same file corrupt each other
    val alarms by lazy { Alarms(AlarmStore.create(this), AlarmScheduler(this)) }
}
