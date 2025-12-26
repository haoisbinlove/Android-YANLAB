package com.yanlab.app.presentation.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yanlab.app.R
import com.yanlab.app.data.ai.local.AIPreferences
import com.yanlab.app.domain.ai.model.AIEvent
import com.yanlab.app.domain.ai.model.AssistantMood
import com.yanlab.app.domain.ai.model.AssistantState
import com.yanlab.app.domain.ai.model.AssistantStatus
import com.yanlab.app.domain.ai.model.ChatMessage
import com.yanlab.app.domain.ai.model.MessageMeta
import com.yanlab.app.domain.ai.model.MessageRole
import com.yanlab.app.domain.ai.repository.AIRepository
import com.yanlab.app.domain.ai.usecase.LoadPromptUseCase
import com.yanlab.app.domain.ai.usecase.SendTextMessageUseCase
import com.yanlab.app.domain.ai.usecase.TriggerReminderUseCase
import com.yanlab.app.domain.ai.usecase.PromptBundle
import com.yanlab.app.service.ai.SmartReminderTrigger
import com.yanlab.app.service.ai.TTSManager
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class AiViewModel @Inject constructor(
    private val repository: AIRepository,
    private val sendTextMessage: SendTextMessageUseCase,
    private val loadPromptUseCase: LoadPromptUseCase,
    private val triggerReminderUseCase: TriggerReminderUseCase,
    private val reminderTrigger: SmartReminderTrigger,
    private val ttsManager: TTSManager,
    private val preferences: AIPreferences
) : ViewModel() {

    private val conversationId = MutableStateFlow(AIPreferences.DEFAULT_CONVERSATION_ID)
    private val _uiState = MutableStateFlow(
        AiUiState(
            conversationId = AIPreferences.DEFAULT_CONVERSATION_ID,
            wallpaperResId = R.drawable.wallpaper_01
        )
    )
    val uiState: StateFlow<AiUiState> = _uiState.asStateFlow()

    init {
        observeConversationId()
        observeMessages()
        observeAssistantState()
        observeReminders()
        observeAssistantPosition()
        observePreferredProvider()
        preloadPrompts()
    }

    private fun observeConversationId() {
        viewModelScope.launch {
            preferences.lastConversationId.collect { latest ->
                conversationId.value = latest
                _uiState.update { it.copy(conversationId = latest) }
            }
        }
    }

    private fun observeMessages() {
        conversationId
            .flatMapLatest { id -> repository.observeMessages(id, limit = 50) }
            .onEach { messages ->
                _uiState.update { it.copy(messages = messages, errorMessage = null) }
            }
            .launchIn(viewModelScope)
    }

    private fun observeAssistantState() {
        repository.observeAssistantState()
            .onEach { state ->
                _uiState.update { it.copy(assistantState = state, activeReminder = state.reminder) }
            }
            .launchIn(viewModelScope)
    }

    private fun observeReminders() {
        reminderTrigger.reminders
            .onEach { payload -> triggerReminderUseCase(payload) }
            .launchIn(viewModelScope)
    }

    private fun observeAssistantPosition() {
        preferences.assistantPosition
            .onEach { pair -> _uiState.update { it.copy(assistantPosition = pair) } }
            .launchIn(viewModelScope)
    }

    private fun observePreferredProvider() {
        viewModelScope.launch {
            preferences.preferredProvider.collect { providerId ->
                if (providerId != AIPreferences.DEFAULT_PROVIDER_ID) {
                    preferences.setPreferredProvider(AIPreferences.DEFAULT_PROVIDER_ID)
                    _uiState.update { it.copy(selectedProvider = AIPreferences.DEFAULT_PROVIDER_ID) }
                } else {
                    _uiState.update { it.copy(selectedProvider = providerId) }
                }
            }
        }
    }

    private fun preloadPrompts() {
        viewModelScope.launch {
            runCatching { loadPromptUseCase() }
                .onSuccess { bundle -> applyPromptBundle(bundle) }
                .onFailure { throwable ->
                    _uiState.update { it.copy(errorMessage = throwable.message ?: "Prompt 资源加载失败") }
                }
        }
    }

    private fun applyPromptBundle(bundle: PromptBundle) {
        _uiState.update {
            it.copy(
                recommendedQuestions = bundle.recommendedQuestions,
                locale = if (bundle.systemPrompt.content.contains("English", ignoreCase = true)) "en-US" else "zh-CN"
            )
        }
    }

    fun updateInput(value: String) {
        _uiState.update { it.copy(inputText = value.take(400)) }
    }

    fun sendText() {
        val currentInput = _uiState.value.inputText.trim()
        if (currentInput.isEmpty()) {
            _uiState.update { it.copy(toastMessage = "先输入内容吧～") }
            return
        }
        val state = _uiState.value
        val conversation = state.conversationId
        val history = state.messages
        _uiState.update { it.copy(inputText = "", isStreaming = true, errorMessage = null) }

        viewModelScope.launch {
            sendTextMessage(conversation, currentInput, state.locale, history)
                .onEach { handleEvent(it) }
                .catch { throwable ->
                    _uiState.update {
                        it.copy(
                            errorMessage = throwable.message ?: "对话发送失败",
                            isStreaming = false,
                            typingPreview = null
                        )
                    }
                    repository.updateAssistantState(
                        _uiState.value.assistantState.copy(status = AssistantStatus.ERROR, mood = AssistantMood.ALERT)
                    )
                }
                .collect()
        }
    }

    private suspend fun handleEvent(event: AIEvent) {
        when (event) {
            is AIEvent.Delta -> {
                _uiState.update { it.copy(typingPreview = event.text, isStreaming = true) }
                repository.updateAssistantState(
                    _uiState.value.assistantState.copy(status = AssistantStatus.THINKING, mood = AssistantMood.THINKING)
                )
            }
            is AIEvent.Final -> {
                val response = event.response
                val assistantMessage = ChatMessage(
                    conversationId = response.conversationId,
                    role = MessageRole.ASSISTANT,
                    content = response.content,
                    provider = response.provider,
                    createdAt = Instant.now(),
                    meta = MessageMeta(traceId = response.conversationId, tokenUsage = response.usage)
                )
                repository.upsertMessage(assistantMessage)
                val baseState = _uiState.value.assistantState
                repository.updateAssistantState(
                    baseState.copy(
                        status = AssistantStatus.SPEAKING,
                        mood = AssistantMood.SPEAKING,
                        hint = "YanYan 已回复"
                    )
                )
                if (_uiState.value.assistantState.isVoiceEnabled) {
                    ttsManager.speak(response.content)
                }
                _uiState.update { it.copy(isStreaming = false, typingPreview = null) }
            }
            is AIEvent.Error -> {
                _uiState.update { it.copy(errorMessage = event.message, isStreaming = false, typingPreview = null) }
                repository.updateAssistantState(
                    _uiState.value.assistantState.copy(status = AssistantStatus.ERROR, mood = AssistantMood.ALERT, hint = event.message)
                )
            }
        }
    }

    fun applyRecommendation(text: String) {
        updateInput(text)
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun dismissToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun selectProvider(providerId: String) {
        viewModelScope.launch {
            preferences.setPreferredProvider(providerId)
        }
    }

    fun acknowledgeReminder() {
        val reminderId = _uiState.value.activeReminder?.reminderId ?: return
        viewModelScope.launch {
            triggerReminderUseCase.dismiss(reminderId)
            _uiState.update { it.copy(activeReminder = null) }
        }
    }

    fun updateAssistantPosition(xFraction: Float, yFraction: Float) {
        viewModelScope.launch {
            val clampedX = xFraction.coerceIn(0.05f, 0.95f)
            val clampedY = yFraction.coerceIn(0.05f, 0.9f)
            preferences.setAssistantPosition(clampedX, clampedY)
            _uiState.update { it.copy(assistantPosition = clampedX to clampedY) }
        }
    }
}
