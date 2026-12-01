package com.plantpal.app.ui.history

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.plantpal.app.PlantPalApp
import com.plantpal.app.data.model.ScanHistory
import kotlinx.coroutines.launch

/**
 * HistoryViewModel: Exposes saved scan records from SQLite and provides delete operations.
 */
class HistoryViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as PlantPalApp
    private val repo = app.plantRepository

    val allScans: LiveData<List<ScanHistory>> = repo.getAllScans().asLiveData()

    fun deleteScan(scan: ScanHistory) {
        viewModelScope.launch {
            repo.deleteScan(scan)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repo.clearHistory()
        }
    }
}
