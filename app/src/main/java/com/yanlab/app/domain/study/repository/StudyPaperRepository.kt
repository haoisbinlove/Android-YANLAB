package com.yanlab.app.domain.study.repository

import com.yanlab.app.domain.study.model.PaperResource
import kotlinx.coroutines.flow.Flow

/**
 * 论文资源仓库接口
 * 
 * Domain层定义的数据访问契约，具体实现在Data层
 * 负责管理学术论文资源的获取和缓存
 */
interface StudyPaperRepository {
    
    /**
     * 获取所有论文资源
     * 
     * @return Flow<List<PaperResource>> 论文资源列表的Flow流
     */
    fun getPaperResources(): Flow<List<PaperResource>>
    
    /**
     * 根据ID获取单个论文资源
     * 
     * @param resourceId 资源ID
     * @return PaperResource? 论文资源，不存在时返回null
     */
    suspend fun getPaperResourceById(resourceId: String): PaperResource?
    
    /**
     * 获取指定父节点下的子资源
     * 
     * @param parentId 父节点ID
     * @return Flow<List<PaperResource>> 子资源列表的Flow流
     */
    fun getChildResources(parentId: String): Flow<List<PaperResource>>
}

