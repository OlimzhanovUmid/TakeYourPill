package com.uolimzhanov.takeyourpill.core.notification

import android.content.Context

actual fun createNotificationScheduler(context: Any?): NotificationScheduler =
    AndroidNotificationScheduler(context as Context)

class AndroidNotificationScheduler(private val context: Context) : NotificationScheduler {
    override fun schedule(scheduleId: Long, medicineId: Long, remindTimeMillis: Long) {
        // TODO: feature-developer #4 — implement via AlarmManager.setExactAndAllowWhileIdle
        // Requires SCHEDULE_EXACT_ALARM permission declared in AndroidManifest
    }

    override fun cancel(scheduleId: Long) {
        // TODO: feature-developer #4 — cancel PendingIntent matching scheduleId
    }

    override fun reschedule(scheduleId: Long, delayMillis: Long) {
        // TODO: feature-developer #4 — cancel then schedule at System.currentTimeMillis() + delayMillis
    }
}
