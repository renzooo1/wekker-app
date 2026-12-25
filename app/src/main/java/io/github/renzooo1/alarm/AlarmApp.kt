package io.github.renzooo1.alarm

import android.app.Application
import io.github.renzooo1.alarm.data.AlarmStore

class AlarmApp : Application() {
    // One shared store: two DataStores on the same file corrupt each other
    val store by lazy { AlarmStore.create(this) }
}
