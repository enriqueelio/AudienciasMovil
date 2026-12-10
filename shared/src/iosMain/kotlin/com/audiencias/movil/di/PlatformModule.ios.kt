package com.audiencias.movil.di

import com.audiencias.movil.data.local.DriverFactory
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    single { DriverFactory() }
}
