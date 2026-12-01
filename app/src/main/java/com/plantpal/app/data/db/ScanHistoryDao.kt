package com.plantpal.app.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.plantpal.app.data.model.ScanHistory
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Scan History table in SQLite.
 */
@Dao
interface ScanHistoryDao {

    @Insert
    suspend fun insert(scan: ScanHistory): Long

    @Delete
    suspend fun delete(scan: ScanHistory)

    @Query("SELECT * FROM scan_history ORDER BY timestamp DESC")
    fun getAllScans(): Flow<List<ScanHistory>>

    @Query("SELECT * FROM scan_history ORDER BY timestamp DESC LIMIT 5")
    fun getRecentScans(): Flow<List<ScanHistory>>

    @Query("SELECT * FROM scan_history WHERE id = :id LIMIT 1")
    suspend fun getScanById(id: Long): ScanHistory?

    @Query("DELETE FROM scan_history WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM scan_history")
    suspend fun clearAll()

    @Query("SELECT COUNT(*) FROM scan_history")
    suspend fun getCount(): Int
}
