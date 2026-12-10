package com.audiencias.movil

import android.app.Application
import com.audiencias.movil.di.initKoin
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger

class AudienciasApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidLogger()
            androidContext(this@AudienciasApplication)
        }
    }
}
