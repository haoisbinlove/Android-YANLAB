package com.yanlab.app.domain.planning.repository

import com.yanlab.app.domain.planning.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

/**
 * Fake PlanningRepository for testing
 * 
 * 用于UseCase单元测试的Fake实现
 */
class FakePlanningRepository : PlanningRepository {
    
    // 存储
    private val plans = mutableMapOf<String, PlanItem>()
    private val progress = mutableMapOf<String, PlanProgress>() // key: "planId_date"
    private val plansFlow = MutableStateFlow<List<PlanItem>>(emptyList())
    private val progressFlow = MutableStateFlow<List<PlanProgress>>(emptyList())
    
    // 测试控制标志
    var shouldThrowError = false
    var errorMessage = "Test error"
    
    // ========== 计划 CRUD ==========
    
    override fun observeTodayPlans(): Flow<List<PlanItem>> {
        val today = LocalDate.now()
        return plansFlow.map { list ->
            list.filter { it.plannedDate == today }
        }
    }
    
    override fun observePlansInRange(startDate: LocalDate, endDate: LocalDate): Flow<List<PlanItem>> {
        return plansFlow.map { list ->
            list.filter { it.plannedDate >= startDate && it.plannedDate <= endDate }
        }
    }
    
    override suspend fun getPlanById(planId: String): PlanItem? {
        if (shouldThrowError) throw Exception(errorMessage)
        return plans[planId]
    }
    
