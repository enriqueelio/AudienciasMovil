package com.audiencias.movil.presentation.util

/**
 * Convierte `2026-12-10T09:30` en `10/12/2026 09:30`.
 * Si el formato no es el esperado, devuelve el valor original.
 */
fun formatHearingDateTime(isoDateTime: String): String {
    val parts = isoDateTime.split("T")
    if (parts.size != 2) return isoDateTime

    val date = parts[0].split("-")
    if (date.size != 3) return isoDateTime

    val time = parts[1].split(":").take(2).joinToString(":")
    return "${date[2]}/${date[1]}/${date[0]} $time"
}
