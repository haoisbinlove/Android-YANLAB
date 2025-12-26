package com.yanlab.app.domain.planning.usecase

import com.yanlab.app.domain.planning.model.PlanItem
import com.yanlab.app.domain.planning.repository.PlanningRepository
import java.time.Instant
import java.time.LocalDate
import javax.inject.Inject

/**
 * 创建计划UseCase
 * 
 * 职责：
 * - 验证输入参数
 * - 构建PlanItem对象
 * - 调用Repository创建计划
 * - 自动创建初始进度记录（由Repository处理）
 */
class CreatePlanUseCase @Inject constructor(
    private val repository: PlanningRepository
) {
    /**
     * 创建新计划
     * 
     * @param title 计划名称（将自动trim）
     * @param targetFocusMinutes 目标专注时长（分钟）
     * @param plannedDate 计划日期（默认今天）
     * @param note 备注（可选）
     * @return Result<String> 成功返回计划ID，失败返回异常
     */
    suspend operator fun invoke(
        title: String,
        targetFocusMinutes: Int,
        plannedDate: LocalDate = LocalDate.now(),
        note: String? = null
    ): Result<String> {
        return try {
            // 创建计划对象（PlanItem的init会进行参数校验）
            val plan = PlanItem(
                title = title.trim(),
                targetFocusMinutes = targetFocusMinutes,
                plannedDate = plannedDate,
                createdAt = Instant.now(),
                note = note?.trim()
            )
            
            // 调用Repository创建（Repository会检查重复）
            repository.createPlan(plan)
        } catch (e: IllegalArgumentException) {
            // 捕获PlanItem初始化时的验证异常
            Result.failure(e)
        }
    }
}



