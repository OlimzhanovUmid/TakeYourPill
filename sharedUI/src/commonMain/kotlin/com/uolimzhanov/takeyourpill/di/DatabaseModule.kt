package com.uolimzhanov.takeyourpill.di

import com.uolimzhanov.takeyourpill.core.database.AppDatabase
import com.uolimzhanov.takeyourpill.core.database.getDatabaseBuilder
import org.koin.dsl.module

val databaseModule = module {
    single<AppDatabase> {
        getDatabaseBuilder(getOrNull()).build()
    }
    single { get<AppDatabase>().medicineDao() }
    single { get<AppDatabase>().scheduleDao() }
    single { get<AppDatabase>().pharmacyDao() }
}
