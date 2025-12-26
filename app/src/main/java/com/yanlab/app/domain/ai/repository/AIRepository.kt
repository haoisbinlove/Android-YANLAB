package com.yanlab.app.domain.ai.repository

import com.yanlab.app.domain.ai.model.AIEvent
import com.yanlab.app.domain.ai.model.AIRequest
import com.yanlab.app.domain.ai.model.AssistantState
import com.yanlab.app.domain.ai.model.ChatMessage
import com.yanlab.app.domain.ai.model.KnowledgeEntry
import com.yanlab.app.domain.ai.model.PromptExample
import com.yanlab.app.domain.ai.model.ReminderPayload
import com.yanlab.app.domain.ai.model.SystemPrompt
import kotlinx.coroutines.flow.Flow

interface AIRepository {
    fun observeMessages(conversationId: String, limit: Int): Flow<List<ChatMessage>>

    suspend fun loadRecentMessages(conversationId: String, limit: Int): List<ChatMessage>

    suspend fun upsertMessage(message: ChatMessage)

    suspend fun upsertMessages(messages: List<ChatMessage>)

    fun streamCompletion(request: AIRequest): Flow<AIEvent>

    suspend fun loadSystemPrompt(): SystemPrompt

    suspend fun loadFewShotExamples(): List<PromptExample>

    suspend fun searchKnowledge(query: String, limit: Int = 3): List<KnowledgeEntry>

    fun observeAssistantState(): Flow<AssistantState>

    suspend fun updateAssistantState(state: AssistantState)

    suspend fun saveReminder(payload: ReminderPayload)

    suspend fun dismissReminder(reminderId: String)

    suspend fun getRecommendedQuestions(): List<String>
}
