package com.yanlab.app.domain.planning.model

import java.time.Instant
import java.time.LocalDate
import java.util.UUID

/**
 * 计划项领域模型
 * 
 * @property id 计划唯一标识
 * @property title 计划名称
 * @property targetFocusMinutes 目标专注时长（分钟）
 * @property plannedDate 计划日期
 * @property createdAt 创建时间
 * @property note 备注（可选）
 */
data class PlanItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val targetFocusMinutes: Int,
    val plannedDate: LocalDate,
    val createdAt: Instant,
    val note: String? = null
) {
    init {
        require(title.isNotBlank()) { "计划名称不能为空" }
        require(targetFocusMinutes > 0) { "目标时长必须大于0分钟" }
    }
}



