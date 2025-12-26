package com.yanlab.app.presentation.study.exam.session

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yanlab.app.data.study.datasource.AssetDataSource
import com.yanlab.app.domain.study.repository.ExamRepository
import com.yanlab.app.presentation.navigation.StudyDestinations
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class PracticeSessionViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val examRepository: ExamRepository,
    private val assetDataSource: AssetDataSource
) : ViewModel() {

    private val _uiState = MutableStateFlow(PracticeSessionUiState())
    val uiState: StateFlow<PracticeSessionUiState> = _uiState.asStateFlow()

    private val bankId: String =
        savedStateHandle.get<String>(StudyDestinations.Args.BankId).orEmpty()

    init {
        load()
    }

    private fun load() {
        if (bankId.isBlank()) {
            _uiState.update { it.copy(isLoading = false, errorMessage = "缺少题库参数") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, bankId = bankId, errorMessage = null) }
            try {
                val bank = examRepository.getQuestionBankById(bankId)
                val questions = assetDataSource.loadPracticeQuestionsDemo()[bankId].orEmpty()

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        bankId = bankId,
                        bankTitle = bank?.title ?: "刷题",
                        questions = questions,
                        currentIndex = 0,
                        selectedOptionIndex = null,
                        hasSubmitted = false,
                        isCorrect = null,
                        errorMessage = if (questions.isEmpty()) "该题库暂无示例题目" else null
                    )
                }
            } catch (e: Exception) {
                Timber.e(e, "Failed to load practice session: bankId=$bankId")
                _uiState.update { it.copy(isLoading = false, errorMessage = "加载失败：${e.message}") }
            }
        }
    }

    fun selectOption(index: Int) {
        _uiState.update { state ->
            if (state.hasSubmitted) state else state.copy(selectedOptionIndex = index)
        }
    }

    fun submitAnswer() {
        val state = _uiState.value
        val question = state.currentQuestion ?: return
        val selected = state.selectedOptionIndex ?: return
        if (state.hasSubmitted) return

        val correct = selected == question.correctIndex
        _uiState.update { it.copy(hasSubmitted = true, isCorrect = correct) }

        viewModelScope.launch {
            runCatching { examRepository.recordPracticeResult(state.bankId, correct) }
                .onFailure { e -> Timber.e(e, "Failed to record practice result") }
        }
    }

    fun nextQuestion() {
        _uiState.update { state ->
            val nextIndex = (state.currentIndex + 1).coerceAtMost((state.questions.size - 1).coerceAtLeast(0))
            state.copy(
                currentIndex = nextIndex,
                selectedOptionIndex = null,
                hasSubmitted = false,
                isCorrect = null
            )
        }
    }

    fun restart() {
        _uiState.update { state ->
            state.copy(
                currentIndex = 0,
                selectedOptionIndex = null,
                hasSubmitted = false,
                isCorrect = null
            )
        }
    }
}
