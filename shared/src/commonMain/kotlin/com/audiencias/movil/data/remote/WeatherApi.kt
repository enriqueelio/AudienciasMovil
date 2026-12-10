package com.audiencias.movil.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

/** Cliente de la API pública Open-Meteo (sin API key). */
class WeatherApi(private val client: HttpClient) {

    suspend fun getCurrentWeather(latitude: Double, longitude: Double): OpenMeteoResponse =
        client.get(BASE_URL) {
            parameter("latitude", latitude)
            parameter("longitude", longitude)
            parameter("current_weather", true)
        }.body()

    private companion object {
        const val BASE_URL = "https://api.open-meteo.com/v1/forecast"
    }
}
