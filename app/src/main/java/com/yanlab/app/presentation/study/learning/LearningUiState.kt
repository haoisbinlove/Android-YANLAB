package com.yanlab.app.presentation.study.learning

import com.yanlab.app.domain.study.model.LearningCategory
import com.yanlab.app.domain.study.model.LearningItem

/**
 * 技术猛猛学 UI 状态
 * 
 * 管理学习内容列表、筛选、收藏状态
 */
data class LearningUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    
    // 学习项目列表
    val allItems: List<LearningItem> = emptyList(),
    val filteredItems: List<LearningItem> = emptyList(),
    
    // 筛选条件
    val selectedCategory: LearningCategory? = null,  // null = 全部
    
    // 收藏列表
    val favoriteItems: List<LearningItem> = emptyList(),
    
    // 统计数据
    val totalItems: Int = 0,
    val completedItems: Int = 0,
    val totalProgress: Float = 0f,  // 总体进度（平均值）
    
    // UI 交互状态
    val showOnlyFavorites: Boolean = false,
    val snackbarMessage: String? = null
)

