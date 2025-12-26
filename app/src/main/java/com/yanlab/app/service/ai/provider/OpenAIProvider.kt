package com.yanlab.app.service.ai.provider

import com.yanlab.app.domain.ai.model.AIEvent
import com.yanlab.app.domain.ai.model.AIRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OpenAIProvider @Inject constructor() : AIProvider {

    override val id: String = "openai"
    override val displayName: String = "OpenAI"

    override suspend fun isAvailable(): Boolean = false

    override fun stream(request: AIRequest): Flow<AIEvent> = flow {
        emit(
            AIEvent.Error(
                conversationId = request.conversationId,
                code = com.yanlab.app.domain.ai.model.AIErrorCode.UNKNOWN,
                message = "OpenAI Provider 尚未启用"
            )
        )
    }
}
