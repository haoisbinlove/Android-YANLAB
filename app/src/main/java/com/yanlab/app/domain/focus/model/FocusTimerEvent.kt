package com.yanlab.app.domain.focus.model

import java.time.Instant

/**
 * 番茄钟事件
 * 
 * 职责：
 * - 定义番茄钟的各种事件类型
 * - 用于FocusTimerController向外部发送状态变化通知
 * 
 * 事件类型：
 * - Started: 番茄钟开始
 * - Tick: 倒计时更新（每秒）
 * - Paused: 番茄钟暂停
 * - Resumed: 番茄钟恢复
 * - Completed: 番茄钟完成
 * - Cancelled: 番茄钟取消
 */
sealed class FocusTimerEvent {
    
    /**
     * 番茄钟开始事件
     * 
     * @param sessionId 专注会话ID
     * @param planId 关联的计划ID（可为null）
     * @param durationMinutes 目标时长（分钟）
     * @param startTime 开始时间
     */
    data class Started(
        val sessionId: String,
        val planId: String?,
        val durationMinutes: Int,
        val startTime: Instant
    ) : FocusTimerEvent()
    
    /**
     * 倒计时更新事件（每秒触发）
     * 
     * @param planId 关联的计划ID（可为null）
     * @param remainingSeconds 剩余秒数
     * @param elapsedSeconds 已经过秒数
     */
    data class Tick(
        val planId: String?,
        val remainingSeconds: Int,
        val elapsedSeconds: Int
    ) : FocusTimerEvent()
    
    /**
     * 番茄钟暂停事件
     * 
     * @param planId 关联的计划ID（可为null）
     * @param remainingSeconds 暂停时的剩余秒数
     */
    data class Paused(
        val planId: String?,
        val remainingSeconds: Int
    ) : FocusTimerEvent()
    
    /**
     * 番茄钟恢复事件
     * 
     * @param planId 关联的计划ID（可为null）
     * @param remainingSeconds 恢复时的剩余秒数
     */
    data class Resumed(
        val planId: String?,
        val remainingSeconds: Int
    ) : FocusTimerEvent()
    
    /**
     * 番茄钟完成事件
     * 
     * @param planId 关联的计划ID（可为null）
     * @param actualMinutes 实际专注时长（分钟）
     * @param endTime 结束时间
     */
    data class Completed(
        val planId: String?,
        val actualMinutes: Int,
        val endTime: Instant
    ) : FocusTimerEvent()
    
    /**
     * 番茄钟取消事件
     * 
     * @param planId 关联的计划ID（可为null）
     * @param actualMinutes 实际专注时长（分钟）
     * @param endTime 取消时间（可为null）
     */
    data class Cancelled(
        val planId: String?,
        val actualMinutes: Int,
        val endTime: Instant?
    ) : FocusTimerEvent()
}







