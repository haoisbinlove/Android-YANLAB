package com.yanlab.app.data.study.repository

import com.yanlab.app.data.study.dao.StudyLearningDao
import com.yanlab.app.data.study.datasource.AssetDataSource
import com.yanlab.app.domain.study.model.LearningCategory
import com.yanlab.app.domain.study.model.LearningItem
import com.yanlab.app.domain.study.repository.LearningRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * 学习内容仓库实现
 * 
 * Data层具体实现，协调Asset数据源和Room数据库
 * 首次启动时从assets导入数据，后续从Room读取
 */
class LearningRepositoryImpl @Inject constructor(
    private val learningDao: StudyLearningDao,
    private val assetDataSource: AssetDataSource
) : LearningRepository {
    
    private var isDataImported = false
    
    override fun getAllLearningItems(): Flow<List<LearningItem>> {
        return learningDao.getAllItems().map { entities ->
            // 如果数据库为空，先导入数据
            if (entities.isEmpty() && !isDataImported) {
                importDataFromAssets()
                isDataImported = true
            }
            entities.map { it.toDomain() }
        }
    }
    
    override fun getLearningItemsByCategory(category: LearningCategory): Flow<List<LearningItem>> {
        return learningDao.getItemsByCategory(category.displayName).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override suspend fun getLearningItemById(itemId: String): LearningItem? {
        // 确保数据已导入
        ensureDataImported()
        return learningDao.getItemById(itemId)?.toDomain()
    }
    
    override suspend fun toggleFavorite(itemId: String, isFavorite: Boolean) {
        learningDao.updateFavoriteStatus(itemId, isFavorite)
    }
    
    override suspend fun updateProgress(itemId: String, progress: Float) {
        learningDao.updateProgress(itemId, progress)
    }
    
    override fun getFavoriteLearningItems(): Flow<List<LearningItem>> {
        return learningDao.getFavoriteItems().map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    /**
     * 从assets导入数据到Room
     */
    private suspend fun importDataFromAssets() {
        try {
            val dtos = assetDataSource.loadLearningItems()
            val entities = dtos.map { it.toEntity() }
            learningDao.insertAll(entities)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    /**
     * 确保数据已导入
     */
    private suspend fun ensureDataImported() {
        if (!isDataImported) {
            val currentData = learningDao.getAllItems().first()
            if (currentData.isEmpty()) {
                importDataFromAssets()
            }
            isDataImported = true
        }
    }
}

