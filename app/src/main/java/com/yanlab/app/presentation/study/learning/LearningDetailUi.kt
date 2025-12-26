package com.yanlab.app.presentation.study.learning

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yanlab.app.data.study.datasource.AssetDataSource
import com.yanlab.app.data.study.datasource.PracticeQuestionDto
import com.yanlab.app.domain.study.model.LearningItem
import com.yanlab.app.domain.study.model.LearningCategory
import com.yanlab.app.domain.study.repository.LearningRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PlaceholderChapter(
    val id: String,
    val title: String,
    val status: String
)

data class LearningDetailUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val lesson: LearningItem? = null,
    val chapters: List<PlaceholderChapter> = emptyList(),
    val currentChapterIndex: Int = 0,
    val demoQuestions: List<PracticeQuestionDto> = emptyList()
)

@HiltViewModel
class LearningDetailViewModel @Inject constructor(
    private val repository: LearningRepository,
    private val assetDataSource: AssetDataSource,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val lessonId: String = savedStateHandle.get<String>("lessonId").orEmpty()

    private val _uiState = MutableStateFlow(LearningDetailUiState())
    val uiState: StateFlow<LearningDetailUiState> = _uiState.asStateFlow()

    init {
        loadLesson()
    }

    private fun loadLesson() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val item = repository.getLearningItemById(lessonId)
                val chapters = buildPlaceholderChapters(item)
                val demoQuestions = when (item?.category) {
                    LearningCategory.PRACTICE,
                    LearningCategory.EXAM -> assetDataSource.loadTechLearningQuestionsDemo()[lessonId].orEmpty()
                    else -> emptyList()
                }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        lesson = item,
                        chapters = chapters,
                        currentChapterIndex = 0,
                        demoQuestions = demoQuestions
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = e.message ?: "加载失败")
                }
            }
        }
    }

    private fun buildPlaceholderChapters(item: LearningItem?): List<PlaceholderChapter> {
        val category = item?.category
        val rawCount = item?.chapterCount?.takeIf { it > 0 } ?: 3
        val count = when (category) {
            LearningCategory.PRACTICE,
            LearningCategory.EXAM -> minOf(rawCount, 3) // 练习/试卷只展示少量占位，避免列表过长
            else -> rawCount
        }
        return (1..count).map { index ->
            PlaceholderChapter(
                id = "chapter-$index",
                title = when (category) {
                    LearningCategory.PRACTICE,
                    LearningCategory.EXAM -> "示例题 $index"
                    else -> "第 $index 课"
                },
                status = ""
            )
        }
    }

    fun selectChapter(index: Int) {
        if (index < 0 || index >= _uiState.value.chapters.size) return
        _uiState.update { it.copy(currentChapterIndex = index) }
    }
}
