package com.audiencias.movil.presentation.util

import kotlin.test.Test
import kotlin.test.assertEquals

class DateFormatTest {

    @Test
    fun formats_iso_date_time() {
        assertEquals("10/12/2026 09:30", formatHearingDateTime("2026-12-10T09:30"))
        assertEquals("01/01/2027 00:05", formatHearingDateTime("2027-01-01T00:05"))
    }

    @Test
    fun keeps_unexpected_format() {
        assertEquals("sin-fecha", formatHearingDateTime("sin-fecha"))
        assertEquals("2026-12", formatHearingDateTime("2026-12"))
    }
}
