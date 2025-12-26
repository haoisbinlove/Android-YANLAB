package com.yanlab.app.domain.ai.model

/**
 * 智能提醒类型，来源于多板块事件总线。
 */
enum class ReminderType {
    STUDY_REVIEW,
    REST_BREAK,
    PLAN_DEADLINE,
    HABIT_CHECKIN,
    FOCUS_SESSION,
    ENTERTAINMENT_BREAK,
    CUSTOM
}

/**
 * 提醒载荷，兼容事件总线 schema。
 */
data class ReminderPayload(
    val reminderId: String,
    val type: ReminderType,
    val title: String,
    val nextAction: String? = null,
    val source: String? = null,
    val importance: ReminderImportance = ReminderImportance.MEDIUM,
    val language: String = "zh-CN",
    val expireAtMillis: Long? = null
)

enum class ReminderImportance { LOW, MEDIUM, HIGH }
