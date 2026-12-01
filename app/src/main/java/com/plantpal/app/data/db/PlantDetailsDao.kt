package com.plantpal.app.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.plantpal.app.data.model.PlantDetails
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Plant Knowledge Base table in SQLite.
 */
@Dao
interface PlantDetailsDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(details: List<PlantDetails>)

    @Query("SELECT * FROM plant_details WHERE class_key = :classKey LIMIT 1")
    suspend fun getByClassKey(classKey: String): PlantDetails?

    @Query("SELECT * FROM plant_details ORDER BY crop ASC, name ASC")
    fun getAllDetails(): Flow<List<PlantDetails>>

    @Query("SELECT * FROM plant_details WHERE type = :type ORDER BY name ASC")
    fun getByType(type: String): Flow<List<PlantDetails>>

    @Query("SELECT * FROM plant_details WHERE crop = :crop ORDER BY name ASC")
    fun getByCrop(crop: String): Flow<List<PlantDetails>>

    @Query("SELECT * FROM plant_details WHERE name LIKE '%' || :query || '%' OR crop LIKE '%' || :query || '%' OR symptoms LIKE '%' || :query || '%' ORDER BY name ASC")
    fun searchDetails(query: String): Flow<List<PlantDetails>>

    @Query("SELECT COUNT(*) FROM plant_details")
    suspend fun getCount(): Int
}
