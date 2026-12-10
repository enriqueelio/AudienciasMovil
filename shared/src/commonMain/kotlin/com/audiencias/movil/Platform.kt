package com.audiencias.movil

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
