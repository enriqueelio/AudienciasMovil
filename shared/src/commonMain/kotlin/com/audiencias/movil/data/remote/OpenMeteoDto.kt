package com.audiencias.movil.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Respuesta de Open-Meteo para `current_weather=true`. */
@Serializable
data class OpenMeteoResponse(
    @SerialName("current_weather") val currentWeather: CurrentWeatherDto,
)

@Serializable
data class CurrentWeatherDto(
    val temperature: Double,
    @SerialName("windspeed") val windSpeed: Double,
    @SerialName("weathercode") val weatherCode: Int,
    @SerialName("is_day") val isDay: Int = 1,
)
