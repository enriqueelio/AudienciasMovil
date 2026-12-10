package com.audiencias.movil.di

import org.koin.core.module.Module

/** Dependencias específicas de cada plataforma (por ejemplo, la DriverFactory). */
expect val platformModule: Module
