package com.audiencias.movil.di

import com.audiencias.movil.data.repository.SqlDelightHearingRepository
import com.audiencias.movil.domain.repository.HearingRepository
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val repositoryModule = module {
    singleOf(::SqlDelightHearingRepository) bind HearingRepository::class
}
