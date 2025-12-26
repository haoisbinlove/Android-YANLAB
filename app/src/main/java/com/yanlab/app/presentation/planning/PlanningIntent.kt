package com.yanlab.app.presentation.planning

import java.time.LocalDate

/**
 * 规划模块用户意图
 * 
 * 定义所有用户可能的操作，ViewModel通过onIntent()统一处理
 */
sealed class PlanningIntent {
    /**
     * 创建新计划
     */
    data class CreatePlan(
        val title: String,
        val targetMinutes: Int,
        val note: String? = null
    ) : PlanningIntent()
    
    /**
     * 更新计划
     */
    data class UpdatePlan(
        val planId: String,
        val title: String,
        val targetMinutes: Int,
        val note: String? = null
    ) : PlanningIntent()
    
    /**
     * 删除计划
     */
    data class DeletePlan(val planId: String) : PlanningIntent()
    
    /**
     * 点击计划（弹出启动确认对话框）
     */
    data class StartPlanClick(val planId: String) : PlanningIntent()
    
    /**
     * 确认启动计划（启动番茄钟）
     */
    data class ConfirmStartPlan(val planId: String) : PlanningIntent()
    
    /**
     * 取消启动计划
     */
    object CancelStartPlan : PlanningIntent()
    
    /**
     * 手动标记计划为已完成
     */
    data class MarkPlanCompleted(val planId: String) : PlanningIntent()
    
    /**
     * 手动标记计划为未完成
     */
    data class MarkPlanMissed(val planId: String) : PlanningIntent()
    
    /**
     * 切换日期展开/折叠状态
     */
    data class ToggleDayExpansion(val date: LocalDate) : PlanningIntent()
    
    /**
     * 专注计时器tick更新
     */
    data class OnFocusTimerTick(val remainingSeconds: Int) : PlanningIntent()
    
    /**
     * 专注计时器完成
     */
    data class OnFocusTimerComplete(
        val planId: String,
        val actualMinutes: Int
    ) : PlanningIntent()
    
    /**
     * 显示新增计划对话框
     */
    object ShowAddPlanDialog : PlanningIntent()
    
    /**
     * 隐藏新增计划对话框
     */
    object HideAddPlanDialog : PlanningIntent()
    
    /**
     * 清除错误信息
     */
    object ClearError : PlanningIntent()
    
    /**
     * 清除Snackbar消息
     */
    object ClearSnackbar : PlanningIntent()
    
    /**
     * 暂停番茄钟
     */
    object PauseFocusTimer : PlanningIntent()
    
    /**
     * 恢复番茄钟
     */
    object ResumeFocusTimer : PlanningIntent()
    
    /**
     * 停止番茄钟
     */
    object StopFocusTimer : PlanningIntent()
}



