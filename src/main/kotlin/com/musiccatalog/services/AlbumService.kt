package com.musiccatalog.services

import com.musiccatalog.models.*
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import java.util.UUID

object AlbumService {

    fun getAll(): List<AlbumResponse> = transaction {
        (Albumes leftJoin Artistas).selectAll()
            .orderBy(Albumes.createdAt, SortOrder.DESC)
            .map {
                AlbumResponse(
                    id = it[Albumes.id].toString(),
                    title = it[Albumes.title],
                    release_year = it[Albumes.releaseYear],
                    artist_id = it[Albumes.artistId].toString(),
                    artist_name = it.getOrNull(Artistas.name),
                    artist_genre = it.getOrNull(Artistas.genre),
                    created_at = it[Albumes.createdAt].toString(),
                    updated_at = it[Albumes.updatedAt].toString()
                )
            }
    }

    fun getById(id: String): AlbumResponse? = transaction {
        (Albumes leftJoin Artistas)
            .select { Albumes.id eq UUID.fromString(id) }
            .map {
                AlbumResponse(
                    id = it[Albumes.id].toString(),
                    title = it[Albumes.title],
                    release_year = it[Albumes.releaseYear],
                    artist_id = it[Albumes.artistId].toString(),
                    artist_name = it.getOrNull(Artistas.name),
                    artist_genre = it.getOrNull(Artistas.genre),
                    created_at = it[Albumes.createdAt].toString(),
                    updated_at = it[Albumes.updatedAt].toString()
                )
            }.singleOrNull()
    }

    fun create(request: AlbumRequest): AlbumResponse? = transaction {

        val artistExists = Artistas.select {
            Artistas.id eq UUID.fromString(request.artist_id)
        }.count() > 0

        if (!artistExists) return@transaction null

        val id = Albumes.insert {
            it[title] = request.title
            it[releaseYear] = request.release_year
            it[artistId] = UUID.fromString(request.artist_id)
        } get Albumes.id

        getById(id.toString())
    }

    fun update(id: String, request: AlbumRequest): AlbumResponse? = transaction {
        val uuid = UUID.fromString(id)
        val exists = Albumes.select { Albumes.id eq uuid }.count() > 0

        if (!exists) return@transaction null
        
        val artistExists = Artistas.select {
            Artistas.id eq UUID.fromString(request.artist_id)
        }.count() > 0

        if (!artistExists) return@transaction null

        Albumes.update({ Albumes.id eq uuid }) {
            it[title] = request.title
            it[releaseYear] = request.release_year
            it[artistId] = UUID.fromString(request.artist_id)
        }

        getById(id)
    }

    fun delete(id: String): Pair<Boolean, Long?> = transaction {
        val uuid = UUID.fromString(id)

        val trackCount = Tracks.select { Tracks.albumId eq uuid }.count()

        if (trackCount > 0) {
            return@transaction Pair(false, trackCount)
        }

        val deleted = Albumes.deleteWhere { Albumes.id eq uuid }
        Pair(deleted > 0, null)
    }
}