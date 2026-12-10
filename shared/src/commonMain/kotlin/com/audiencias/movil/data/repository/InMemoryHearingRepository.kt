package com.audiencias.movil.data.repository

import com.audiencias.movil.domain.model.Hearing
import com.audiencias.movil.domain.model.HearingStatus
import com.audiencias.movil.domain.repository.HearingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * Repositorio en memoria: útil para previews y pruebas sin base de datos.
 * Los datos se pierden al cerrar la app.
 */
class InMemoryHearingRepository(
    initialHearings: List<Hearing> = sampleHearings,
) : HearingRepository {

    private val hearings = MutableStateFlow(initialHearings)

    override fun getAllHearings(): Flow<List<Hearing>> = hearings.asStateFlow()

    override fun searchHearings(query: String, statusFilter: String?): Flow<List<Hearing>> {
        val normalizedQuery = query.trim()
        val applyStatus = statusFilter != null && statusFilter != HearingStatus.ALL

        return hearings.map { list ->
            list.filter { hearing ->
                val matchesQuery = normalizedQuery.isEmpty() ||
                    hearing.code.contains(normalizedQuery, ignoreCase = true) ||
                    hearing.court.contains(normalizedQuery, ignoreCase = true) ||
                    hearing.location.contains(normalizedQuery, ignoreCase = true)
                val matchesStatus = !applyStatus || hearing.status.equals(statusFilter, ignoreCase = true)
                matchesQuery && matchesStatus
            }
        }
    }

    override suspend fun getHearingById(id: String): Hearing? =
        hearings.value.find { it.id == id }

    override suspend fun insertHearing(hearing: Hearing) {
        hearings.update { list ->
            if (list.any { it.id == hearing.id }) {
                list.map { if (it.id == hearing.id) hearing else it }
            } else {
                list + hearing
            }
        }
    }

    override suspend fun deleteHearing(id: String) {
        hearings.update { list -> list.filterNot { it.id == id } }
    }

    companion object {
        val sampleHearings: List<Hearing> = listOf(
            Hearing(
                id = "HEAR-001",
                code = "AUD-2026-CBB-018",
                court = "Juzgado Público Civil 2º - Cochabamba",
                dateTime = "2026-12-10T09:30",
                location = "Presencial - Sala 3",
                status = HearingStatus.SCHEDULED,
            ),
            Hearing(
                id = "HEAR-002",
                code = "AUD-2026-CBB-019",
                court = "Juzgado Público de Familia 1º - Cochabamba",
                dateTime = "2026-12-10T11:00",
                location = "Virtual - Sala 2",
                status = HearingStatus.IN_PROGRESS,
            ),
            Hearing(
                id = "HEAR-003",
                code = "AUD-2026-LPZ-045",
                court = "Tribunal de Sentencia Penal 3º - La Paz",
                dateTime = "2026-12-11T08:15",
                location = "Presencial - Sala 1",
                status = HearingStatus.SCHEDULED,
            ),
        )
    }
}
