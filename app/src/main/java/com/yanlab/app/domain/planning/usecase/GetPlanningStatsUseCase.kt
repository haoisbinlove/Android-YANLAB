package com.yanlab.app.domain.planning.usecase

import com.yanlab.app.domain.planning.model.DayStats
import com.yanlab.app.domain.planning.model.TodayStats
import com.yanlab.app.domain.planning.model.WeeklyStats
import com.yanlab.app.domain.planning.repository.PlanningRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * 获取规划统计UseCase
 * 
 * 职责：
 * - 提供今日统计Flow
 * - 提供本周统计Flow
 * - 提供30日汇总Flow
 */
class GetPlanningStatsUseCase @Inject constructor(
    private val repository: PlanningRepository
) {
    /**
     * 观察今日统计
     * 
     * @return Flow<TodayStats> 今日统计Flow
     */
    fun getTodayStats(): Flow<TodayStats> {
        return repository.observeTodayStats()
    }
    
    /**
     * 观察本周统计
     * 
     * @return Flow<WeeklyStats> 本周统计Flow
     */
    fun getWeeklyStats(): Flow<WeeklyStats> {
        return repository.observeWeeklyStats()
    }
    
    /**
     * 观察月度汇总（最近30天）
     * 
     * @return Flow<List<DayStats>> 月度汇总Flow
     */
    fun getMonthlySummary(): Flow<List<DayStats>> {
        return repository.observeMonthlySummary()
    }
}



