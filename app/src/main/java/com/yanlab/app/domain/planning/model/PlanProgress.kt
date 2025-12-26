package com.yanlab.app.domain.planning.model

import java.time.Instant
import java.time.LocalDate

/**
 * 计划进度领域模型
 * 
 * @property planId 关联的计划ID
 * @property date 进度日期
 * @property actualFocusMinutes 实际专注时长（分钟）
 * @property status 计划状态
 * @property completedAt 完成时间（可选）
 * @property lastUpdateAt 最后更新时间
 */
data class PlanProgress(
    val planId: String,
    val date: LocalDate,
    val actualFocusMinutes: Int,
    val status: PlanDailyStatus,
    val completedAt: Instant? = null,
    val lastUpdateAt: Instant
)

/**
 * 计划每日状态枚举
 */
enum class PlanDailyStatus {
    /** 未开始 */
    NOT_STARTED,
    
    /** 进行中 */
    IN_PROGRESS,
    
    /** 已完成 */
    COMPLETED,
    
    /** 未完成（过期） */
    MISSED
}



