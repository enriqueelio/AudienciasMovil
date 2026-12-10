package com.audiencias.movil.di

import com.audiencias.movil.presentation.weather.WeatherViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/**
 * ViewModels y casos de uso de la capa de presentación.
 */
val appModule = module {
    viewModelOf(::WeatherViewModel)
}
