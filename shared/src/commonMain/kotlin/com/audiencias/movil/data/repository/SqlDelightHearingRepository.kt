package com.audiencias.movil.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.audiencias.movil.database.AudienciasDatabase
import com.audiencias.movil.database.HearingEntity
import com.audiencias.movil.domain.model.Hearing
import com.audiencias.movil.domain.model.HearingStatus
import com.audiencias.movil.domain.repository.HearingRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Implementación respaldada por SQLite mediante SQLDelight.
 * Las consultas se exponen como [Flow] y se ejecutan en [Dispatchers.IO].
 */
class SqlDelightHearingRepository(database: AudienciasDatabase) : HearingRepository {

    private val queries = database.hearingQueries

    override fun getAllHearings(): Flow<List<Hearing>> =
        queries.selectAll()
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { entities -> entities.map { it.toDomain() } }

    override fun searchHearings(query: String, statusFilter: String?): Flow<List<Hearing>> =
        queries.searchHearings(
            query = query.trim(),
            status = statusFilter?.takeUnless { it == HearingStatus.ALL },
        )
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { entities -> entities.map { it.toDomain() } }

    override suspend fun getHearingById(id: String): Hearing? =
        withContext(Dispatchers.IO) {
            queries.selectById(id).executeAsOneOrNull()?.toDomain()
        }

    override suspend fun insertHearing(hearing: Hearing) {
        withContext(Dispatchers.IO) {
            queries.insertHearing(
                id = hearing.id,
                code = hearing.code,
                court = hearing.court,
                dateTime = hearing.dateTime,
                location = hearing.location,
                status = hearing.status,
            )
        }
    }

    override suspend fun deleteHearing(id: String) {
        withContext(Dispatchers.IO) {
            queries.deleteHearing(id)
        }
    }
}

/** Convierte una fila de la base de datos al modelo de dominio. */
private fun HearingEntity.toDomain(): Hearing = Hearing(
    id = id,
    code = code,
    court = court,
    dateTime = dateTime,
    location = location,
    status = status,
)
