package com.yanlab.app.domain.ai.model

import java.util.UUID

/**
 * 向 Provider 发送请求时的标准结构。
 */
data class AIRequest(
    val conversationId: String,
    val messages: List<ChatMessage>,
    val attachments: List<ChatAttachment> = emptyList(),
    val locale: String = "zh-CN",
    val mode: InteractionMode = InteractionMode.TEXT,
    val traceId: String = UUID.randomUUID().toString()
)

data class AIResponse(
    val conversationId: String,
    val content: String,
    val provider: ProviderTag,
    val usage: TokenUsage? = null,
    val finishReason: FinishReason = FinishReason.COMPLETED
)
