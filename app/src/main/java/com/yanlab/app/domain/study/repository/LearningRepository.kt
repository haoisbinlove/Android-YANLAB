package com.yanlab.app.domain.study.repository

import com.yanlab.app.domain.study.model.LearningCategory
import com.yanlab.app.domain.study.model.LearningItem
import kotlinx.coroutines.flow.Flow

/**
 * 学习内容仓库接口
 * 
 * Domain层定义的数据访问契约，具体实现在Data层
 * 负责管理课程、练习、试卷等学习内容的CRUD操作
 */
interface LearningRepository {
    
    /**
     * 获取所有学习项目
     * 
     * @return Flow<List<LearningItem>> 学习项目列表的Flow流
     */
    fun getAllLearningItems(): Flow<List<LearningItem>>
    
    /**
     * 根据类别获取学习项目
     * 
     * @param category 学习类别（课程/练习/试卷）
     * @return Flow<List<LearningItem>> 筛选后的学习项目列表
     */
    fun getLearningItemsByCategory(category: LearningCategory): Flow<List<LearningItem>>
    
    /**
     * 根据ID获取单个学习项目
     * 
     * @param itemId 项目ID
     * @return LearningItem? 学习项目，不存在时返回null
     */
    suspend fun getLearningItemById(itemId: String): LearningItem?
    
    /**
     * 切换收藏状态
     * 
     * @param itemId 项目ID
     * @param isFavorite 是否收藏
     */
    suspend fun toggleFavorite(itemId: String, isFavorite: Boolean)
    
    /**
     * 更新学习进度
     * 
     * @param itemId 项目ID
     * @param progress 进度值（0.0 ~ 1.0）
     */
    suspend fun updateProgress(itemId: String, progress: Float)
    
    /**
     * 获取已收藏的学习项目
     * 
     * @return Flow<List<LearningItem>> 收藏列表的Flow流
     */
    fun getFavoriteLearningItems(): Flow<List<LearningItem>>
}

