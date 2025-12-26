package com.yanlab.app.domain.ai.model

sealed interface AIEvent {
    data class Delta(
        val conversationId: String,
        val text: String,
        val provider: ProviderTag,
        val usage: TokenUsage? = null,
        val finishReason: FinishReason? = null
    ) : AIEvent

    data class Final(
        val response: AIResponse
    ) : AIEvent

    data class Error(
        val conversationId: String,
        val code: AIErrorCode,
        val message: String
    ) : AIEvent
}

enum class AIErrorCode {
    NETWORK,
    RATE_LIMIT,
    MODERATION,
    CONTEXT_EXCEEDED,
    PERMISSION,
    UNKNOWN
}
