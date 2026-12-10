package com.audiencias.movil.domain.model

/** Clima actual de una ciudad, ya mapeado desde la API. */
data class Weather(
    val city: String,
    val temperatureCelsius: Double,
    val windSpeedKmh: Double,
    val weatherCode: Int,
    val description: String,
)
