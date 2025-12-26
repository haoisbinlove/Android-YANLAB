package com.yanlab.app.data.ai.local

import com.yanlab.app.data.ai.mapper.AiMessageMapper
import com.yanlab.app.domain.ai.model.ChatMessage
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class LocalHistory @Inject constructor(
    private val dao: AIDao,
    private val mapper: AiMessageMapper
) {
    fun observeMessages(conversationId: String, limit: Int): Flow<List<ChatMessage>> {
        return dao.observeMessages(conversationId, limit).map { entities ->
            entities.sortedBy { it.createdAtMillis }.map(mapper::fromEntity)
        }
    }

    suspend fun loadMessages(conversationId: String, limit: Int): List<ChatMessage> {
        return dao.loadMessages(conversationId, limit)
            .sortedBy { it.createdAtMillis }
            .map(mapper::fromEntity)
    }

    suspend fun upsert(message: ChatMessage) {
        dao.upsertMessage(mapper.toEntity(message))
    }

    suspend fun upsertAll(messages: List<ChatMessage>) {
        dao.upsertMessages(messages.map(mapper::toEntity))
    }
}
