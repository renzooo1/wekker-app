package io.github.renzooo1.alarm.ring

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SoftenOnTapTest {
    @Test
    fun getsLoudAgainTenSecondsAfterTheLastTap() = runTest {
        val taps = MutableSharedFlow<Unit>()
        var soft = false
        backgroundScope.launch { softenOnTap(taps) { soft = it } }
        runCurrent()

        fun after(millis: Long): Boolean {
            advanceTimeBy(millis)
            runCurrent()
            return soft
        }

        taps.emit(Unit)
        assertEquals(true, after(9_000))
        taps.emit(Unit)
        assertEquals(true, after(9_000))
        assertEquals(false, after(1_000))
        taps.emit(Unit)
        assertEquals(true, after(0))
    }
}
