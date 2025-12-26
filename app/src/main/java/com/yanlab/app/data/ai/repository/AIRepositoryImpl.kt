package com.yanlab.app.data.ai.repository

import com.yanlab.app.data.ai.local.AIPreferences
import com.yanlab.app.data.ai.local.LocalHistory
import com.yanlab.app.data.ai.prompt.SystemPromptProvider
import com.yanlab.app.domain.ai.model.AIEvent
import com.yanlab.app.domain.ai.model.AIRequest
import com.yanlab.app.domain.ai.model.AssistantMood
import com.yanlab.app.domain.ai.model.AssistantState
import com.yanlab.app.domain.ai.model.AssistantStatus
import com.yanlab.app.domain.ai.model.ChatMessage
import com.yanlab.app.domain.ai.model.KnowledgeEntry
import com.yanlab.app.domain.ai.model.PromptExample
import com.yanlab.app.domain.ai.model.ReminderImportance
import com.yanlab.app.domain.ai.model.ReminderPayload
import com.yanlab.app.domain.ai.model.SystemPrompt
import com.yanlab.app.domain.ai.repository.AIRepository
import com.yanlab.app.service.ai.AIConversationService
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

@Singleton
class AIRepositoryImpl @Inject constructor(
    private val localHistory: LocalHistory,
    private val preferences: AIPreferences,
    private val promptProvider: SystemPromptProvider,
    private val conversationService: AIConversationService
) : AIRepository {

    private val scope = CoroutineScope(Dispatchers.IO)
    private val assistantState = MutableStateFlow(AssistantState())
    private val reminderCache = MutableStateFlow<Map<String, ReminderPayload>>(emptyMap())

    private var knowledgeCache: List<KnowledgeEntry>? = null

    override fun observeMessages(conversationId: String, limit: Int): Flow<List<ChatMessage>> {
        return localHistory.observeMessages(conversationId, limit)
    }

    override suspend fun loadRecentMessages(conversationId: String, limit: Int): List<ChatMessage> {
        return localHistory.loadMessages(conversationId, limit)
    }

    override suspend fun upsertMessage(message: ChatMessage) {
        localHistory.upsert(message)
    }

    override suspend fun upsertMessages(messages: List<ChatMessage>) {
        localHistory.upsertAll(messages)
    }

    override fun streamCompletion(request: AIRequest): Flow<AIEvent> {
        scope.launch {
            assistantState.emit(
                assistantState.value.copy(
                    status = AssistantStatus.THINKING,
                    mood = AssistantMood.THINKING,
                    hint = "摸摸脑袋，正在想办法..."
                )
            )
        }
        return conversationService.streamConversation(request)
    }

    override suspend fun loadSystemPrompt(): SystemPrompt = promptProvider.loadSystemPrompt()

    override suspend fun loadFewShotExamples(): List<PromptExample> = promptProvider.loadFewShots()

    override suspend fun searchKnowledge(query: String, limit: Int): List<KnowledgeEntry> {
        val cache = knowledgeCache ?: promptProvider.loadKnowledgeBase().also { knowledgeCache = it }
        if (query.isBlank()) return emptyList()
        val normalized = query.lowercase()
        return cache.filter { entry ->
            entry.question.lowercase().contains(normalized) ||
                entry.answer.lowercase().contains(normalized) ||
                entry.tags.any { it.lowercase().contains(normalized) }
        }.take(limit)
    }

    override fun observeAssistantState(): Flow<AssistantState> {
        return assistantState
            .combine(preferences.voiceEnabled) { state, voice ->
                state.copy(isVoiceEnabled = voice)
            }
            .combine(reminderCache) { state, reminders ->
                val highest = reminders.values.maxByOrNull { it.importance.ordinal }
                state.copy(reminder = highest, mood = resolveMood(state, highest))
            }
    }

    override suspend fun updateAssistantState(state: AssistantState) {
        assistantState.emit(state)
    }

    override suspend fun saveReminder(payload: ReminderPayload) {
        reminderCache.emit(reminderCache.value + (payload.reminderId to payload))
        assistantState.emit(
            assistantState.value.copy(
                hint = payload.title,
                mood = if (payload.importance == ReminderImportance.HIGH) AssistantMood.ALERT else AssistantMood.CALM
            )
        )
    }

    override suspend fun dismissReminder(reminderId: String) {
        reminderCache.emit(reminderCache.value - reminderId)
    }

    override suspend fun getRecommendedQuestions(): List<String> {
        return listOf(
            "我今天的学习重点是什么？",
            "帮我安排一段 25 分钟的番茄钟",
            "我现在的娱乐/休息建议",
            "根据规划提醒我下一步要做什么"
        )
    }

    private fun resolveMood(state: AssistantState, reminder: ReminderPayload?): AssistantMood {
        return when {
            state.status == AssistantStatus.ERROR -> AssistantMood.ALERT
            reminder != null && reminder.importance == ReminderImportance.HIGH -> AssistantMood.ALERT
            state.status == AssistantStatus.SPEAKING -> AssistantMood.SPEAKING
            state.status == AssistantStatus.THINKING -> AssistantMood.THINKING
            state.status == AssistantStatus.OFFLINE -> AssistantMood.OFFLINE
            state.status == AssistantStatus.SLEEPING -> AssistantMood.SLEEPING
            else -> AssistantMood.CALM
        }
    }
}
