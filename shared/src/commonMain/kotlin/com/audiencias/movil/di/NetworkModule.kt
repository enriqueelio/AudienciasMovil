package com.audiencias.movil.di

import com.audiencias.movil.data.remote.WeatherApi
import com.audiencias.movil.data.repository.KtorWeatherRepository
import com.audiencias.movil.domain.repository.WeatherRepository
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val networkModule = module {
    single {
        HttpClient {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
            install(HttpTimeout) {
                requestTimeoutMillis = 10_000
                connectTimeoutMillis = 10_000
                socketTimeoutMillis = 10_000
            }
        }
    }
    single { WeatherApi(get()) }
    singleOf(::KtorWeatherRepository) bind WeatherRepository::class
}
