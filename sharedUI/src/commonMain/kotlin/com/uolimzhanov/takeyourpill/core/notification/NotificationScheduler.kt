package com.uolimzhanov.takeyourpill.core.notification

interface NotificationScheduler {
    /**
     * Schedules an exact alarm notification.
     * @param scheduleId ID from the `schedules` table — used as alarm request code and for data lookup
     * @param medicineId ID of the medicine to display in the notification
     * @param remindTimeMillis Absolute epoch millis when the notification should fire
     */
    fun schedule(scheduleId: Long, medicineId: Long, remindTimeMillis: Long)

    /** Cancels a previously scheduled notification. */
    fun cancel(scheduleId: Long)

    /**
     * Reschedules the notification to fire [delayMillis] ms from now.
     * Default: 15 minutes (used by "Remind me later" button).
     */
    fun reschedule(scheduleId: Long, delayMillis: Long = 15 * 60 * 1000L)
}

expect fun createNotificationScheduler(context: Any?): NotificationScheduler
