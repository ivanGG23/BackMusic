package com.musiccatalog.models

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.CurrentTimestamp
import org.jetbrains.exposed.sql.javatime.timestamp
import kotlinx.serialization.Serializable

object Albumes : Table("albumes") {
    val id = uuid("id").autoGenerate().uniqueIndex()
    val title = varchar("title", 150)
    val releaseYear = integer("release_year").nullable()
    val artistId = uuid("artist_id").references(Artistas.id)
    val createdAt = timestamp("created_at").defaultExpression(CurrentTimestamp())
    val updatedAt = timestamp("updated_at").defaultExpression(CurrentTimestamp())

    override val primaryKey = PrimaryKey(id)
}

@Serializable
data class AlbumRequest(
    val title: String,
    val release_year: Int? = null,
    val artist_id: String
)

@Serializable
data class AlbumResponse(
    val id: String,
    val title: String,
    val release_year: Int?,
    val artist_id: String,
    val artist_name: String? = null,
    val artist_genre: String? = null,
    val created_at: String,
    val updated_at: String
)