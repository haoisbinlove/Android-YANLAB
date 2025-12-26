package com.yanlab.app.data.planning.repository

import com.yanlab.app.data.local.preferences.PreferencesManager
import com.yanlab.app.data.planning.dao.*
import com.yanlab.app.data.planning.entity.PlanProgressEntity
import com.yanlab.app.data.planning.mapper.PlanningMapper
import com.yanlab.app.domain.planning.model.*
import com.yanlab.app.domain.planning.repository.PlanningRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import java.time.Instant
import java.time.LocalDate
import java.time.temporal.WeekFields
import javax.inject.Inject

/**
 * 规划仓库实现类
 * 
 * 负责：
 * - 协调 DAO 和 Mapper
 * - 实现业务逻辑
 * - 提供数据流
 */
@OptIn(ExperimentalCoroutinesApi::class)
class PlanningRepositoryImpl @Inject constructor(
    private val planDao: PlanDao,
    private val progressDao: PlanProgressDao,
    private val mapper: PlanningMapper,
    private val preferencesManager: PreferencesManager
) : PlanningRepository {

    private fun currentOwnerIdOrNull(): Flow<String?> = preferencesManager.userId

    private suspend fun requireOwnerId(): String? {
        return preferencesManager.userId.firstOrNull()?.takeIf { it.isNotBlank() }
    }
    
    // ========== 计划 CRUD ==========
    
    override fun observeTodayPlans(): Flow<List<PlanItem>> {
        val today = LocalDate.now().toEpochDay()
        return currentOwnerIdOrNull().flatMapLatest { ownerId ->
            if (ownerId.isNullOrBlank()) {
                flowOf(emptyList())
            } else {
                planDao.observePlansByDate(ownerId, today)
                    .map { entities -> mapper.toDomainList(entities) }
            }
        }
    }
    
    override fun observePlansInRange(startDate: LocalDate, endDate: LocalDate): Flow<List<PlanItem>> {
        val start = startDate.toEpochDay()
        val end = endDate.toEpochDay()
        return currentOwnerIdOrNull().flatMapLatest { ownerId ->
            if (ownerId.isNullOrBlank()) {
                flowOf(emptyList())
            } else {
                planDao.observePlansInDateRange(ownerId, start, end)
                    .map { entities -> mapper.toDomainList(entities) }
            }
        }
    }
    
    override suspend fun getPlanById(planId: String): PlanItem? {
        val ownerId = requireOwnerId() ?: return null
        val entity = planDao.getPlanById(planId) ?: return null
        return if (entity.ownerId == ownerId) mapper.toDomain(entity) else null
    }
    
    override suspend fun createPlan(plan: PlanItem): Result<String> {
        return try {
            val ownerId = requireOwnerId() ?: return Result.failure(Exception("未登录，无法创建计划"))
            // 检查重复
            val existing = planDao.getPlanByDateAndTitle(
                ownerId,
                plan.plannedDate.toEpochDay(),
                plan.title
            )
            if (existing != null) {
                return Result.failure(Exception("当天已存在同名计划"))
            }
            
            // 插入计划
            val entity = mapper.toEntity(plan, ownerId)
            planDao.insertPlan(entity)
            
            // 创建初始进度记录
            val progress = PlanProgressEntity(
                planId = plan.id,
                date = plan.plannedDate.toEpochDay(),
                actualFocusMinutes = 0,
                status = "NOT_STARTED",
                lastUpdateAt = Instant.now().toEpochMilli()
            )
            progressDao.insertProgress(progress)
            
            Result.success(plan.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun updatePlan(plan: PlanItem): Result<Unit> {
        return try {
            val ownerId = requireOwnerId() ?: return Result.failure(Exception("未登录，无法更新计划"))
            val existing = planDao.getPlanById(plan.id)
                ?: return Result.failure(Exception("计划不存在"))
            if (existing.ownerId != ownerId) {
                return Result.failure(Exception("无权限更新该计划"))
            }
            val entity = mapper.toEntity(plan, existing.ownerId)
            planDao.updatePlan(entity)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun deletePlan(planId: String): Result<Unit> {
        return try {
            val ownerId = requireOwnerId() ?: return Result.failure(Exception("未登录，无法删除计划"))
            planDao.deletePlanById(ownerId, planId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // ========== 进度管理 ==========
    
    override fun observeTodayProgress(): Flow<List<PlanProgress>> {
        val today = LocalDate.now().toEpochDay()
        return currentOwnerIdOrNull().flatMapLatest { ownerId ->
            if (ownerId.isNullOrBlank()) {
                flowOf(emptyList())
            } else {
                progressDao.observeProgressByDate(ownerId, today)
                    .map { entities -> mapper.progressToDomainList(entities) }
            }
        }
    }
    
    override fun observeProgressInRange(startDate: LocalDate, endDate: LocalDate): Flow<List<PlanProgress>> {
        val start = startDate.toEpochDay()
        val end = endDate.toEpochDay()
        return currentOwnerIdOrNull().flatMapLatest { ownerId ->
            if (ownerId.isNullOrBlank()) {
                flowOf(emptyList())
            } else {
                progressDao.observeProgressInDateRange(ownerId, start, end)
                    .map { entities -> mapper.progressToDomainList(entities) }
            }
        }
    }
    
    override suspend fun getProgress(planId: String, date: LocalDate): PlanProgress? {
        return progressDao.getProgress(planId, date.toEpochDay())?.let {
            mapper.progressToDomain(it)
        }
    }
    
    override suspend fun updateProgress(progress: PlanProgress): Result<Unit> {
        return try {
            val entity = mapper.progressToEntity(progress)
            progressDao.updateProgress(entity)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun incrementFocusTime(planId: String, date: LocalDate, minutes: Int): Result<Unit> {
        return try {
            progressDao.incrementFocusMinutes(
                planId = planId,
                date = date.toEpochDay(),
                minutes = minutes,
                updateTime = Instant.now().toEpochMilli()
            )
            
            // 检查是否达到目标
            val plan = getPlanById(planId)
            val progress = getProgress(planId, date)
            if (plan != null && progress != null) {
                if (progress.actualFocusMinutes >= plan.targetFocusMinutes) {
                    markPlanCompleted(planId, date)
                } else {
                    progressDao.updateStatus(
                        planId = planId,
                        date = date.toEpochDay(),
                        status = "IN_PROGRESS",
                        updateTime = Instant.now().toEpochMilli()
                    )
                }
            }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun markPlanCompleted(planId: String, date: LocalDate): Result<Unit> {
        return try {
            progressDao.markCompleted(
                planId = planId,
                date = date.toEpochDay(),
                status = "COMPLETED",
                completedAt = Instant.now().toEpochMilli(),
                updateTime = Instant.now().toEpochMilli()
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun markPlanMissed(planId: String, date: LocalDate): Result<Unit> {
        return try {
            progressDao.updateStatus(
                planId = planId,
                date = date.toEpochDay(),
                status = "MISSED",
                updateTime = Instant.now().toEpochMilli()
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // ========== 统计聚合 ==========
    
    override fun observeTodayStats(): Flow<TodayStats> {
        val today = LocalDate.now()
        return combine(
            observeTodayPlans(),
            observeTodayProgress()
        ) { plans, progressList ->
            val totalPlans = plans.size
            val completedPlans = progressList.count { it.status == PlanDailyStatus.COMPLETED }
            val totalFocusMinutes = progressList.sumOf { it.actualFocusMinutes }
            val averageCompletionRate = if (plans.isNotEmpty() && progressList.isNotEmpty()) {
                progressList.mapNotNull { progress ->
                    val plan = plans.find { it.id == progress.planId }
                    if (plan != null && plan.targetFocusMinutes > 0) {
                        (progress.actualFocusMinutes.toFloat() / plan.targetFocusMinutes * 100).coerceAtMost(100f)
                    } else null
                }.let { rates ->
                    if (rates.isNotEmpty()) rates.average().toFloat() else 0f
                }
            } else 0f
            
            TodayStats(
                date = today,
                totalPlans = totalPlans,
                completedPlans = completedPlans,
                totalFocusMinutes = totalFocusMinutes,
                averageCompletionRate = averageCompletionRate,
                planDetails = progressList.mapNotNull { progress ->
                    val plan = plans.find { it.id == progress.planId }
                    plan?.let {
                        PlanStatsDetail(
                            planId = plan.id,
                            title = plan.title,
                            targetMinutes = plan.targetFocusMinutes,
                            actualMinutes = progress.actualFocusMinutes,
                            status = progress.status
                        )
                    }
                }
            )
        }
    }
    
    override fun observeWeeklyStats(): Flow<WeeklyStats> {
        val today = LocalDate.now()
        val weekFields = WeekFields.ISO
        val startOfWeek = today.with(weekFields.dayOfWeek(), 1)
        val endOfWeek = startOfWeek.plusDays(6)
        
        val start = startOfWeek.toEpochDay()
        val end = endOfWeek.toEpochDay()

        return currentOwnerIdOrNull().flatMapLatest { ownerId ->
            if (ownerId.isNullOrBlank()) {
                flowOf(
                    WeeklyStats(
                        startDate = startOfWeek,
                        endDate = endOfWeek,
                        totalFocusMinutes = 0,
                        totalCompleted = 0,
                        totalPlans = 0,
                        completionRate = 0f,
                        dailyData = emptyList()
                    )
                )
            } else {
                progressDao.observeDailySummary(ownerId, start, end).map { dailySummaries ->
                    val totalFocusMinutes = dailySummaries.sumOf { it.totalMinutes }
                    val totalCompleted = dailySummaries.sumOf { it.completedPlans }
                    val totalPlans = dailySummaries.sumOf { it.totalPlans }
                    val completionRate = if (totalPlans > 0) {
                        (totalCompleted.toFloat() / totalPlans * 100)
                    } else 0f

                    val dailyData = dailySummaries.map {
                        DayStats(
                            date = LocalDate.ofEpochDay(it.date),
                            totalPlans = it.totalPlans,
                            completedPlans = it.completedPlans,
                            focusMinutes = it.totalMinutes
                        )
                    }

                    WeeklyStats(
                        startDate = startOfWeek,
                        endDate = endOfWeek,
                        totalFocusMinutes = totalFocusMinutes,
                        totalCompleted = totalCompleted,
                        totalPlans = totalPlans,
                        completionRate = completionRate,
                        dailyData = dailyData
                    )
                }
            }
        }
    }
    
    override fun observeMonthlySummary(): Flow<List<DayStats>> {
        val today = LocalDate.now()
        val startDate = today.minusDays(29)
        
        val start = startDate.toEpochDay()
        val end = today.toEpochDay()

        return currentOwnerIdOrNull().flatMapLatest { ownerId ->
            if (ownerId.isNullOrBlank()) {
                flowOf(emptyList())
            } else {
                progressDao.observeDailySummary(ownerId, start, end).map { summaries ->
                    summaries.map {
                        DayStats(
                            date = LocalDate.ofEpochDay(it.date),
                            totalPlans = it.totalPlans,
                            completedPlans = it.completedPlans,
                            focusMinutes = it.totalMinutes
                        )
                    }
                }
            }
        }
    }
    
    // ========== 后台任务 ==========
    
    override suspend fun autoMarkMissedPlans(): Result<Int> {
        return try {
            val ownerId = requireOwnerId() ?: return Result.success(0)
            val yesterday = LocalDate.now().minusDays(1).toEpochDay()
            val missedProgress = progressDao.getProgressByDateAndStatus(
                ownerId,
                yesterday,
                listOf("NOT_STARTED", "IN_PROGRESS")
            )
            
            missedProgress.forEach { progress ->
                progressDao.updateStatus(
                    planId = progress.planId,
                    date = progress.date,
                    status = "MISSED",
                    updateTime = Instant.now().toEpochMilli()
                )
            }
            
            Result.success(missedProgress.size)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
