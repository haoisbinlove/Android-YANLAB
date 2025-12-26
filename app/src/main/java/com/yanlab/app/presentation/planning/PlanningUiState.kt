package com.yanlab.app.presentation.planning

import com.yanlab.app.domain.planning.model.*
import java.time.LocalDate

/**
 * 规划模块UI状态
 * 
 * 包含：
 * - 专注计时器状态
 * - 今日计划列表
 * - 统计数据（今日/本周/月度）
 * - UI交互状态（对话框、加载、错误等）
 */
data class PlanningUiState(
    val focusTimerState: FocusTimerState = FocusTimerState.Idle,
    val todayPlans: List<TodayPlanUiModel> = emptyList(),
    val todaySummary: TodayStatsUiModel = TodayStatsUiModel(),
    val weeklySummary: WeeklyStatsUiModel = WeeklyStatsUiModel(),
    val monthlySummary: List<DayStatsUiModel> = emptyList(),
    val isAddingPlan: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val snackbarMessage: String? = null,
    val selectedPlanId: String? = null,
    val showStartConfirmDialog: Boolean = false
)

// ========== UI Models ==========

/**
 * 今日计划UI Model
 */
data class TodayPlanUiModel(
    val id: String,
    val title: String,
    val targetMinutes: Int,
    val actualMinutes: Int,
    val status: PlanStatusUi,
    val note: String?,
    val completionRate: Float,
    val isRunning: Boolean = false
)

/**
 * 计划状态（UI层）
 */
enum class PlanStatusUi {
    NOT_STARTED,    // 未开始
    IN_PROGRESS,    // 进行中
    COMPLETED,      // 已完成
    MISSED          // 未完成（已过期）
}

/**
 * 今日统计UI Model
 */
data class TodayStatsUiModel(
    val totalPlans: Int = 0,
    val completedPlans: Int = 0,
    val totalFocusMinutes: Int = 0,
    val averageCompletionRate: Float = 0f,
    val completionRateText: String = "0%",
    val totalTimeText: String = "0分钟",
    val focusBreakdown: List<FocusBreakdownItem> = emptyList()
)

data class FocusBreakdownItem(
    val label: String,
    val minutes: Int
)

/**
 * 本周统计UI Model
 */
data class WeeklyStatsUiModel(
    val weekRange: String = "",
    val totalFocusMinutes: Int = 0,
    val totalCompleted: Int = 0,
    val totalPlans: Int = 0,
    val completionRate: Float = 0f,
    val dailyData: List<DayStatsUiModel> = emptyList(),
    val chartData: List<ChartPoint> = emptyList()
)

/**
 * 日统计UI Model
 */
data class DayStatsUiModel(
    val date: LocalDate,
    val dateText: String,
    val totalPlans: Int,
    val completedPlans: Int,
    val focusMinutes: Int,
    val completionRate: Float,
    val plans: List<TodayPlanUiModel> = emptyList(),
    val isExpanded: Boolean = false
)

/**
 * 图表数据点
 */
data class ChartPoint(
    val x: Float,
    val y: Float,
    val label: String
)

/**
 * 专注计时器状态
 */
sealed class FocusTimerState {
    /**
     * 空闲状态
     */
    object Idle : FocusTimerState()
    
    /**
     * 运行中
     */
    data class Running(
        val planId: String,
        val planTitle: String,
        val remainingSeconds: Int,
        val totalSeconds: Int
    ) : FocusTimerState()
    
    /**
     * 暂停中
     */
    data class Paused(
        val planId: String,
        val planTitle: String,
        val remainingSeconds: Int,
        val totalSeconds: Int
    ) : FocusTimerState()
    
    /**
     * 已完成
     */
    data class Completed(
        val planId: String,
        val planTitle: String,
        val actualMinutes: Int
    ) : FocusTimerState()
}



