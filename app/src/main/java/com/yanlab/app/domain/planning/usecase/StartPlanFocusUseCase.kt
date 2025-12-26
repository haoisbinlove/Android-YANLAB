package com.yanlab.app.domain.planning.usecase

import com.yanlab.app.domain.planning.model.PlanDailyStatus
import com.yanlab.app.domain.planning.model.PlanItem
import com.yanlab.app.domain.planning.repository.PlanningRepository
import java.time.LocalDate
import javax.inject.Inject

/**
 * 启动计划专注UseCase
 * 
 * 职责：
 * - 验证计划存在性
 * - 更新计划状态为IN_PROGRESS
 * - 返回计划信息供番茄钟使用
 */
class StartPlanFocusUseCase @Inject constructor(
    private val repository: PlanningRepository
) {
    /**
     * 启动计划专注
     * 
     * @param planId 计划ID
     * @param date 日期（默认今天）
     * @return Result<PlanItem> 成功返回计划对象，失败返回异常
     */
    suspend operator fun invoke(
        planId: String,
        date: LocalDate = LocalDate.now()
    ): Result<PlanItem> {
        return try {
            // 获取计划
            val plan = repository.getPlanById(planId)
                ?: return Result.failure(Exception("计划不存在"))
            
            // 获取进度并更新状态为进行中
            val progress = repository.getProgress(planId, date)
            if (progress != null && progress.status == PlanDailyStatus.NOT_STARTED) {
                repository.updateProgress(
                    progress.copy(status = PlanDailyStatus.IN_PROGRESS)
                )
            }
            
            Result.success(plan)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}



