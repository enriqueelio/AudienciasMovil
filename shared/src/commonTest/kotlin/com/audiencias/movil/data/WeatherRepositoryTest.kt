package com.audiencias.movil.data

import com.audiencias.movil.data.remote.WeatherApi
import com.audiencias.movil.data.repository.KtorWeatherRepository
import com.audiencias.movil.domain.model.weatherDescription
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

class WeatherRepositoryTest {

    @Test
    fun parses_current_weather_from_open_meteo() = runBlocking {
        val engine = MockEngine { request ->
            assertEquals("api.open-meteo.com", request.url.host)
            assertEquals("-17.39", request.url.parameters["latitude"])
            assertEquals("-66.16", request.url.parameters["longitude"])
            respond(
                content = """{"current_weather":{"temperature":18.5,"windspeed":7.2,"weathercode":3,"is_day":1}}""",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val client = HttpClient(engine) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }

        val weather = KtorWeatherRepository(WeatherApi(client)).getCurrentWeather()

        assertEquals("Cochabamba", weather.city)
        assertEquals(18.5, weather.temperatureCelsius)
        assertEquals(7.2, weather.windSpeedKmh)
        assertEquals(3, weather.weatherCode)
        assertEquals("Nublado", weather.description)
        client.close()
    }

    @Test
    fun unknown_weather_code_has_default_description() {
        assertEquals("Sin datos", weatherDescription(123))
        assertEquals("Tormenta eléctrica", weatherDescription(95))
    }
}
