package com.yanlab.app.presentation.entertainment.moodwall

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yanlab.app.domain.entertainment.EntertainmentRepository
import com.yanlab.app.domain.entertainment.model.MoodPostPreview
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class MoodWallViewModel @Inject constructor(
    private val repository: EntertainmentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MoodWallUiState())
    val uiState: StateFlow<MoodWallUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            runCatching {
                repository.getMoodPreviews(limit = 60)
            }.onSuccess { moods ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    moods = moods
                )
            }.onFailure { throwable ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = throwable.message ?: "心情墙加载失败"
                )
            }
        }
    }

    fun toggleMoodLike(moodId: String) {
        viewModelScope.launch {
            runCatching { repository.toggleMoodLike(moodId) }
                .onSuccess { updated ->
                    _uiState.value = _uiState.value.copy(
                        moods = _uiState.value.moods.map { post ->
                            if (post.id == updated.id) updated else post
                        }
                    )
                }
                .onFailure { throwable ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = throwable.message ?: "点赞失败，请稍后再试"
                    )
                }
        }
    }
}

data class MoodWallUiState(
    val isLoading: Boolean = false,
    val moods: List<MoodPostPreview> = emptyList(),
    val errorMessage: String? = null
)
