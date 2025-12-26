package com.yanlab.app.presentation.planning

/**
 * 规划模块单次UI事件
 * 
 * 用于ViewModel向UI层发送单次事件（如导航、启动外部服务等）
 * 使用SharedFlow实现，避免状态持久化
 */
sealed class PlanningUiEvent {
    /**
     * 启动专注计时器
     * 
     * @param planId 计划ID
     * @param targetMinutes 目标时长（分钟）
     */
    data class StartFocusTimer(
        val planId: String,
        val targetMinutes: Int
    ) : PlanningUiEvent()
    
    /**
     * 显示Snackbar提示
     * 
     * @param message 提示消息
     */
    data class ShowSnackbar(
        val message: String
    ) : PlanningUiEvent()
    
    /**
     * 显示错误提示
     * 
     * @param error 错误信息
     */
    data class ShowError(
        val error: String
    ) : PlanningUiEvent()
}



