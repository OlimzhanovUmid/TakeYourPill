package com.uolimzhanov.takeyourpill.core.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PharmacyDao {
    @Query("SELECT * FROM pharmacies ORDER BY name ASC")
    fun getAllPharmacies(): Flow<List<PharmacyEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(pharmacy: PharmacyEntity): Long

    @Update
    suspend fun update(pharmacy: PharmacyEntity)

    @Delete
    suspend fun delete(pharmacy: PharmacyEntity)
}
