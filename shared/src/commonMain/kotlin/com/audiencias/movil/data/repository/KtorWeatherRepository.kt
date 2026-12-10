package com.audiencias.movil.data.repository

import com.audiencias.movil.data.remote.WeatherApi
import com.audiencias.movil.domain.model.Weather
import com.audiencias.movil.domain.model.weatherDescription
import com.audiencias.movil.domain.repository.WeatherRepository

/**
 * Consume Open-Meteo y mapea la respuesta al modelo de dominio.
 * Coordenadas fijas: Cochabamba (-17.39, -66.16).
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
        const val CITY = "Cochabamba"
        const val LATITUDE = -17.39
        const val LONGITUDE = -66.16
    }
}
