package com.uolimzhanov.takeyourpill.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pharmacies")
data class PharmacyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val address: String,
    val phone: String,
    val mapsUrl: String,
    val lastPrice: Double
)
