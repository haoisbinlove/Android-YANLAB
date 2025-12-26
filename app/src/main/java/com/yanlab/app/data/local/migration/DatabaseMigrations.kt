package com.yanlab.app.data.local.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * 数据库迁移管理
 * 
 * 统一管理所有数据库版本升级的迁移脚本
 */
object DatabaseMigrations {
    
    /**
     * 版本 1 -> 2：初始版本升级
     * 
     * 如果用户从版本1升级，需要此迁移
     */
    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(database: SupportSQLiteDatabase) {
            // 版本1到2可能没有变化，或者只是小修改
            // 如果需要添加字段，在这里添加SQL语句
        }
    }
    
    /**
     * 版本 2 -> 3：规划板块集成
     * 
     * 变更内容：
     * 1. 为 focus_sessions 表添加 planId 字段（可为空）
     * 2. 创建 plans 表
     * 3. 创建 plan_progress 表
     * 4. 创建相关索引
     */
    val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(database: SupportSQLiteDatabase) {
            // ===== 步骤1：为 focus_sessions 表添加 planId 字段 =====
            database.execSQL(
                """
                ALTER TABLE focus_sessions 
                ADD COLUMN planId TEXT DEFAULT NULL
                """.trimIndent()
            )
            
            // 创建 focus_sessions 的 planId 索引
            database.execSQL(
                """
                CREATE INDEX IF NOT EXISTS index_focus_plan 
                ON focus_sessions(planId)
                """.trimIndent()
            )
            
            // ===== 步骤2：创建 plans 表 =====
            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS plans (
                    id TEXT NOT NULL PRIMARY KEY,
                    title TEXT NOT NULL,
                    targetFocusMinutes INTEGER NOT NULL,
                    plannedDate INTEGER NOT NULL,
                    note TEXT,
                    createdAt INTEGER NOT NULL,
                    updatedAt INTEGER NOT NULL
                )
                """.trimIndent()
            )
            
            // 创建 plans 表的索引
            database.execSQL(
                """
                CREATE INDEX IF NOT EXISTS index_plans_date 
                ON plans(plannedDate)
                """.trimIndent()
            )
            
            database.execSQL(
                """
                CREATE INDEX IF NOT EXISTS index_plans_created 
                ON plans(createdAt)
                """.trimIndent()
            )
            
            // ===== 步骤3：创建 plan_progress 表 =====
            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS plan_progress (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    planId TEXT NOT NULL,
                    date INTEGER NOT NULL,
                    actualFocusMinutes INTEGER NOT NULL,
                    status TEXT NOT NULL,
                    completedAt INTEGER,
                    lastUpdateAt INTEGER NOT NULL,
                    FOREIGN KEY(planId) REFERENCES plans(id) ON DELETE CASCADE
                )
                """.trimIndent()
            )
            
            // 创建 plan_progress 表的索引
            database.execSQL(
                """
                CREATE UNIQUE INDEX IF NOT EXISTS index_progress_plan_date 
                ON plan_progress(planId, date)
                """.trimIndent()
            )
            
            database.execSQL(
                """
                CREATE INDEX IF NOT EXISTS index_progress_date 
                ON plan_progress(date)
                """.trimIndent()
            )
            
            database.execSQL(
                """
                CREATE INDEX IF NOT EXISTS index_progress_status 
                ON plan_progress(status)
                """.trimIndent()
            )
        }
    }
    
    /**
     * 版本 1 -> 3：直接从版本1跳到版本3
     * 
     * 用于处理从很旧版本直接升级的情况
     */
    val MIGRATION_1_3 = object : Migration(1, 3) {
        override fun migrate(database: SupportSQLiteDatabase) {
            // 执行所有必要的SQL语句
            // 由于我们不确定版本1的确切结构，直接执行版本3需要的所有操作
            
            // 检查并添加 planId 字段（如果表存在）
            try {
                database.execSQL("ALTER TABLE focus_sessions ADD COLUMN planId TEXT DEFAULT NULL")
            } catch (e: Exception) {
                // 字段可能已存在，忽略错误
            }
            
            try {
                database.execSQL("CREATE INDEX IF NOT EXISTS index_focus_plan ON focus_sessions(planId)")
            } catch (e: Exception) {
                // 索引可能已存在
            }
            
            // 创建 plans 表
            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS plans (
                    id TEXT NOT NULL PRIMARY KEY,
                    title TEXT NOT NULL,
                    targetFocusMinutes INTEGER NOT NULL,
                    plannedDate INTEGER NOT NULL,
                    note TEXT,
                    createdAt INTEGER NOT NULL,
                    updatedAt INTEGER NOT NULL
                )
                """.trimIndent()
            )
            
            database.execSQL("CREATE INDEX IF NOT EXISTS index_plans_date ON plans(plannedDate)")
            database.execSQL("CREATE INDEX IF NOT EXISTS index_plans_created ON plans(createdAt)")
            
            // 创建 plan_progress 表
            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS plan_progress (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    planId TEXT NOT NULL,
                    date INTEGER NOT NULL,
                    actualFocusMinutes INTEGER NOT NULL,
                    status TEXT NOT NULL,
                    completedAt INTEGER,
                    lastUpdateAt INTEGER NOT NULL,
                    FOREIGN KEY(planId) REFERENCES plans(id) ON DELETE CASCADE
                )
                """.trimIndent()
            )
            
            database.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_progress_plan_date ON plan_progress(planId, date)")
            database.execSQL("CREATE INDEX IF NOT EXISTS index_progress_date ON plan_progress(date)")
            database.execSQL("CREATE INDEX IF NOT EXISTS index_progress_status ON plan_progress(status)")
        }
    }

    /**
     * 版本 3 -> 4：AI 模块加入（已有版本号占位，当前无额外迁移）
     *
     * 说明：版本号已在 YANLABDatabase 中升级为 4，若后续需要可在此添加 SQL。
     */
    val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(database: SupportSQLiteDatabase) {
            // 创建 Study/AI 模块表（兼容从旧版本升级时缺表导致的校验失败）
            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS study_paper_resources (
                    id TEXT NOT NULL PRIMARY KEY,
                    title TEXT NOT NULL,
                    url TEXT NOT NULL,
                    type TEXT NOT NULL,
                    parentId TEXT
                )
                """.trimIndent()
            )

            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS study_learning_items (
                    id TEXT NOT NULL PRIMARY KEY,
                    title TEXT NOT NULL,
                    description TEXT NOT NULL,
                    category TEXT NOT NULL,
                    tags TEXT NOT NULL,
                    difficulty TEXT NOT NULL,
                    progress REAL NOT NULL,
                    isFavorite INTEGER NOT NULL,
                    coverUrl TEXT NOT NULL,
                    totalDuration INTEGER NOT NULL,
                    chapterCount INTEGER NOT NULL
                )
                """.trimIndent()
            )

            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS study_question_banks (
                    id TEXT NOT NULL PRIMARY KEY,
                    title TEXT NOT NULL,
                    type TEXT NOT NULL,
                    description TEXT NOT NULL,
                    totalQuestions INTEGER NOT NULL,
                    difficulty TEXT NOT NULL,
                    tags TEXT NOT NULL,
                    lastUpdated INTEGER NOT NULL,
                    completedQuestions INTEGER NOT NULL,
                    correctRate REAL NOT NULL
                )
                """.trimIndent()
            )

            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS study_exam_stats (
                    bankId TEXT NOT NULL PRIMARY KEY,
                    completedQuestions INTEGER NOT NULL,
                    correctCount INTEGER NOT NULL,
                    wrongCount INTEGER NOT NULL,
                    correctRate REAL NOT NULL,
                    lastPracticeTime INTEGER NOT NULL
                )
                """.trimIndent()
            )

            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS study_check_in_records (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    date INTEGER NOT NULL,
                    questionCount INTEGER NOT NULL,
                    duration INTEGER NOT NULL
                )
                """.trimIndent()
            )

            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS ai_messages (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    conversationId TEXT NOT NULL,
                    role TEXT NOT NULL,
                    content TEXT NOT NULL,
                    attachmentsJson TEXT NOT NULL,
                    provider TEXT NOT NULL,
                    createdAtMillis INTEGER NOT NULL,
                    traceId TEXT NOT NULL,
                    metadataJson TEXT NOT NULL
                )
                """.trimIndent()
            )
        }
    }

    /**
     * 版本 4 -> 5：学习板块课程资源清单字段
     *
     * 变更内容：
     * 1. 为 study_learning_items 表新增 resourceManifest 字段，存储资源清单路径（可为空）
     */
    val MIGRATION_4_5 = object : Migration(4, 5) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL(
                """
                ALTER TABLE study_learning_items
                ADD COLUMN resourceManifest TEXT
                """.trimIndent()
            )
        }
    }

    /**
     * 版本 5 -> 6：规划板块 plans 表新增 ownerId（多账号数据隔离）
     *
     * 变更内容：
     * 1. 为 plans 表新增 ownerId 字段（非空，默认空字符串）
     * 2. 新增 (ownerId, plannedDate) 联合索引
     */
    val MIGRATION_5_6 = object : Migration(5, 6) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL(
                """
                ALTER TABLE plans
                ADD COLUMN ownerId TEXT NOT NULL DEFAULT ''
                """.trimIndent()
            )

            database.execSQL(
                """
                CREATE INDEX IF NOT EXISTS index_plans_owner_date
                ON plans(ownerId, plannedDate)
                """.trimIndent()
            )
        }
    }
    
    /**
     * 获取所有迁移脚本数组
     */
    fun getAllMigrations(): Array<Migration> {
        return arrayOf(
            MIGRATION_1_2,
            MIGRATION_1_3,
            MIGRATION_2_3,
            MIGRATION_3_4,
            MIGRATION_4_5,
            MIGRATION_5_6
            // 未来的迁移在这里添加
            // MIGRATION_3_4,
            // MIGRATION_4_5,
        )
    }
}
