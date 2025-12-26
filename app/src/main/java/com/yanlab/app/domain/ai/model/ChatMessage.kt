package com.yanlab.app.domain.ai.model

import java.time.Instant
import java.util.UUID
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * 单条 AI 对话消息，既可来自用户也可来自助手。
 */
data class ChatMessage(
    val id: Long = 0L,
    val conversationId: String,
    val role: MessageRole,
    val content: String,
    val attachments: List<ChatAttachment> = emptyList(),
    val provider: ProviderTag = ProviderTag.Local,
    val createdAt: Instant = Instant.now(),
    val meta: MessageMeta = MessageMeta()
)

@Serializable
data class MessageMeta(
    val traceId: String = UUID.randomUUID().toString(),
    val tokenUsage: TokenUsage? = null,
    val moderationTag: ModerationTag = ModerationTag.CLEAN,
    val replyTo: Long? = null
)

@Serializable
data class TokenUsage(
    val promptTokens: Int,
    val completionTokens: Int,
    val totalTokens: Int = promptTokens + completionTokens
)

@Serializable
enum class ModerationTag { CLEAN, FLAGGED, BLOCKED }

@Serializable
enum class ProviderTag {
    @SerialName("openai")
    OpenAI,

    @SerialName("gemini")
    Gemini,

    @SerialName("qwen")
    Qwen,

    @SerialName("local")
    Local
}

@Serializable
data class ChatAttachment(
    val id: String,
    val type: AttachmentType,
    val uri: String,
    val description: String? = null,
    val extra: Map<String, String> = emptyMap()
)

@Serializable
enum class AttachmentType { AUDIO, IMAGE, REMINDER }

@Serializable
enum class MessageRole { USER, ASSISTANT, SYSTEM }
