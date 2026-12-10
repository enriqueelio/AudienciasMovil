package com.audiencias.movil.di

import com.audiencias.movil.data.local.DriverFactory
import com.audiencias.movil.data.local.createDatabase
import com.audiencias.movil.database.AudienciasDatabase
import org.koin.dsl.module

val databaseModule = module {
    single<AudienciasDatabase> { createDatabase(get<DriverFactory>()) }
}
