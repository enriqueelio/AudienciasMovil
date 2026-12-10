package com.audiencias.movil.domain.repository

import com.audiencias.movil.domain.model.Weather

interface WeatherRepository {
    /** Obtiene el clima actual desde la API pública. */
    suspend fun getCurrentWeather(): Weather
}
