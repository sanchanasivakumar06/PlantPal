package com.plantpal.app.network

import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit interface for Open-Meteo Weather API.
 * Free, non-commercial public API, requires zero API keys.
 * Corrected endpoint parameters: includes both temperature_2m and relative_humidity_2m.
 */
interface WeatherApi {

    @GET("v1/forecast")
    suspend fun getMicroclimate(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m"
    ): WeatherResponse
}
