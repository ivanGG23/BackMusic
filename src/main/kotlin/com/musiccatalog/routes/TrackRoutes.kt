package com.musiccatalog.routes

import com.musiccatalog.models.*
import com.musiccatalog.services.TrackService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.tracksRoutes() {
    route("/api/tracks") {

        get {
            val tracks = TrackService.getAll()
            call.respond(ApiResponse(
                success = true,
                data = tracks,
                count = tracks.size
            ))
        }

        get("/{id}") {
            val id = call.parameters["id"] ?: return@get call.respond(
                HttpStatusCode.BadRequest,
                ApiResponse<TrackResponse>(
                    success = false,
                    message = "ID no proporcionado"
                )
            )

            val track = TrackService.getById(id)
            if (track == null) {
                call.respond(
                    HttpStatusCode.NotFound,
                    ApiResponse<TrackResponse>(
                        success = false,
                        message = "Track no encontrado"
                    )
                )
            } else {
                call.respond(ApiResponse(
                    success = true,
                    data = track
                ))
            }
        }

        post {
            val request = call.receive<TrackRequest>()

            if (request.title.isBlank() || request.duration <= 0) {
                return@post call.respond(
                    HttpStatusCode.BadRequest,
                    ApiResponse<TrackResponse>(
                        success = false,
                        message = "El título y duración válida son obligatorios"
                    )
                )
            }

            val track = TrackService.create(request)
            if (track == null) {
                call.respond(
                    HttpStatusCode.NotFound,
                    ApiResponse<TrackResponse>(
                        success = false,
                        message = "El álbum especificado no existe"
                    )
                )
            } else {
                call.respond(HttpStatusCode.Created, ApiResponse(
                    success = true,
                    message = "Track creado exitosamente",
                    data = track
                ))
            }
        }

        put("/{id}") {
            val id = call.parameters["id"] ?: return@put call.respond(
                HttpStatusCode.BadRequest,
                ApiResponse<TrackResponse>(
                    success = false,
                    message = "ID no proporcionado"
                )
            )

            val request = call.receive<TrackRequest>()
            val track = TrackService.update(id, request)

            if (track == null) {
                call.respond(
                    HttpStatusCode.NotFound,
                    ApiResponse<TrackResponse>(
                        success = false,
                        message = "Track no encontrado o álbum especificado no existe"
                    )
                )
            } else {
                call.respond(ApiResponse(
                    success = true,
                    message = "Track actualizado exitosamente",
                    data = track
                ))
            }
        }

        delete("/{id}") {
            val id = call.parameters["id"] ?: return@delete call.respond(
                HttpStatusCode.BadRequest,
                ApiResponse<TrackResponse>(
                    success = false,
                    message = "ID no proporcionado"
                )
            )

            val deleted = TrackService.delete(id)

            if (!deleted) {
                call.respond(
                    HttpStatusCode.NotFound,
                    ApiResponse<TrackResponse>(
                        success = false,
                        message = "Track no encontrado"
                    )
                )
            } else {
                call.respond(ApiResponse<TrackResponse>(
                    success = true,
                    message = "Track eliminado exitosamente"
                ))
            }
        }
    }
}