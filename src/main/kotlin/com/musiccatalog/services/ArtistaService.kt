package com.musiccatalog.services

import com.musiccatalog.models.*
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import java.util.UUID

object ArtistaService {

    fun getAll(): List<ArtistaResponse> = transaction {
        Artistas.selectAll().orderBy(Artistas.createdAt, SortOrder.DESC).map {
            ArtistaResponse(
                id = it[Artistas.id].toString(),
                name = it[Artistas.name],
                genre = it[Artistas.genre],
                created_at = it[Artistas.createdAt].toString(),
                updated_at = it[Artistas.updatedAt].toString()
            )
        }
    }

    fun getById(id: String): ArtistaResponse? = transaction {
        Artistas.select { Artistas.id eq UUID.fromString(id) }
            .map {
                ArtistaResponse(
                    id = it[Artistas.id].toString(),
                    name = it[Artistas.name],
                    genre = it[Artistas.genre],
                    created_at = it[Artistas.createdAt].toString(),
                    updated_at = it[Artistas.updatedAt].toString()
                )
            }.singleOrNull()
    }

    fun create(request: ArtistaRequest): ArtistaResponse = transaction {
        val id = Artistas.insert {
            it[name] = request.name
            it[genre] = request.genre
        } get Artistas.id

        getById(id.toString())!!
    }

    fun update(id: String, request: ArtistaRequest): ArtistaResponse? = transaction {
        val uuid = UUID.fromString(id)
        val exists = Artistas.select { Artistas.id eq uuid }.count() > 0

        if (!exists) return@transaction null

        Artistas.update({ Artistas.id eq uuid }) {
            it[name] = request.name
            it[genre] = request.genre
        }

        getById(id)
    }

    fun delete(id: String): Pair<Boolean, Long?> = transaction {
        val uuid = UUID.fromString(id)

        val albumCount = Albumes.select { Albumes.artistId eq uuid }.count()

        if (albumCount > 0) {
            return@transaction Pair(false, albumCount)
        }

        val deleted = Artistas.deleteWhere { Artistas.id eq uuid }
        Pair(deleted > 0, null)
    }
}