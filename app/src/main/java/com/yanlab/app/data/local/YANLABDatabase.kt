package com.yanlab.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.yanlab.app.data.local.dao.*
import com.yanlab.app.data.local.entity.*
import com.yanlab.app.data.study.dao.*
import com.yanlab.app.data.study.entity.*

@Database(
    entities = [
        // ========== 核心模块 ==========
        UserEntity::class,
        CourseEntity::class,
        TaskEntity::class,
        FocusSessionEntity::class,
        
        // ========== 学习板块 (Study Module) ==========
        StudyPaperResourceEntity::class,
        StudyLearningItemEntity::class,
        StudyQuestionBankEntity::class,
        StudyExamStatsEntity::class,
        StudyCheckInEntity::class,
        
        // ========== 其他模块（待扩展） ==========
        // PlanTaskEntity::class,  // 规划板块（Phase 后续）
        // FunActivityEntity::class,  // 娱乐板块（Phase 后续）
    ],
    version = 2,  // 学习板块集成，版本升级 1 -> 2
    exportSchema = true
)
abstract class YANLABDatabase : RoomDatabase() {

    // ========== 核心模块 DAO ==========
    abstract fun userDao(): UserDao
    abstract fun courseDao(): CourseDao
    abstract fun taskDao(): TaskDao
    abstract fun focusSessionDao(): FocusSessionDao
    
    // ========== 学习板块 DAO ==========
    abstract fun studyPaperDao(): StudyPaperDao
    abstract fun studyLearningDao(): StudyLearningDao
    abstract fun studyExamDao(): StudyExamDao
    abstract fun studyCheckInDao(): StudyCheckInDao

    companion object {
        const val DATABASE_NAME = "yanlab_database"
    }
}