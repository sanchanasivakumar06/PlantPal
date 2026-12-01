package com.plantpal.app.data.repository

import android.util.Log
import com.plantpal.app.network.CurrentUnitsAndData
import com.plantpal.app.network.RetrofitClient
import com.plantpal.app.network.WeatherResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Repository managing microclimate data from Open-Meteo.
 * Gracefully handles offline / airplane mode without throwing uncaught exceptions.
 */
class WeatherRepository {

    private val weatherApi = RetrofitClient.weatherApi

    // Cached state in memory
    private var lastKnownWeather: WeatherResponse? = null

    suspend fun getMicroclimate(latitude: Double, longitude: Double): Result<WeatherResponse> = withContext(Dispatchers.IO) {
        try {
            val response = weatherApi.getMicroclimate(latitude, longitude)
            lastKnownWeather = response
            Result.success(response)
        } catch (e: Exception) {
            Log.w("WeatherRepository", "Microclimate network call failed (offline/airplane mode): ${e.message}")
            if (lastKnownWeather != null) {
                Result.success(lastKnownWeather!!)
            } else {
                // Graceful fallback with typical ambient readings
                val fallback = WeatherResponse(
                    latitude = latitude,
                    longitude = longitude,
                    current = CurrentUnitsAndData(
                        temperature = 24.0,
                        relativeHumidity = 55.0
                    )
                )
                Result.failure(e)
            }
        }
    }
}
