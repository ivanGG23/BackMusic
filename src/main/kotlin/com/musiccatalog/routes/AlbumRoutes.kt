package com.musiccatalog.routes

import com.musiccatalog.models.*
import com.musiccatalog.services.AlbumService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.albumesRoutes() {
    route("/api/albumes") {

        get {
            val albumes = AlbumService.getAll()
            call.respond(ApiResponse(
                success = true,
                data = albumes,
                count = albumes.size
            ))
        }

        get("/{id}") {
            val id = call.parameters["id"] ?: return@get call.respond(
                HttpStatusCode.BadRequest,
                ApiResponse<AlbumResponse>(
                    success = false,
                    message = "ID no proporcionado"
                )
            )

            val album = AlbumService.getById(id)
            if (album == null) {
                call.respond(
                    HttpStatusCode.NotFound,
                    ApiResponse<AlbumResponse>(
                        success = false,
                        message = "Álbum no encontrado"
                    )
                )
            } else {
                call.respond(ApiResponse(
                    success = true,
                    data = album
                ))
            }
        }

        post {
            val request = call.receive<AlbumRequest>()

            if (request.title.isBlank()) {
                return@post call.respond(
                    HttpStatusCode.BadRequest,
                    ApiResponse<AlbumResponse>(
                        success = false,
                        message = "El título del álbum es obligatorio"
                    )
                )
            }

            val album = AlbumService.create(request)
            if (album == null) {
                call.respond(
                    HttpStatusCode.NotFound,
                    ApiResponse<AlbumResponse>(
                        success = false,
                        message = "El artista especificado no existe"
                    )
                )
            } else {
                call.respond(HttpStatusCode.Created, ApiResponse(
                    success = true,
                    message = "Álbum creado exitosamente",
                    data = album
                ))
            }
        }

        put("/{id}") {
            val id = call.parameters["id"] ?: return@put call.respond(
                HttpStatusCode.BadRequest,
                ApiResponse<AlbumResponse>(
                    success = false,
                    message = "ID no proporcionado"
                )
            )

            val request = call.receive<AlbumRequest>()
            val album = AlbumService.update(id, request)

            if (album == null) {
                call.respond(
                    HttpStatusCode.NotFound,
                    ApiResponse<AlbumResponse>(
                        success = false,
                        message = "Álbum no encontrado o artista especificado no existe"
                    )
                )
            } else {
                call.respond(ApiResponse(
                    success = true,
                    message = "Álbum actualizado exitosamente",
                    data = album
                ))
            }
        }

        delete("/{id}") {
            val id = call.parameters["id"] ?: return@delete call.respond(
                HttpStatusCode.BadRequest,
                ApiResponse<AlbumResponse>(
                    success = false,
                    message = "ID no proporcionado"
                )
            )

            val (deleted, trackCount) = AlbumService.delete(id)

            if (!deleted && trackCount != null) {
                call.respond(
                    HttpStatusCode.Conflict,
                    ApiResponse<AlbumResponse>(
                        success = false,
                        message = "No se puede eliminar el álbum. Tiene $trackCount tracks asociados. Elimine primero los tracks."
                    )
                )
            } else if (!deleted) {
                call.respond(
                    HttpStatusCode.NotFound,
                    ApiResponse<AlbumResponse>(
                        success = false,
                        message = "Álbum no encontrado"
                    )
                )
            } else {
                call.respond(ApiResponse<AlbumResponse>(
                    success = true,
                    message = "Álbum eliminado exitosamente"
                ))
            }
        }
    }
}