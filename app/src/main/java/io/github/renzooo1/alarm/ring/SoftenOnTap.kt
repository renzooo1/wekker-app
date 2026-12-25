package io.github.renzooo1.alarm.ring

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest

private const val SOFT_MILLIS = 10_000L

// collectLatest restarts the 10 seconds with every tap. Someone who falls asleep hears it get loud again
suspend fun softenOnTap(taps: Flow<Unit>, setSoft: (Boolean) -> Unit) = taps.collectLatest {
    setSoft(true)
    delay(SOFT_MILLIS)
    setSoft(false)
}
