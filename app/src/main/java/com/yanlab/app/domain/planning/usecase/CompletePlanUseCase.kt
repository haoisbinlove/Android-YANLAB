package com.yanlab.app.domain.planning.usecase

import com.yanlab.app.domain.planning.repository.PlanningRepository
import java.time.LocalDate
import javax.inject.Inject

/**
 * 完成计划UseCase
 * 
 * 职责：
 * - 累加专注时长
 * - 检查是否达到目标时长
 * - 自动标记完成状态（由Repository的incrementFocusTime处理）
 */
class CompletePlanUseCase @Inject constructor(
    private val repository: PlanningRepository
) {
    /**
     * 完成一个专注周期，累加时长
     * 
     * @param planId 计划ID
     * @param actualMinutes 实际专注时长（分钟）
     * @param date 日期（默认今天）
     * @return Result<Boolean> 成功返回是否达到目标，失败返回异常
     */
    suspend operator fun invoke(
        planId: String,
        actualMinutes: Int,
        date: LocalDate = LocalDate.now()
    ): Result<Boolean> {
        return try {
            // 增加专注时长（Repository会自动检查并更新状态）
            repository.incrementFocusTime(planId, date, actualMinutes)
            
            // 检查是否达到目标
            val plan = repository.getPlanById(planId)
            val progress = repository.getProgress(planId, date)
            
            val isCompleted = if (plan != null && progress != null) {
                progress.actualFocusMinutes >= plan.targetFocusMinutes
            } else false
            
            Result.success(isCompleted)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}



