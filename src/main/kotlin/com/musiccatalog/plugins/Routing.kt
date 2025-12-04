package com.musiccatalog.plugins

import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import com.musiccatalog.routes.*

fun Application.configureRouting() {
    routing {
        get("/") {
            call.respond(mapOf(
                "message" to "API de Catálogo de Música - Ktor",
                "version" to "1.0.0",
                "endpoints" to mapOf(
                    "artistas" to "/api/artistas",
                    "albumes" to "/api/albumes",
                    "tracks" to "/api/tracks"
                )
            ))
        }

        artistasRoutes()
        albumesRoutes()
        tracksRoutes()
    }
}