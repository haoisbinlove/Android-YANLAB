package com.yanlab.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.yanlab.app.data.local.dao.*
import com.yanlab.app.data.local.entity.*

@Database(
    entities = [
        UserEntity::class,
        CourseEntity::class,
        TaskEntity::class,
        FocusSessionEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class YANLABDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun courseDao(): CourseDao
    abstract fun taskDao(): TaskDao
    abstract fun focusSessionDao(): FocusSessionDao

    companion object {
        const val DATABASE_NAME = "yanlab_database"
    }
}