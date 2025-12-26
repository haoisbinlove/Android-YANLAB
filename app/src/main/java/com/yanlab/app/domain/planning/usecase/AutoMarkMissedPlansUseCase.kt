package com.yanlab.app.domain.planning.usecase

import com.yanlab.app.domain.planning.repository.PlanningRepository
import javax.inject.Inject

/**
 * 自动标记未完成计划UseCase
 * 
 * 职责：
 * - 查找昨日未完成的计划（NOT_STARTED或IN_PROGRESS）
 * - 批量标记为MISSED
 * - 返回标记数量
 * 
 * 使用场景：
 * - 每日凌晨自动执行（WorkManager）
 * - 应用启动时检查执行
 */
class AutoMarkMissedPlansUseCase @Inject constructor(
    private val repository: PlanningRepository
) {
    /**
     * 自动标记昨日未完成计划
     * 
     * @return Result<Int> 成功返回标记的计划数量，失败返回异常
     */
    suspend operator fun invoke(): Result<Int> {
        return repository.autoMarkMissedPlans()
    }
}



