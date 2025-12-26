package com.yanlab.app.domain.ai.usecase

import com.yanlab.app.domain.ai.model.AIEvent
import com.yanlab.app.domain.ai.model.AIRequest
import com.yanlab.app.domain.ai.model.ChatMessage
import com.yanlab.app.domain.ai.model.MessageRole
import com.yanlab.app.domain.ai.model.ProviderTag
import com.yanlab.app.domain.ai.repository.AIRepository
import java.time.Instant
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onStart

class SendTextMessageUseCase @Inject constructor(
    private val repository: AIRepository
) {
    operator fun invoke(
        conversationId: String,
        content: String,
        locale: String,
        history: List<ChatMessage>
    ): Flow<AIEvent> {
        val trimmed = content.trim()
        require(trimmed.isNotEmpty()) { "content must not be blank" }

        val userMessage = ChatMessage(
            conversationId = conversationId,
            role = MessageRole.USER,
            content = trimmed,
            createdAt = Instant.now(),
            provider = ProviderTag.Local
        )

        val request = AIRequest(
            conversationId = conversationId,
            messages = history + userMessage,
            locale = locale
        )

        return repository.streamCompletion(request)
            .onStart { repository.upsertMessage(userMessage) }
    }
}
