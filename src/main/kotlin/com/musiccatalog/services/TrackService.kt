package com.musiccatalog.services

import com.musiccatalog.models.*
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import java.util.UUID

object TrackService {

    fun getAll(): List<TrackResponse> = transaction {
        (Tracks leftJoin Albumes leftJoin Artistas).selectAll()
            .orderBy(Tracks.createdAt, SortOrder.DESC)
            .map {
                TrackResponse(
                    id = it[Tracks.id].toString(),
                    title = it[Tracks.title],
                    duration = it[Tracks.duration],
                    album_id = it[Tracks.albumId].toString(),
                    album_title = it.getOrNull(Albumes.title),
                    artist_name = it.getOrNull(Artistas.name),
                    created_at = it[Tracks.createdAt].toString(),
                    updated_at = it[Tracks.updatedAt].toString()
                )
            }
    }

    fun getById(id: String): TrackResponse? = transaction {
        (Tracks leftJoin Albumes leftJoin Artistas)
            .select { Tracks.id eq UUID.fromString(id) }
            .map {
                TrackResponse(
                    id = it[Tracks.id].toString(),
                    title = it[Tracks.title],
                    duration = it[Tracks.duration],
                    album_id = it[Tracks.albumId].toString(),
                    album_title = it.getOrNull(Albumes.title),
                    artist_name = it.getOrNull(Artistas.name),
                    created_at = it[Tracks.createdAt].toString(),
                    updated_at = it[Tracks.updatedAt].toString()
                )
            }.singleOrNull()
    }

    fun create(request: TrackRequest): TrackResponse? = transaction {

        val albumExists = Albumes.select {
            Albumes.id eq UUID.fromString(request.album_id)
        }.count() > 0

        if (!albumExists) return@transaction null

        val id = Tracks.insert {
            it[title] = request.title
            it[duration] = request.duration
            it[albumId] = UUID.fromString(request.album_id)
        } get Tracks.id

        getById(id.toString())
    }

    fun update(id: String, request: TrackRequest): TrackResponse? = transaction {
        val uuid = UUID.fromString(id)
        val exists = Tracks.select { Tracks.id eq uuid }.count() > 0

        if (!exists) return@transaction null

        val albumExists = Albumes.select {
            Albumes.id eq UUID.fromString(request.album_id)
        }.count() > 0

        if (!albumExists) return@transaction null

        Tracks.update({ Tracks.id eq uuid }) {
            it[title] = request.title
            it[duration] = request.duration
            it[albumId] = UUID.fromString(request.album_id)
        }

        getById(id)
    }

    fun delete(id: String): Boolean = transaction {
        val deleted = Tracks.deleteWhere { Tracks.id eq UUID.fromString(id) }
        deleted > 0
    }
}