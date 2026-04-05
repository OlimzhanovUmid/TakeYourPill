package com.uolimzhanov.takeyourpill.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medicines")
data class MedicineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val manufacturer: String,
    val form: String,
    val currentQuantity: Double,
    val minThreshold: Double
)
