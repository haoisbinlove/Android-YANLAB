package com.yanlab.app.domain.study.usecase

import com.yanlab.app.domain.study.repository.LearningRepository
import javax.inject.Inject

/**
 * 切换课程收藏状态 UseCase
 * 
 * 业务逻辑：切换学习项目的收藏状态
 * 职责：封装收藏/取消收藏的业务操作
 */
class ToggleFavoriteCourseUseCase @Inject constructor(
    private val learningRepository: LearningRepository
) {
    
    /**
     * 执行切换收藏状态操作
     * 
     * @param itemId 学习项目ID
     * @param isFavorite 是否收藏
     */
    suspend operator fun invoke(itemId: String, isFavorite: Boolean) {
        learningRepository.toggleFavorite(itemId, isFavorite)
    }
}

