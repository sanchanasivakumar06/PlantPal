package com.plantpal.app.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.plantpal.app.PlantPalApp
import com.plantpal.app.data.model.ScanHistory
import com.plantpal.app.network.WeatherResponse
import kotlinx.coroutines.launch

/**
 * HomeViewModel: Exposes microclimate weather and recent scan history to HomeFragment.
 */
class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as PlantPalApp
    private val weatherRepo = app.weatherRepository
    private val plantRepo = app.plantRepository

    val recentScans: LiveData<List<ScanHistory>> = plantRepo.getRecentScans().asLiveData()

    private val _weatherState = MutableLiveData<WeatherUiState>()
    val weatherState: LiveData<WeatherUiState> = _weatherState

    sealed class WeatherUiState {
        object Loading : WeatherUiState()
        data class Success(val response: WeatherResponse) : WeatherUiState()
        data class Error(val message: String) : WeatherUiState()
    }

    init {
        // Fetch microclimate with default coordinates (can be updated with location provider)
        loadWeather(28.6139, 77.2090)
    }

    fun loadWeather(lat: Double, lon: Double) {
        _weatherState.value = WeatherUiState.Loading
        viewModelScope.launch {
            val result = weatherRepo.getMicroclimate(lat, lon)
            result.fold(
                onSuccess = { response ->
                    _weatherState.value = WeatherUiState.Success(response)
                },
                onFailure = { error ->
                    _weatherState.value = WeatherUiState.Error(error.localizedMessage ?: "Offline")
                }
            )
        }
    }
}
