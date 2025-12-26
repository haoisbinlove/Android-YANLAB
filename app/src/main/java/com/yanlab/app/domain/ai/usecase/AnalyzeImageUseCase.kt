package com.yanlab.app.domain.ai.usecase

import com.yanlab.app.domain.ai.model.AIEvent
import com.yanlab.app.domain.ai.model.AIRequest
import com.yanlab.app.domain.ai.model.AttachmentType
import com.yanlab.app.domain.ai.model.ChatAttachment
import com.yanlab.app.domain.ai.model.ChatMessage
import com.yanlab.app.domain.ai.model.MessageRole
import com.yanlab.app.domain.ai.model.ProviderTag
import com.yanlab.app.domain.ai.repository.AIRepository
import java.time.Instant
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onStart

class AnalyzeImageUseCase @Inject constructor(
    private val repository: AIRepository
) {
    operator fun invoke(
        conversationId: String,
        imageUri: String,
        locale: String,
        history: List<ChatMessage>
    ): Flow<AIEvent> {
        val attachment = ChatAttachment(
            id = imageUri,
            type = AttachmentType.IMAGE,
            uri = imageUri
        )
        val userMessage = ChatMessage(
            conversationId = conversationId,
            role = MessageRole.USER,
            content = "【图像提问】",
            attachments = listOf(attachment),
            provider = ProviderTag.Local,
            createdAt = Instant.now()
        )

        val request = AIRequest(
            conversationId = conversationId,
            messages = history + userMessage,
            attachments = listOf(attachment),
            locale = locale,
            mode = com.yanlab.app.domain.ai.model.InteractionMode.IMAGE
        )

        return repository.streamCompletion(request)
            .onStart { repository.upsertMessage(userMessage) }
    }
}
