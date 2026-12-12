package com.audiencias.movil.data.repository

import com.audiencias.movil.data.remote.WeatherApi
import com.audiencias.movil.domain.model.Weather
import com.audiencias.movil.domain.model.weatherDescription
import com.audiencias.movil.domain.repository.WeatherRepository

/**
 * Consume Open-Meteo y mapea la respuesta al modelo de dominio.
 * Coordenadas fijas: Trinidad, Beni (-14.83, -64.9).
 */
class KtorWeatherRepository(private val api: WeatherApi) : WeatherRepository {

    override suspend fun getCurrentWeather(): Weather {
        val current = api.getCurrentWeather(LATITUDE, LONGITUDE).currentWeather
        return Weather(
            city = CITY,
            temperatureCelsius = current.temperature,
            windSpeedKmh = current.windSpeed,
            weatherCode = current.weatherCode,
            description = weatherDescription(current.weatherCode),
        )
    }

    private companion object {
        const val CITY = "Trinidad"
        const val LATITUDE = -14.83
        const val LONGITUDE = -64.9
    }
}
