package com.yanlab.app.presentation.ai

import com.yanlab.app.data.ai.local.AIPreferences
import com.yanlab.app.domain.ai.model.AssistantState
import com.yanlab.app.domain.ai.model.ChatMessage
import com.yanlab.app.domain.ai.model.ReminderPayload

data class AiUiState(
    val conversationId: String = "default",
    val messages: List<ChatMessage> = emptyList(),
    val recommendedQuestions: List<String> = emptyList(),
    val assistantState: AssistantState = AssistantState(),
    val activeReminder: ReminderPayload? = null,
    val inputText: String = "",
    val isStreaming: Boolean = false,
    val typingPreview: String? = null,
    val wallpaperResId: Int? = null,
    val errorMessage: String? = null,
    val toastMessage: String? = null,
    val locale: String = "zh-CN",
    val assistantPosition: Pair<Float, Float> = 0.82f to 0.78f,
    val selectedProvider: String = AIPreferences.DEFAULT_PROVIDER_ID
)
