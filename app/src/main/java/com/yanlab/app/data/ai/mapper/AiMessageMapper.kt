package com.yanlab.app.data.ai.mapper

import com.yanlab.app.data.ai.local.entity.AiMessageEntity
import com.yanlab.app.domain.ai.model.ChatAttachment
import com.yanlab.app.domain.ai.model.ChatMessage
import com.yanlab.app.domain.ai.model.MessageMeta
import com.yanlab.app.domain.ai.model.MessageRole
import com.yanlab.app.domain.ai.model.ProviderTag
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.Instant

@Singleton
class AiMessageMapper @Inject constructor(
    private val json: Json
) {
    private val attachmentSerializer = ListSerializer(ChatAttachment.serializer())

    fun toEntity(message: ChatMessage): AiMessageEntity {
        return AiMessageEntity(
            id = if (message.id == 0L) 0L else message.id,
            conversationId = message.conversationId,
            role = message.role.name,
            content = message.content,
            attachmentsJson = json.encodeToString(attachmentSerializer, message.attachments),
            provider = message.provider.name,
            createdAtMillis = message.createdAt.toEpochMilli(),
            traceId = message.meta.traceId,
            metadataJson = json.encodeToString(MessageMeta.serializer(), message.meta)
        )
    }

    fun fromEntity(entity: AiMessageEntity): ChatMessage {
        return ChatMessage(
            id = entity.id,
            conversationId = entity.conversationId,
            role = MessageRole.valueOf(entity.role),
            content = entity.content,
            attachments = runCatching {
                json.decodeFromString(attachmentSerializer, entity.attachmentsJson)
            }.getOrDefault(emptyList()),
            provider = runCatching { ProviderTag.valueOf(entity.provider) }.getOrDefault(ProviderTag.Local),
            createdAt = Instant.ofEpochMilli(entity.createdAtMillis),
            meta = runCatching {
                json.decodeFromString(MessageMeta.serializer(), entity.metadataJson)
            }.getOrDefault(MessageMeta(traceId = entity.traceId))
        )
    }
}
