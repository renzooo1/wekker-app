package io.github.renzooo1.alarm

import android.app.Application
import io.github.renzooo1.alarm.data.AlarmStore
import io.github.renzooo1.alarm.schedule.AlarmScheduler
import io.github.renzooo1.alarm.schedule.Alarms

class AlarmApp : Application() {
    // One shared store: two DataStores on the same file corrupt each other
    val alarms by lazy { Alarms(AlarmStore.create(this), AlarmScheduler(this)) }
}
