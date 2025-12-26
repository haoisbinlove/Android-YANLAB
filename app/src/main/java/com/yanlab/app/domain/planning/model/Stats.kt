package com.yanlab.app.domain.planning.model

import java.time.LocalDate

/**
 * 今日统计数据
 */
data class TodayStats(
    val date: LocalDate,
    val totalPlans: Int,
    val completedPlans: Int,
    val totalFocusMinutes: Int,
    val averageCompletionRate: Float,
    val planDetails: List<PlanStatsDetail>
)

/**
 * 计划统计详情
 */
data class PlanStatsDetail(
    val planId: String,
    val title: String,
    val targetMinutes: Int,
    val actualMinutes: Int,
    val status: PlanDailyStatus
)

/**
 * 本周统计数据
 */
data class WeeklyStats(
    val startDate: LocalDate,
    val endDate: LocalDate,
    val totalFocusMinutes: Int,
    val totalCompleted: Int,
    val totalPlans: Int,
    val completionRate: Float,
    val dailyData: List<DayStats>
)

/**
 * 每日统计数据
 */
data class DayStats(
    val date: LocalDate,
    val totalPlans: Int,
    val completedPlans: Int,
    val focusMinutes: Int
) {
    val completionRate: Float
        get() = if (totalPlans > 0) completedPlans.toFloat() / totalPlans * 100 else 0f
}



