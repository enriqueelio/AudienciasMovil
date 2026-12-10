package com.audiencias.movil.presentation.weather

import com.audiencias.movil.domain.model.Weather

sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data class Success(val weather: Weather) : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}
