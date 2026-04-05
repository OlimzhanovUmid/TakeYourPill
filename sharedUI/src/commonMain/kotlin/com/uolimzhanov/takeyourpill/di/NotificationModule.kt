package com.uolimzhanov.takeyourpill.di

import com.uolimzhanov.takeyourpill.core.notification.NotificationScheduler
import com.uolimzhanov.takeyourpill.core.notification.createNotificationScheduler
import org.koin.dsl.module

val notificationModule = module {
    single<NotificationScheduler> { createNotificationScheduler(getOrNull()) }
}
