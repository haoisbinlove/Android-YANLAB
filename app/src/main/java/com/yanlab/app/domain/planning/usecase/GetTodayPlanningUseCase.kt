package com.yanlab.app.domain.planning.usecase

import com.yanlab.app.domain.planning.model.PlanItem
import com.yanlab.app.domain.planning.repository.PlanningRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * 获取今日计划UseCase
 * 
 * 职责：
 * - 提供今日计划列表的Flow
 * - 数据源来自Repository
 */
class GetTodayPlanningUseCase @Inject constructor(
    private val repository: PlanningRepository
) {
    /**
     * 观察今日计划列表
     * 
     * @return Flow<List<PlanItem>> 今日计划列表的Flow
     */
    operator fun invoke(): Flow<List<PlanItem>> {
        return repository.observeTodayPlans()
    }
}