    override suspend fun createPlan(plan: PlanItem): Result<String> {
        return try {
            if (shouldThrowError) return Result.failure(Exception(errorMessage))
            
            // 检查重复
            val existingPlan = plans.values.find {
                it.plannedDate == plan.plannedDate && it.title == plan.title
            }
            if (existingPlan != null) {
                return Result.failure(Exception("当天已存在同名计划"))
            }
            
            // 插入计划
            plans[plan.id] = plan
            
            // 创建初始进度
            val progressKey = "${plan.id}_${plan.plannedDate.toEpochDay()}"
            progress[progressKey] = PlanProgress(
                planId = plan.id,
                date = plan.plannedDate,
                actualFocusMinutes = 0,
                status = PlanDailyStatus.NOT_STARTED,
                completedAt = null,
                lastUpdateAt = plan.createdAt
            )
            
            updateFlows()
            Result.success(plan.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun updatePlan(plan: PlanItem): Result<Unit> {
        return try {
            if (shouldThrowError) return Result.failure(Exception(errorMessage))
            plans[plan.id] = plan
            updateFlows()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun deletePlan(planId: String): Result<Unit> {
        return try {
            if (shouldThrowError) return Result.failure(Exception(errorMessage))
            plans.remove(planId)
            progress.entries.removeIf { it.value.planId == planId }
            updateFlows()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // ========== 进度管理 ==========
    
    override fun observeTodayProgress(): Flow<List<PlanProgress>> {
        val today = LocalDate.now()
        return progressFlow.map { list ->
            list.filter { it.date == today }
        }
    }
    
    override fun observeProgressInRange(startDate: LocalDate, endDate: LocalDate): Flow<List<PlanProgress>> {
        return progressFlow.map { list ->
            list.filter { it.date >= startDate && it.date <= endDate }
        }
    }
    
    override suspend fun getProgress(planId: String, date: LocalDate): PlanProgress? {
        if (shouldThrowError) throw Exception(errorMessage)
        val key = "${planId}_${date.toEpochDay()}"
        return progress[key]
    }
    
    override suspend fun updateProgress(progressItem: PlanProgress): Result<Unit> {
        return try {
            if (shouldThrowError) return Result.failure(Exception(errorMessage))
            val key = "${progressItem.planId}_${progressItem.date.toEpochDay()}"
            progress[key] = progressItem
            updateFlows()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun incrementFocusTime(planId: String, date: LocalDate, minutes: Int): Result<Unit> {
        return try {
            if (shouldThrowError) return Result.failure(Exception(errorMessage))
            
            val key = "${planId}_${date.toEpochDay()}"
            val current = progress[key] ?: return Result.failure(Exception("进度不存在"))
            val plan = plans[planId] ?: return Result.failure(Exception("计划不存在"))
            
            val newActualMinutes = current.actualFocusMinutes + minutes
            val newStatus = if (newActualMinutes >= plan.targetFocusMinutes) {
                PlanDailyStatus.COMPLETED
            } else {
                PlanDailyStatus.IN_PROGRESS
            }
            
            progress[key] = current.copy(
                actualFocusMinutes = newActualMinutes,
                status = newStatus,
                lastUpdateAt = java.time.Instant.now()
            )
            
            updateFlows()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun markPlanCompleted(planId: String, date: LocalDate): Result<Unit> {
        return try {
            if (shouldThrowError) return Result.failure(Exception(errorMessage))
            val key = "${planId}_${date.toEpochDay()}"
            val current = progress[key] ?: return Result.failure(Exception("进度不存在"))
            progress[key] = current.copy(
                status = PlanDailyStatus.COMPLETED,
                completedAt = java.time.Instant.now()
            )
            updateFlows()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun markPlanMissed(planId: String, date: LocalDate): Result<Unit> {
        return try {
            if (shouldThrowError) return Result.failure(Exception(errorMessage))
            val key = "${planId}_${date.toEpochDay()}"
            val current = progress[key] ?: return Result.failure(Exception("进度不存在"))
            progress[key] = current.copy(status = PlanDailyStatus.MISSED)
            updateFlows()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // ========== 统计聚合 ==========
    
    override fun observeTodayStats(): Flow<TodayStats> {
        val today = LocalDate.now()
        return plansFlow.map { planList ->
            val todayPlans = planList.filter { it.plannedDate == today }
            val todayProgress = progress.values.filter { it.date == today }
            
            val totalPlans = todayPlans.size
            val completedPlans = todayProgress.count { it.status == PlanDailyStatus.COMPLETED }
            val totalFocusMinutes = todayProgress.sumOf { it.actualFocusMinutes }
            val averageCompletionRate = if (todayPlans.isNotEmpty()) {
                todayProgress.mapNotNull { prog ->
                    val plan = todayPlans.find { it.id == prog.planId }
                    plan?.let {
                        (prog.actualFocusMinutes.toFloat() / plan.targetFocusMinutes * 100).coerceAtMost(100f)
                    }
                }.average().toFloat()
            } else 0f
            
            TodayStats(
                date = today,
                totalPlans = totalPlans,
                completedPlans = completedPlans,
                totalFocusMinutes = totalFocusMinutes,
                averageCompletionRate = averageCompletionRate,
                planDetails = todayProgress.mapNotNull { prog ->
                    val plan = todayPlans.find { it.id == prog.planId }
                    plan?.let {
                        PlanStatsDetail(
                            planId = plan.id,
                            title = plan.title,
                            targetMinutes = plan.targetFocusMinutes,
                            actualMinutes = prog.actualFocusMinutes,
                            status = prog.status
                        )
                    }
                }
            )
        }
    }
    
    override fun observeWeeklyStats(): Flow<WeeklyStats> {
        return plansFlow.map {
            WeeklyStats(
                startDate = LocalDate.now().minusDays(6),
                endDate = LocalDate.now(),
                totalFocusMinutes = 0,
                totalCompleted = 0,
                totalPlans = 0,
                completionRate = 0f,
                dailyData = emptyList()
            )
        }
    }
    
    override fun observeMonthlySummary(): Flow<List<DayStats>> {
        return plansFlow.map { emptyList() }
    }
    
    // ========== 后台任务 ==========
    
    override suspend fun autoMarkMissedPlans(): Result<Int> {
        return try {
            if (shouldThrowError) return Result.failure(Exception(errorMessage))
            
            val yesterday = LocalDate.now().minusDays(1)
            val missedList = progress.values.filter {
                it.date == yesterday && 
                (it.status == PlanDailyStatus.NOT_STARTED || it.status == PlanDailyStatus.IN_PROGRESS)
            }
            
            missedList.forEach { prog ->
                val key = "${prog.planId}_${prog.date.toEpochDay()}"
                progress[key] = prog.copy(status = PlanDailyStatus.MISSED)
            }
            
            updateFlows()
            Result.success(missedList.size)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // ========== 测试辅助方法 ==========
    
    fun addPlan(plan: PlanItem) {
        plans[plan.id] = plan
        val progressKey = "${plan.id}_${plan.plannedDate.toEpochDay()}"
        progress[progressKey] = PlanProgress(
            planId = plan.id,
            date = plan.plannedDate,
            actualFocusMinutes = 0,
            status = PlanDailyStatus.NOT_STARTED,
            completedAt = null,
            lastUpdateAt = plan.createdAt
        )
        updateFlows()
    }
    
    fun addProgress(progressItem: PlanProgress) {
        val key = "${progressItem.planId}_${progressItem.date.toEpochDay()}"
        progress[key] = progressItem
        updateFlows()
    }
    
    fun clear() {
        plans.clear()
        progress.clear()
        updateFlows()
    }
    
    private fun updateFlows() {
        plansFlow.value = plans.values.toList()
        progressFlow.value = progress.values.toList()
    }
}



