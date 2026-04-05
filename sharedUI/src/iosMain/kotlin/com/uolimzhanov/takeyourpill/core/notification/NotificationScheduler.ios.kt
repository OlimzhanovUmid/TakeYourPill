package com.uolimzhanov.takeyourpill.core.notification

actual fun createNotificationScheduler(context: Any?): NotificationScheduler =
    IosNotificationScheduler()

class IosNotificationScheduler : NotificationScheduler {
    override fun schedule(scheduleId: Long, medicineId: Long, remindTimeMillis: Long) {
        // TODO: feature-developer #4 — implement via UNUserNotificationCenter.addNotificationRequest
    }

    override fun cancel(scheduleId: Long) {
        // TODO: feature-developer #4 — removeDeliveredNotifications + removePendingNotificationRequests
    }

    override fun reschedule(scheduleId: Long, delayMillis: Long) {
        // TODO: feature-developer #4 — cancel then schedule with new trigger time
    }
}
