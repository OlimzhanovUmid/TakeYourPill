package com.uolimzhanov.takeyourpill.core.database

import androidx.room.Room
import androidx.room.RoomDatabase
import com.uolimzhanov.takeyourpill.core.AppContext

actual fun getDatabaseBuilder(): RoomDatabase.Builder<AppDatabase> {
    val appContext = AppContext.get()
    val dbFile = appContext.getDatabasePath("takeyourpill.db")
    return Room.databaseBuilder<AppDatabase>(
        context = appContext,
        name = dbFile.absolutePath
    )
}
