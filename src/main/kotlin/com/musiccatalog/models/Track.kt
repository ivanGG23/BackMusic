package com.musiccatalog.models

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.CurrentTimestamp
import org.jetbrains.exposed.sql.javatime.timestamp
import kotlinx.serialization.Serializable

object Tracks : Table("tracks") {
    val id = uuid("id").autoGenerate().uniqueIndex()
    val title = varchar("title", 150)
    val duration = integer("duration")
    val albumId = uuid("album_id").references(Albumes.id)
    val createdAt = timestamp("created_at").defaultExpression(CurrentTimestamp())
    val updatedAt = timestamp("updated_at").defaultExpression(CurrentTimestamp())

    override val primaryKey = PrimaryKey(id)
}

@Serializable
data class TrackRequest(
    val title: String,
    val duration: Int,
    val album_id: String
)

@Serializable
data class TrackResponse(
    val id: String,
    val title: String,
    val duration: Int,
    val album_id: String,
    val album_title: String? = null,
    val artist_name: String? = null,
    val created_at: String,
    val updated_at: String
)