package com.yanlab.app.domain.ai.model

enum class InteractionMode {
    TEXT,
    VOICE,
    IMAGE,
    AUTO
}

enum class FinishReason {
    COMPLETED,
    LENGTH,
    CONTENT_FILTER,
    TOOL_CALL,
    ERROR
}
