package com.musiccatalog

import io.ktor.server.application.*
import com.musiccatalog.plugins.*

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.module() {
    configureDatabase()
    configureSerialization()
    configureRouting()
    configureHTTP()
    configureMonitoring()
}