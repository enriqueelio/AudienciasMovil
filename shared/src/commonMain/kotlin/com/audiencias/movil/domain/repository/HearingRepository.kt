package com.audiencias.movil.domain.repository

import com.audiencias.movil.domain.model.Hearing
import kotlinx.coroutines.flow.Flow

/**
 * Contrato de acceso a las audiencias. Todos los cambios en la base de datos
 * se emiten de forma reactiva a través de [Flow].
 */
interface HearingRepository {
    /** Emite la lista completa cada vez que cambia la base de datos. */
    fun getAllHearings(): Flow<List<Hearing>>

    /** Emite las audiencias que coinciden con [query] y con [statusFilter]. */
    fun searchHearings(query: String, statusFilter: String? = null): Flow<List<Hearing>>

    suspend fun getHearingById(id: String): Hearing?

    /** Inserta la audiencia o la reemplaza si ya existe una con el mismo id. */
    suspend fun insertHearing(hearing: Hearing)

    suspend fun deleteHearing(id: String)
}
