package com.plantpal.app.network

import com.google.gson.annotations.SerializedName

/**
 * Data models for the corrected Open-Meteo microclimate weather response.
 *
 * NOTE: Using the modern "current" endpoint rather than deprecated "current_weather",
 * because "current_weather=true" omits relative_humidity_2m which is critical for
 * fungal spore germination risk warnings (> 80% humidity).
 */
data class WeatherResponse(
    @SerializedName("latitude")
    val latitude: Double,

    @SerializedName("longitude")
    val longitude: Double,

    @SerializedName("current")
    val current: CurrentUnitsAndData? = null
)

data class CurrentUnitsAndData(
    @SerializedName("time")
    val time: String? = null,

    @SerializedName("temperature_2m")
    val temperature: Double = 0.0,

    @SerializedName("relative_humidity_2m")
    val relativeHumidity: Double = 0.0
) {
    val isHighFungalRisk: Boolean
        get() = relativeHumidity >= 80.0
}
