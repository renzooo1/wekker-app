package io.github.renzooo1.alarm.permissions

import android.app.AlarmManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import io.github.renzooo1.alarm.R

enum class MissingPermission(val message: Int) {
    EXACT_ALARMS(R.string.missing_exact_alarms),
    NOTIFICATIONS(R.string.missing_notifications),
    FULL_SCREEN(R.string.missing_full_screen);

    fun settings(context: Context): Intent {
        val app = Uri.fromParts("package", context.packageName, null)
        return when (this) {
            EXACT_ALARMS -> Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, app)
            NOTIFICATIONS -> Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            FULL_SCREEN -> if (Build.VERSION.SDK_INT >= 34) {
                Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, app)
            } else {
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, app)
            }
        }
    }

    companion object {
        // Most important first: without exact alarms nothing rings at all
        fun first(context: Context): MissingPermission? {
            val notifications = context.getSystemService(NotificationManager::class.java)
            return when {
                !context.getSystemService(AlarmManager::class.java).canScheduleExactAlarms() -> EXACT_ALARMS
                !notifications.areNotificationsEnabled() -> NOTIFICATIONS
                Build.VERSION.SDK_INT >= 34 && !notifications.canUseFullScreenIntent() -> FULL_SCREEN
                else -> null
            }
        }
    }
}
