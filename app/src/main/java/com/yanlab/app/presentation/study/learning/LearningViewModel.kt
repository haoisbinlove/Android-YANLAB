package com.yanlab.app.presentation.study.learning

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yanlab.app.domain.study.model.LearningCategory
import com.yanlab.app.domain.study.model.LearningItem
import com.yanlab.app.domain.study.repository.LearningRepository
import com.yanlab.app.domain.study.usecase.ToggleFavoriteCourseUseCase
import com.yanlab.app.domain.study.usecase.UpdateLearningProgressUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

/**
 * 技术猛猛学 ViewModel
 * 
 * 负责学习内容的状态管理、筛选、收藏、进度更新
 */
@HiltViewModel
class LearningViewModel @Inject constructor(
    private val learningRepository: LearningRepository,
    private val toggleFavoriteCourseUseCase: ToggleFavoriteCourseUseCase,
    private val updateLearningProgressUseCase: UpdateLearningProgressUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(LearningUiState())
    val uiState: StateFlow<LearningUiState> = _uiState.asStateFlow()
    
    init {
        Timber.d("LearningViewModel initialized")
        loadLearningItems()
    }
    
    /**
     * 加载学习项目
     */
    private fun loadLearningItems() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            learningRepository.getAllLearningItems()
                .catch { e ->
                    Timber.e(e, "Failed to load learning items")
                    _uiState.update { 
                        it.copy(
                            isLoading = false, 
                            error = "加载失败: ${e.message}"
                        ) 
                    }
                }
                .collect { items ->
                    Timber.d("Loaded ${items.size} learning items")
                    updateItemsState(items)
                }
        }
    }
    
    /**
     * 更新项目状态（应用筛选条件）
     */
    private fun updateItemsState(allItems: List<LearningItem>) {
        val currentState = _uiState.value
        
        // 应用筛选
        val filtered = when {
            currentState.showOnlyFavorites -> allItems.filter { it.isFavorite }
            currentState.selectedCategory != null -> allItems.filter { 
                it.category == currentState.selectedCategory 
            }
            else -> allItems
        }
        
        // 计算统计数据
        val completedCount = allItems.count { it.progress >= 1.0f }
        val avgProgress = if (allItems.isNotEmpty()) {
            allItems.map { it.progress }.average().toFloat()
        } else {
            0f
        }
        
        _uiState.update {
            LearningUiState(
                isLoading = false,
                allItems = allItems,
                filteredItems = filtered,
                selectedCategory = it.selectedCategory,
                favoriteItems = allItems.filter { item -> item.isFavorite },
                totalItems = allItems.size,
                completedItems = completedCount,
                totalProgress = avgProgress,
                showOnlyFavorites = it.showOnlyFavorites,
                snackbarMessage = it.snackbarMessage
            )
        }
    }
    
    /**
     * 选择类别筛选
     */
    fun selectCategory(category: LearningCategory?) {
        Timber.d("Selected category: ${category?.displayName ?: "全部"}")
        _uiState.update { 
            it.copy(
                selectedCategory = category,
                showOnlyFavorites = false  // 切换类别时取消收藏筛选
            ) 
        }
        // 重新应用筛选
        updateItemsState(_uiState.value.allItems)
    }
    
    /**
     * 切换收藏状态
     */
    fun toggleFavorite(itemId: String) {
        viewModelScope.launch {
            val currentItem = _uiState.value.allItems.find { it.id == itemId }
            if (currentItem == null) {
                Timber.w("Item not found: $itemId")
                return@launch
            }
            
            val newFavoriteState = !currentItem.isFavorite
            
            try {
                toggleFavoriteCourseUseCase(itemId, newFavoriteState)
                
                val message = if (newFavoriteState) {
                    "已添加到收藏"
                } else {
                    "已取消收藏"
                }
                
                _uiState.update { it.copy(snackbarMessage = message) }
                
                Timber.d("Toggled favorite for $itemId: $newFavoriteState")
            } catch (e: Exception) {
                Timber.e(e, "Failed to toggle favorite")
                _uiState.update { 
                    it.copy(snackbarMessage = "操作失败: ${e.message}") 
                }
            }
        }
    }
    
    /**
     * 更新学习进度
     */
    fun updateProgress(itemId: String, progress: Float) {
        viewModelScope.launch {
            try {
                updateLearningProgressUseCase(itemId, progress)
                    .onSuccess {
                        Timber.d("Updated progress for $itemId: $progress")
                    }
                    .onFailure { e ->
                        Timber.e(e, "Failed to update progress")
                        _uiState.update { 
                            it.copy(snackbarMessage = "进度更新失败") 
                        }
                    }
            } catch (e: Exception) {
                Timber.e(e, "Unexpected error updating progress")
            }
        }
    }
    
    /**
     * 切换只显示收藏
     */
    fun toggleShowOnlyFavorites() {
        val newState = !_uiState.value.showOnlyFavorites
        Timber.d("Toggle show only favorites: $newState")
        
        _uiState.update { 
            it.copy(
                showOnlyFavorites = newState,
                selectedCategory = null  // 切换到收藏模式时清除类别筛选
            ) 
        }
        updateItemsState(_uiState.value.allItems)
    }
    
    /**
     * 清除 Snackbar 消息
     */
    fun clearSnackbarMessage() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
    
    /**
     * 刷新数据
     */
    fun refresh() {
        loadLearningItems()
    }
}

