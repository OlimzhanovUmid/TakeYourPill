package com.uolimzhanov.takeyourpill.core.database

import androidx.room.RoomDatabase

expect fun getDatabaseBuilder(ctx: Any?): RoomDatabase.Builder<AppDatabase>
