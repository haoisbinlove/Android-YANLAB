package com.yanlab.app.domain.study.usecase

import com.yanlab.app.domain.study.model.PaperResource
import com.yanlab.app.domain.study.repository.StudyPaperRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * 获取论文资源 UseCase
 * 
 * 业务逻辑：获取所有论文资源列表
 * 职责：封装单一业务操作，便于测试和复用
 */
class GetPaperResourcesUseCase @Inject constructor(
    private val paperRepository: StudyPaperRepository
) {
    
    /**
     * 执行获取论文资源操作
     * 
     * @return Flow<List<PaperResource>> 论文资源列表流
     */
    operator fun invoke(): Flow<List<PaperResource>> {
        return paperRepository.getPaperResources()
    }
}

