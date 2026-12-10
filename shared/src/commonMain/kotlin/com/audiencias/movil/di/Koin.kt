package com.audiencias.movil.di

import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.includes

/**
 * Inicia Koin con todos los módulos de la app.
 * Android lo llama desde AudienciasApplication (pasando el Context)
 * y iOS desde iOSApp.swift.
 */
fun initKoin(configuration: KoinAppDeclaration? = null) {
    startKoin {
        includes(configuration)
        modules(
            platformModule,
            databaseModule,
            repositoryModule,
            networkModule,
            appModule,
        )
    }
}
