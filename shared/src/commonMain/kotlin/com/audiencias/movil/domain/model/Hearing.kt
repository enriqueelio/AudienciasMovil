package com.audiencias.movil.domain.model

/**
 * Audiencia judicial programada.
 *
 * [dateTime] se almacena en formato ISO-8601 (`2026-12-10T09:30`) para que
 * SQLite pueda ordenar cronológicamente; la capa de presentación la formatea.
 */
data class Hearing(
    val id: String,
    val code: String,
    val court: String,
    val dateTime: String,
    val location: String,
    val status: String,
)

/**
 * Estados procesales de una audiencia.
 */
object HearingStatus {
    const val ALL = "Todas"
    const val SCHEDULED = "Programada"
    const val IN_PROGRESS = "En Curso"
    const val FINISHED = "Finalizada"
    const val SUSPENDED = "Suspendida"

    val filters: List<String> = listOf(ALL, SCHEDULED, IN_PROGRESS, FINISHED, SUSPENDED)
}
