package com.musiccatalog.routes

import com.musiccatalog.models.*
import com.musiccatalog.services.ArtistaService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.artistasRoutes() {
    route("/api/artistas") {

        get {
            val artistas = ArtistaService.getAll()
            call.respond(ApiResponse(
                success = true,
                data = artistas,
                count = artistas.size
            ))
        }

        get("/{id}") {
            val id = call.parameters["id"] ?: return@get call.respond(
                HttpStatusCode.BadRequest,
                ApiResponse<ArtistaResponse>(
                    success = false,
                    message = "ID no proporcionado"
                )
            )

            val artista = ArtistaService.getById(id)
            if (artista == null) {
                call.respond(
                    HttpStatusCode.NotFound,
                    ApiResponse<ArtistaResponse>(
                        success = false,
                        message = "Artista no encontrado"
                    )
                )
            } else {
                call.respond(ApiResponse(
                    success = true,
                    data = artista
                ))
            }
        }

        post {
            val request = call.receive<ArtistaRequest>()

            if (request.name.isBlank()) {
                return@post call.respond(
                    HttpStatusCode.BadRequest,
                    ApiResponse<ArtistaResponse>(
                        success = false,
                        message = "El nombre del artista es obligatorio"
                    )
                )
            }

            val artista = ArtistaService.create(request)
            call.respond(HttpStatusCode.Created, ApiResponse(
                success = true,
                message = "Artista creado exitosamente",
                data = artista
            ))
        }

        put("/{id}") {
            val id = call.parameters["id"] ?: return@put call.respond(
                HttpStatusCode.BadRequest,
                ApiResponse<ArtistaResponse>(
                    success = false,
                    message = "ID no proporcionado"
                )
            )

            val request = call.receive<ArtistaRequest>()
            val artista = ArtistaService.update(id, request)

            if (artista == null) {
                call.respond(
                    HttpStatusCode.NotFound,
                    ApiResponse<ArtistaResponse>(
                        success = false,
                        message = "Artista no encontrado"
                    )
                )
            } else {
                call.respond(ApiResponse(
                    success = true,
                    message = "Artista actualizado exitosamente",
                    data = artista
                ))
            }
        }

        delete("/{id}") {
            val id = call.parameters["id"] ?: return@delete call.respond(
                HttpStatusCode.BadRequest,
                ApiResponse<ArtistaResponse>(
                    success = false,
                    message = "ID no proporcionado"
                )
            )

            val (deleted, albumCount) = ArtistaService.delete(id)

            if (!deleted && albumCount != null) {
                call.respond(
                    HttpStatusCode.Conflict,
                    ApiResponse<ArtistaResponse>(
                        success = false,
                        message = "No se puede eliminar el artista. Tiene $albumCount álbumes asociados. Elimine primero los álbumes.",
                        hasAlbums = true,
                        albumCount = albumCount
                    )
                )
            } else if (!deleted) {
                call.respond(
                    HttpStatusCode.NotFound,
                    ApiResponse<ArtistaResponse>(
                        success = false,
                        message = "Artista no encontrado"
                    )
                )
            } else {
                call.respond(ApiResponse<ArtistaResponse>(
                    success = true,
                    message = "Artista eliminado exitosamente"
                ))
            }
        }
    }
}