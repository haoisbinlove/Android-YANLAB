package com.yanlab.app.data.planning.dao

import androidx.room.*
import com.yanlab.app.data.planning.entity.PlanEntity
import kotlinx.coroutines.flow.Flow

/**
 * 计划数据访问对象
 * 
 * 提供15个方法：增删改查 + 聚合查询
 */
@Dao
interface PlanDao {
    
    // ========== 查询操作 ==========
    
    /**
     * 观察指定日期的所有计划（按创建时间倒序）
     */
    @Query("SELECT * FROM plans WHERE ownerId = :ownerId AND plannedDate = :date ORDER BY createdAt DESC")
    fun observePlansByDate(ownerId: String, date: Long): Flow<List<PlanEntity>>
    
    /**
     * 根据ID获取计划
     */
    @Query("SELECT * FROM plans WHERE id = :planId")
    suspend fun getPlanById(planId: String): PlanEntity?
    
    /**
     * 观察指定日期范围内的计划（按日期和创建时间排序）
     */
    @Query("""
        SELECT * FROM plans 
        WHERE ownerId = :ownerId AND plannedDate >= :startDate AND plannedDate <= :endDate 
        ORDER BY plannedDate DESC, createdAt DESC
    """)
    fun observePlansInDateRange(ownerId: String, startDate: Long, endDate: Long): Flow<List<PlanEntity>>
    
    /**
     * 获取指定日期的计划数量
     */
    @Query("SELECT COUNT(*) FROM plans WHERE ownerId = :ownerId AND plannedDate = :date")
    suspend fun getPlansCountByDate(ownerId: String, date: Long): Int
    
    /**
     * 根据日期和标题查找计划（用于重复检查）
     */
    @Query("SELECT * FROM plans WHERE ownerId = :ownerId AND plannedDate = :date AND title = :title LIMIT 1")
    suspend fun getPlanByDateAndTitle(ownerId: String, date: Long, title: String): PlanEntity?
    
    /**
     * 获取所有计划（用于测试）
     */
    @Query("SELECT * FROM plans WHERE ownerId = :ownerId ORDER BY createdAt DESC")
    suspend fun getAllPlans(ownerId: String): List<PlanEntity>
    
    // ========== 插入操作 ==========
    
    /**
     * 插入计划（如果已存在则替换）
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlan(plan: PlanEntity): Long
    
    /**
     * 批量插入计划
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlans(plans: List<PlanEntity>): List<Long>
    
    // ========== 更新操作 ==========
    
    /**
     * 更新计划
     */
    @Update
    suspend fun updatePlan(plan: PlanEntity): Int
    
    /**
     * 更新计划标题和备注
     */
    @Query("""
        UPDATE plans 
        SET title = :title, note = :note, updatedAt = :updateTime 
        WHERE id = :planId
    """)
    suspend fun updatePlanDetails(planId: String, title: String, note: String?, updateTime: Long): Int
    
    /**
     * 更新目标时长
     */
    @Query("""
        UPDATE plans 
        SET targetFocusMinutes = :targetMinutes, updatedAt = :updateTime 
        WHERE id = :planId
    """)
    suspend fun updateTargetFocusMinutes(planId: String, targetMinutes: Int, updateTime: Long): Int
    
    // ========== 删除操作 ==========
    
    /**
     * 删除计划
     */
    @Delete
    suspend fun deletePlan(plan: PlanEntity): Int
    
    /**
     * 根据ID删除计划
     */
    @Query("DELETE FROM plans WHERE ownerId = :ownerId AND id = :planId")
    suspend fun deletePlanById(ownerId: String, planId: String): Int
    
    /**
     * 删除指定日期的所有计划
     */
    @Query("DELETE FROM plans WHERE ownerId = :ownerId AND plannedDate = :date")
    suspend fun deletePlansByDate(ownerId: String, date: Long): Int
    
    /**
     * 清空所有计划（仅用于测试）
     */
    @Query("DELETE FROM plans")
    suspend fun deleteAllPlans(): Int
}


