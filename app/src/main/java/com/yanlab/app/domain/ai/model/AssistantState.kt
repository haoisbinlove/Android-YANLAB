package com.yanlab.app.domain.ai.model

import java.time.Instant

/**
 * AI 悬浮助手的运行状态描述，驱动 UI 的表情、提示语与动画。
 */
data class AssistantState(
    val status: AssistantStatus = AssistantStatus.IDLE,
    val mood: AssistantMood = AssistantMood.CALM,
    val hint: String? = null,
    val reminder: ReminderPayload? = null,
    val lastActiveAt: Instant = Instant.EPOCH,
    val isVoiceEnabled: Boolean = false
)

/** 用于区分 UI 展示层的表情（idle/thinking/alert 等） */
enum class AssistantMood {
    CALM,
    THINKING,
    SPEAKING,
    ALERT,
    SLEEPING,
    OFFLINE
}

/** 状态机节点，与 PlantUML 状态保持一致 */
enum class AssistantStatus {
    IDLE,
    LISTENING,
    THINKING,
    SPEAKING,
    ERROR,
    OFFLINE,
    SLEEPING
}
