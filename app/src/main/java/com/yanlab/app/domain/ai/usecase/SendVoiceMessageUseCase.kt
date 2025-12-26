package com.yanlab.app.domain.ai.usecase

import com.yanlab.app.domain.ai.model.AIEvent
import com.yanlab.app.domain.ai.model.ChatMessage
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class SendVoiceMessageUseCase @Inject constructor(
    private val sendTextMessageUseCase: SendTextMessageUseCase
) {
    operator fun invoke(
        conversationId: String,
        transcript: String,
        locale: String,
        history: List<ChatMessage>
    ): Flow<AIEvent> {
        return sendTextMessageUseCase(
            conversationId = conversationId,
            content = transcript,
            locale = locale,
            history = history
        )
    }
}
