package com.musiccatalog.models

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.CurrentTimestamp
import org.jetbrains.exposed.sql.javatime.timestamp
import kotlinx.serialization.Serializable

object Artistas : Table("artistas") {
    val id = uuid("id").autoGenerate().uniqueIndex()
    val name = varchar("name", 100)
    val genre = varchar("genre", 50).nullable()
    val createdAt = timestamp("created_at").defaultExpression(CurrentTimestamp())
    val updatedAt = timestamp("updated_at").defaultExpression(CurrentTimestamp())

    override val primaryKey = PrimaryKey(id)
}

@Serializable
data class ArtistaRequest(
    val name: String,
    val genre: String? = null
)

@Serializable
data class ArtistaResponse(
    val id: String,
    val name: String,
    val genre: String?,
    val created_at: String,
    val updated_at: String
)

@Serializable
data class ApiResponse<T>(
    val success: Boolean,
    val message: String? = null,
    val data: T? = null,
    val count: Int? = null,
    val hasAlbums: Boolean? = null,
    val albumCount: Long? = null
)