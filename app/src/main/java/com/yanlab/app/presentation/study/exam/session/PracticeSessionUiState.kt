package com.yanlab.app.presentation.study.exam.session

import com.yanlab.app.data.study.datasource.PracticeQuestionDto

data class PracticeSessionUiState(
    val isLoading: Boolean = true,
    val bankId: String = "",
    val bankTitle: String = "",
    val questions: List<PracticeQuestionDto> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val hasSubmitted: Boolean = false,
    val isCorrect: Boolean? = null,
    val errorMessage: String? = null
) {
    val currentQuestion: PracticeQuestionDto? get() = questions.getOrNull(currentIndex)
    val totalDemoQuestions: Int get() = questions.size
}

