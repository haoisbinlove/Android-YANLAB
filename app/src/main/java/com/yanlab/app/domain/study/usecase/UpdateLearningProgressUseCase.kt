package com.yanlab.app.domain.study.usecase

import com.yanlab.app.domain.study.repository.LearningRepository
import javax.inject.Inject

/**
 * 更新学习进度 UseCase
 * 
 * 业务逻辑：更新学习项目的进度值
 * 职责：封装进度更新的业务操作，包含进度值校验
 */
class UpdateLearningProgressUseCase @Inject constructor(
    private val learningRepository: LearningRepository
) {
    
    /**
     * 执行更新学习进度操作
     * 
     * @param itemId 学习项目ID
     * @param progress 进度值（0.0 ~ 1.0）
     * @return Result<Unit> 成功返回Unit，失败返回异常
     */
    suspend operator fun invoke(itemId: String, progress: Float): Result<Unit> {
        return try {
            // 业务规则：进度值必须在0.0~1.0之间
            val validProgress = progress.coerceIn(0.0f, 1.0f)
            
            learningRepository.updateProgress(itemId, validProgress)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

