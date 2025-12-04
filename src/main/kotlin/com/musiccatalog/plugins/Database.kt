package com.musiccatalog.plugins

import io.ktor.server.application.*
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction
import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource

fun Application.configureDatabase() {
    val host = environment.config.propertyOrNull("database.host")?.getString() ?: "localhost"
    val port = environment.config.propertyOrNull("database.port")?.getString() ?: "5432"
    val dbName = environment.config.propertyOrNull("database.name")?.getString() ?: "music_catalog"
    val user = environment.config.propertyOrNull("database.user")?.getString() ?: "postgres"
    val password = environment.config.propertyOrNull("database.password")?.getString() ?: "Elmalo"

    val jdbcUrl = "jdbc:postgresql://$host:$port/$dbName"

    val hikariConfig = HikariConfig().apply {
        this.jdbcUrl = jdbcUrl
        this.driverClassName = "org.postgresql.Driver"
        this.username = user
        this.password = password
        maximumPoolSize = 10
        isAutoCommit = false
        transactionIsolation = "TRANSACTION_REPEATABLE_READ"
        validate()
    }

    val dataSource = HikariDataSource(hikariConfig)
    Database.connect(dataSource)

    transaction {
        addLogger(StdOutSqlLogger)
    }

    log.info("Conexión a PostgreSQL establecida")
}