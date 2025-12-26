package com.yanlab.moodwall.database

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import com.yanlab.moodwall.config.DatabaseConfig
import com.yanlab.moodwall.database.tables.MoodAuthorsTable
import com.yanlab.moodwall.database.tables.MoodCommentsTable
import com.yanlab.moodwall.database.tables.MoodLikesTable
import com.yanlab.moodwall.database.tables.MoodPostsTable
import com.yanlab.moodwall.database.tables.StudyPlansTable
import com.yanlab.moodwall.database.tables.StudySessionsTable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.Transaction
import org.jetbrains.exposed.sql.transactions.transaction

object DatabaseFactory {
    fun init(config: DatabaseConfig) {
        val hikari = HikariConfig().apply {
            jdbcUrl = config.jdbcUrl
            driverClassName = config.driver
            username = config.username
            password = config.password
            maximumPoolSize = config.maxPoolSize
            validate()
        }

        Database.connect(HikariDataSource(hikari))

        transaction {
            SchemaUtils.createMissingTablesAndColumns(
                MoodAuthorsTable,
                MoodPostsTable,
                MoodLikesTable,
                MoodCommentsTable,
                StudyPlansTable,
                StudySessionsTable
            )
        }
    }

    suspend fun <T> dbQuery(block: () -> T): T =
        withContext(Dispatchers.IO) {
            transaction {
                block()
            }
        }
}
