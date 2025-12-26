package com.yanlab.app.data.planning.dao

import androidx.room.*
import com.yanlab.app.data.planning.entity.PlanProgressEntity
import kotlinx.coroutines.flow.Flow

/**
 * 计划进度数据访问对象
 * 
 * 提供10个方法 + 聚合查询
 */
@Dao
interface PlanProgressDao {
    
    // ========== 查询操作 ==========
    
    /**
     * 获取指定计划在指定日期的进度
     */
    @Query("SELECT * FROM plan_progress WHERE planId = :planId AND date = :date LIMIT 1")
    suspend fun getProgress(planId: String, date: Long): PlanProgressEntity?
    
    /**
     * 观察指定日期的所有进度
     */
    @Query("""
        SELECT pp.* FROM plan_progress pp
        INNER JOIN plans p ON pp.planId = p.id
        WHERE p.ownerId = :ownerId AND pp.date = :date
        ORDER BY p.createdAt DESC
    """)
    fun observeProgressByDate(ownerId: String, date: Long): Flow<List<PlanProgressEntity>>
    
    /**
     * 观察指定日期范围内的进度
     */
    @Query("""
        SELECT pp.* FROM plan_progress pp
        INNER JOIN plans p ON pp.planId = p.id
        WHERE p.ownerId = :ownerId AND pp.date >= :startDate AND pp.date <= :endDate
        ORDER BY pp.date DESC, p.createdAt DESC
    """)
    fun observeProgressInDateRange(ownerId: String, startDate: Long, endDate: Long): Flow<List<PlanProgressEntity>>
    
    /**
     * 根据日期和状态查询进度（用于自动标记未完成）
     */
    @Query("""
        SELECT pp.* FROM plan_progress pp
        INNER JOIN plans p ON pp.planId = p.id
        WHERE p.ownerId = :ownerId AND pp.date = :date AND pp.status IN (:statuses)
    """)
    suspend fun getProgressByDateAndStatus(ownerId: String, date: Long, statuses: List<String>): List<PlanProgressEntity>
    
    /**
     * 获取所有进度（用于测试）
     */
    @Query("SELECT * FROM plan_progress ORDER BY date DESC")
    suspend fun getAllProgress(): List<PlanProgressEntity>
    
    // ========== 插入操作 ==========
    
    /**
     * 插入或替换进度
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgress(progress: PlanProgressEntity): Long
    
    /**
     * 批量插入进度
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgressList(progressList: List<PlanProgressEntity>): List<Long>
    
    // ========== 更新操作 ==========
    
    /**
     * 更新进度
     */
    @Update
    suspend fun updateProgress(progress: PlanProgressEntity): Int
    
    /**
     * 增加专注时长（累加）
     */
    @Query("""
        UPDATE plan_progress 
        SET actualFocusMinutes = actualFocusMinutes + :minutes, 
            lastUpdateAt = :updateTime 
        WHERE planId = :planId AND date = :date
    """)
    suspend fun incrementFocusMinutes(planId: String, date: Long, minutes: Int, updateTime: Long): Int
    
    /**
     * 更新状态
     */
    @Query("""
        UPDATE plan_progress 
        SET status = :status, lastUpdateAt = :updateTime 
        WHERE planId = :planId AND date = :date
    """)
    suspend fun updateStatus(planId: String, date: Long, status: String, updateTime: Long): Int
    
    /**
     * 标记完成（更新状态和完成时间）
     */
    @Query("""
        UPDATE plan_progress 
        SET status = :status, completedAt = :completedAt, lastUpdateAt = :updateTime 
        WHERE planId = :planId AND date = :date
    """)
    suspend fun markCompleted(
        planId: String, 
        date: Long, 
        status: String, 
        completedAt: Long, 
        updateTime: Long
    ): Int
    
    // ========== 删除操作 ==========
    
    /**
     * 删除进度
     */
    @Delete
    suspend fun deleteProgress(progress: PlanProgressEntity): Int
    
    /**
     * 根据计划ID删除所有进度（级联删除会自动处理）
     */
    @Query("DELETE FROM plan_progress WHERE planId = :planId")
    suspend fun deleteProgressByPlanId(planId: String): Int
    
    /**
     * 清空所有进度（仅用于测试）
     */
    @Query("DELETE FROM plan_progress")
    suspend fun deleteAllProgress(): Int
    
    // ========== 聚合查询 ==========
    
    /**
     * 每日汇总数据（用于统计）
     */
    @Transaction
    @Query("""
        SELECT 
            pp.date,
            COUNT(DISTINCT pp.planId) as totalPlans,
            SUM(CASE WHEN pp.status = 'COMPLETED' THEN 1 ELSE 0 END) as completedPlans,
            SUM(pp.actualFocusMinutes) as totalMinutes
        FROM plan_progress pp
        INNER JOIN plans p ON pp.planId = p.id
        WHERE p.ownerId = :ownerId AND pp.date >= :startDate AND pp.date <= :endDate
        GROUP BY pp.date
        ORDER BY pp.date DESC
    """)
    fun observeDailySummary(ownerId: String, startDate: Long, endDate: Long): Flow<List<DailySummary>>
}

/**
 * 每日汇总数据类
 */
data class DailySummary(
    val date: Long,
    val totalPlans: Int,
    val completedPlans: Int,
    val totalMinutes: Int
)


