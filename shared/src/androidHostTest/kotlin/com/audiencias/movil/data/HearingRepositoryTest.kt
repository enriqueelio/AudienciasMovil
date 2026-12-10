package com.audiencias.movil.data

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.audiencias.movil.data.repository.SqlDelightHearingRepository
import com.audiencias.movil.database.AudienciasDatabase
import com.audiencias.movil.domain.model.Hearing
import com.audiencias.movil.domain.model.HearingStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class HearingRepositoryTest {

    private lateinit var driver: SqlDriver
    private lateinit var repository: SqlDelightHearingRepository

    @BeforeTest
    fun setUp() {
        // Base SQLite en memoria: cada prueba empieza con una base limpia
        // que ya contiene las 6 audiencias del INSERT de Hearing.sq.
        driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        AudienciasDatabase.Schema.create(driver)
        repository = SqlDelightHearingRepository(AudienciasDatabase(driver))
    }

    @AfterTest
    fun tearDown() {
        driver.close()
    }

    @Test
    fun database_contains_sample_hearings() = runBlocking {
        val hearings = repository.getAllHearings().first()

        assertEquals(6, hearings.size)
    }

    @Test
    fun search_by_code_ignores_case() = runBlocking {
        val hearings = repository.searchHearings("cbb").first()

        assertEquals(
            listOf("AUD-2026-CBB-018", "AUD-2026-CBB-019", "AUD-2026-CBB-022"),
            hearings.map { it.code },
        )
    }

    @Test
    fun search_by_court() = runBlocking {
        val hearings = repository.searchHearings("familia").first()

        assertEquals(listOf("HEAR-002"), hearings.map { it.id })
    }

    @Test
    fun filter_by_status() = runBlocking {
        val hearings = repository.searchHearings("", HearingStatus.SCHEDULED).first()

        assertEquals(listOf("HEAR-001", "HEAR-003", "HEAR-006"), hearings.map { it.id })
    }

    @Test
    fun status_all_does_not_filter() = runBlocking {
        val hearings = repository.searchHearings("", HearingStatus.ALL).first()

        assertEquals(6, hearings.size)
    }

    @Test
    fun query_and_status_are_combined() = runBlocking {
        val hearings = repository.searchHearings("cochabamba", HearingStatus.SCHEDULED).first()

        assertEquals(listOf("HEAR-001", "HEAR-006"), hearings.map { it.id })
    }

    @Test
    fun insert_new_hearing() = runBlocking {
        val newHearing = Hearing(
            id = "HEAR-007",
            code = "AUD-2026-TJA-007",
            court = "Juzgado Público Civil 1º - Tarija",
            dateTime = "2026-12-13T09:00",
            location = "Presencial - Sala 1",
            status = HearingStatus.SCHEDULED,
        )

        repository.insertHearing(newHearing)

        assertEquals(7, repository.getAllHearings().first().size)
        assertEquals(newHearing, repository.getHearingById("HEAR-007"))
    }

    @Test
    fun insert_with_existing_id_replaces_hearing() = runBlocking {
        val updated = repository.getHearingById("HEAR-004")!!.copy(status = HearingStatus.SUSPENDED)

        repository.insertHearing(updated)

        assertEquals(6, repository.getAllHearings().first().size)
        assertEquals(HearingStatus.SUSPENDED, repository.getHearingById("HEAR-004")?.status)
    }

    @Test
    fun delete_hearing() = runBlocking {
        repository.deleteHearing("HEAR-001")

        assertEquals(5, repository.getAllHearings().first().size)
        assertNull(repository.getHearingById("HEAR-001"))
    }
}
