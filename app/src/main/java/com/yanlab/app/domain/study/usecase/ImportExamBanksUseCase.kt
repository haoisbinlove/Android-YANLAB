package com.yanlab.app.domain.study.usecase

import com.yanlab.app.domain.study.repository.ExamRepository
import javax.inject.Inject

/**
 * 导入题库数据 UseCase
 * 
 * 业务逻辑：从assets导入题库数据到本地数据库
 * 职责：封装题库数据初始化的业务操作
 */
class ImportExamBanksUseCase @Inject constructor(
    private val examRepository: ExamRepository
) {
    
    /**
     * 执行导入题库操作
     * 
     * @return Result<Boolean> 成功返回true，失败返回异常
     */
    suspend operator fun invoke(): Result<Boolean> {
        return try {
            val success = examRepository.importQuestionBanks()
            if (success) {
                Result.success(true)
            } else {
                Result.failure(Exception("题库导入失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

