package com.yanlab.app.di

import android.content.Context
import androidx.room.Room
import com.yanlab.app.data.local.YANLABDatabase
import com.yanlab.app.data.local.dao.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideYANLABDatabase(
        @ApplicationContext context: Context
    ): YANLABDatabase {
        return Room.databaseBuilder(
            context,
            YANLABDatabase::class.java,
            YANLABDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideUserDao(database: YANLABDatabase): UserDao {
        return database.userDao()
    }

    @Provides
    fun provideCourseDao(database: YANLABDatabase): CourseDao {
        return database.courseDao()
    }

    @Provides
    fun provideTaskDao(database: YANLABDatabase): TaskDao {
        return database.taskDao()
    }

    @Provides
    fun provideFocusSessionDao(database: YANLABDatabase): FocusSessionDao {
        return database.focusSessionDao()
    }
}