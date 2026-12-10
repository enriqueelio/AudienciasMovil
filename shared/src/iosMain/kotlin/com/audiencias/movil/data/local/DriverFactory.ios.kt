package com.audiencias.movil.data.local

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.audiencias.movil.database.AudienciasDatabase

actual class DriverFactory {
    actual fun createDriver(): SqlDriver =
        NativeSqliteDriver(AudienciasDatabase.Schema, DATABASE_NAME)
}
