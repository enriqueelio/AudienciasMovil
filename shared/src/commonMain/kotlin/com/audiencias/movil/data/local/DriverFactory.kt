package com.audiencias.movil.data.local

import app.cash.sqldelight.db.SqlDriver
import com.audiencias.movil.database.AudienciasDatabase

/**
 * Crea el driver de SQLite según la plataforma.
 * Android necesita un Context; iOS no necesita parámetros.
 */
expect class DriverFactory {
    fun createDriver(): SqlDriver
}

internal const val DATABASE_NAME = "audiencias.db"

fun createDatabase(driverFactory: DriverFactory): AudienciasDatabase =
    AudienciasDatabase(driverFactory.createDriver())
