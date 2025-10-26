package com.yanlab.app.data.study.repository

import com.yanlab.app.data.study.dao.StudyPaperDao
import com.yanlab.app.data.study.datasource.AssetDataSource
import com.yanlab.app.domain.study.model.PaperResource
import com.yanlab.app.domain.study.repository.StudyPaperRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * 论文资源仓库实现
 * 
 * Data层具体实现，协调Asset数据源和Room数据库
 * 首次启动时从assets导入数据，后续从Room读取
 */
class StudyPaperRepositoryImpl @Inject constructor(
    private val paperDao: StudyPaperDao,
    private val assetDataSource: AssetDataSource
) : StudyPaperRepository {
    
    private var isDataImported = false
    
    override fun getPaperResources(): Flow<List<PaperResource>> {
        return paperDao.getAllResources().map { entities ->
            // 如果数据库为空，先导入数据
            if (entities.isEmpty() && !isDataImported) {
                importDataFromAssets()
                isDataImported = true
            }
            entities.map { it.toDomain() }
        }
    }
    
    override suspend fun getPaperResourceById(resourceId: String): PaperResource? {
        // 确保数据已导入
        ensureDataImported()
        return paperDao.getResourceById(resourceId)?.toDomain()
    }
    
    override fun getChildResources(parentId: String): Flow<List<PaperResource>> {
        return paperDao.getChildResources(parentId).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    /**
     * 从assets导入数据到Room
     */
    private suspend fun importDataFromAssets() {
        try {
            val dtos = assetDataSource.loadPaperResources()
            val entities = dtos.map { it.toEntity() }
            paperDao.insertAll(entities)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    /**
     * 确保数据已导入
     */
    private suspend fun ensureDataImported() {
        if (!isDataImported) {
            val currentData = paperDao.getAllResources().first()
            if (currentData.isEmpty()) {
                importDataFromAssets()
            }
            isDataImported = true
        }
    }
}

