package com.yanlab.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.yanlab.app.data.ai.local.AIDao
import com.yanlab.app.data.ai.local.entity.AiMessageEntity
import com.yanlab.app.data.local.dao.*
import com.yanlab.app.data.local.entity.*
import com.yanlab.app.data.planning.dao.*
import com.yanlab.app.data.planning.entity.*
import com.yanlab.app.data.study.dao.*
import com.yanlab.app.data.study.entity.*

@Database(
    entities = [
        // ========== 核心模块 ==========
        UserEntity::class,
        CourseEntity::class,
        TaskEntity::class,
        FocusSessionEntity::class,
        
        // ========== 规划板块 (Planning Module) ==========
        PlanEntity::class,
        PlanProgressEntity::class,
        
        // ========== 学习板块 (Study Module) ==========
        StudyPaperResourceEntity::class,
        StudyLearningItemEntity::class,
        StudyQuestionBankEntity::class,
        StudyExamStatsEntity::class,
        StudyCheckInEntity::class,
        
        // ========== AI 模块 ==========
        AiMessageEntity::class,

        // ========== 其他模块（待扩展） ==========
        // FunActivityEntity::class,  // 娱乐板块（Phase 后续）
    ],
    version = 6,  // 规划板块 plans 表新增 ownerId，实现多账号隔离（5 -> 6）
    exportSchema = true
)
abstract class YANLABDatabase : RoomDatabase() {

    // ========== 核心模块 DAO ==========
    abstract fun userDao(): UserDao
    abstract fun courseDao(): CourseDao
    abstract fun taskDao(): TaskDao
    abstract fun focusSessionDao(): FocusSessionDao
    
    // ========== 规划板块 DAO ==========
    abstract fun planDao(): PlanDao
    abstract fun planProgressDao(): PlanProgressDao
    
    // ========== 学习板块 DAO ==========
    abstract fun studyPaperDao(): StudyPaperDao
    abstract fun studyLearningDao(): StudyLearningDao
    abstract fun studyExamDao(): StudyExamDao
    abstract fun studyCheckInDao(): StudyCheckInDao

    // ========== AI 模块 DAO ==========
    abstract fun aiMessageDao(): AIDao

    companion object {
        const val DATABASE_NAME = "yanlab_database"
    }
}
