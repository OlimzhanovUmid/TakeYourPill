package com.uolimzhanov.takeyourpill.core.database

import androidx.room.Room
import androidx.room.RoomDatabase
import platform.Foundation.NSHomeDirectory

actual fun getDatabaseBuilder(ctx: Any?): RoomDatabase.Builder<AppDatabase> {
    val dbFilePath = NSHomeDirectory() + "/Documents/takeyourpill.db"
    return Room.databaseBuilder<AppDatabase>(name = dbFilePath)
}
