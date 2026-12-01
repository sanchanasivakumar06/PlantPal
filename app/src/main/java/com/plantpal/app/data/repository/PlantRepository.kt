package com.plantpal.app.data.repository

import com.plantpal.app.data.db.PlantDatabase
import com.plantpal.app.data.model.PlantDetails
import com.plantpal.app.data.model.ScanHistory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

/**
 * PlantRepository: Single source of truth for botanical knowledge base and scan history.
 * Decouples ViewModel and UI layers from database implementation.
 */
class PlantRepository(private val database: PlantDatabase) {

    private val detailsDao = database.plantDetailsDao()
    private val historyDao = database.scanHistoryDao()

    suspend fun getPlantDetails(classKey: String): PlantDetails? = withContext(Dispatchers.IO) {
        detailsDao.getByClassKey(classKey)
    }

    fun getAllDetails(): Flow<List<PlantDetails>> = detailsDao.getAllDetails()

    fun getDetailsByType(type: String): Flow<List<PlantDetails>> = detailsDao.getByType(type)

    fun searchDetails(query: String): Flow<List<PlantDetails>> = detailsDao.searchDetails(query)

    suspend fun saveScan(scan: ScanHistory): Long = withContext(Dispatchers.IO) {
        historyDao.insert(scan)
    }

    fun getAllScans(): Flow<List<ScanHistory>> = historyDao.getAllScans()

    fun getRecentScans(): Flow<List<ScanHistory>> = historyDao.getRecentScans()

    suspend fun getScanById(id: Long): ScanHistory? = withContext(Dispatchers.IO) {
        historyDao.getScanById(id)
    }

    suspend fun deleteScan(scan: ScanHistory) = withContext(Dispatchers.IO) {
        historyDao.delete(scan)
    }

    suspend fun deleteScanById(id: Long) = withContext(Dispatchers.IO) {
        historyDao.deleteById(id)
    }

    suspend fun clearHistory() = withContext(Dispatchers.IO) {
        historyDao.clearAll()
    }
}
