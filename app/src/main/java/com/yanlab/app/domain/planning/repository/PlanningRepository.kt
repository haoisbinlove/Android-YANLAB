package com.yanlab.app.domain.planning.repository

import com.yanlab.app.domain.planning.model.*
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/**
 * 规划模块数据仓库接口
 * 
 * 定义规划板块所有数据操作的契约
 * 具体实现将在阶段1完成
 */
interface PlanningRepository {
    
    // ========== 计划 CRUD ==========
    
    /**
     * 观察今日计划列表
     */
    fun observeTodayPlans(): Flow<List<PlanItem>>
    
    /**
     * 观察指定日期范围内的计划
     */
    fun observePlansInRange(startDate: LocalDate, endDate: LocalDate): Flow<List<PlanItem>>
    
    /**
     * 根据ID获取计划
     */
    suspend fun getPlanById(planId: String): PlanItem?
    
    /**
     * 创建新计划
     */
    suspend fun createPlan(plan: PlanItem): Result<String>
    
    /**
     * 更新计划
     */
    suspend fun updatePlan(plan: PlanItem): Result<Unit>
    
    /**
     * 删除计划
     */
    suspend fun deletePlan(planId: String): Result<Unit>
    
    // ========== 进度管理 ==========
    
    /**
     * 观察今日进度
     */
    fun observeTodayProgress(): Flow<List<PlanProgress>>
    
    /**
     * 观察指定日期范围内的进度
     */
    fun observeProgressInRange(startDate: LocalDate, endDate: LocalDate): Flow<List<PlanProgress>>
    
    /**
     * 获取指定计划在指定日期的进度
     */
    suspend fun getProgress(planId: String, date: LocalDate): PlanProgress?
    
    /**
     * 更新进度
     */
    suspend fun updateProgress(progress: PlanProgress): Result<Unit>
    
    /**
     * 增加专注时长
     */
    suspend fun incrementFocusTime(planId: String, date: LocalDate, minutes: Int): Result<Unit>
    
    /**
     * 标记计划已完成
     */
    suspend fun markPlanCompleted(planId: String, date: LocalDate): Result<Unit>
    
    /**
     * 标记计划未完成
     */
    suspend fun markPlanMissed(planId: String, date: LocalDate): Result<Unit>
    
    // ========== 统计聚合 ==========
    
    /**
     * 观察今日统计
     */
    fun observeTodayStats(): Flow<TodayStats>
    
    /**
     * 观察本周统计
     */
    fun observeWeeklyStats(): Flow<WeeklyStats>
    
    /**
     * 观察月度汇总
     */
    fun observeMonthlySummary(): Flow<List<DayStats>>
    
    // ========== 后台任务 ==========
    
    /**
     * 自动标记过期未完成的计划
     * @return 标记的计划数量
     */
    suspend fun autoMarkMissedPlans(): Result<Int>
}



