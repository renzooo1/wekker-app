package io.github.renzooo1.alarm.ring

import android.media.AudioAttributes
import android.media.AudioManager
import androidx.test.platform.app.InstrumentationRegistry
import io.github.renzooo1.alarm.AlarmApp
import io.github.renzooo1.alarm.data.Alarm
import java.time.LocalTime
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Test

class RingTest {
    private val app = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as AlarmApp
    private val audio = app.getSystemService(AudioManager::class.java)

    private val alarmSound: Boolean
        get() = audio.activePlaybackConfigurations.any {
            it.audioAttributes.usage == AudioAttributes.USAGE_ALARM
        }

    private fun waitFor(seconds: Int, condition: () -> Boolean): Boolean {
        repeat(seconds * 10) {
            if (condition()) return true
            Thread.sleep(100)
        }
        return condition()
    }

    @After
    fun cleanUp() = RingService.stop(app)

    @Test
    fun ringsAtTheChosenMinuteAndStops() {
        val time = LocalTime.now().plusMinutes(1)
        val alarm = runBlocking {
            app.alarms.save(Alarm(hour = time.hour, minute = time.minute, days = emptySet()))
        }
        assertTrue("does not ring", waitFor(75) { RingService.ringing.value?.alarm?.id == alarm.id })
        assertTrue("no sound", waitFor(5) { alarmSound })
        assertTrue("too early", LocalTime.now() >= alarm.time)
        RingService.stop(app)
        assertTrue("keeps ringing", waitFor(5) { !alarmSound && RingService.ringing.value == null })
        runBlocking { app.alarms.delete(alarm.id) }
    }

    @Test
    fun ringsAgainAfterSnoozing() {
        val alarm = runBlocking {
            app.alarms.save(Alarm(days = emptySet(), snoozeMinutes = 1)).also { app.alarms.snooze(it) }
        }
        assertTrue("does not ring", waitFor(75) { RingService.ringing.value?.alarm?.id == alarm.id })
        assertTrue("wrong count", RingService.ringing.value?.snoozes == 1)
        runBlocking { app.alarms.delete(alarm.id) }
    }
}
