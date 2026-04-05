package com.uolimzhanov.takeyourpill.di

import org.koin.core.module.Module

/**
 * Central assembly of all Koin modules.
 * Feature-developer agents add their modules here (medicineModule, scheduleModule, etc.).
 */
fun appModules(): List<Module> = listOf(
    databaseModule,
    notificationModule,
    repositoryModule,
    viewModelModule
)
