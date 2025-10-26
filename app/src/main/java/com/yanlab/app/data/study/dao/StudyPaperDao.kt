package com.yanlab.app.data.study.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.yanlab.app.data.study.entity.StudyPaperResourceEntity
import kotlinx.coroutines.flow.Flow

/**
 * 论文资源 DAO
 * 
 * 提供论文资源的数据库操作接口
 */
@Dao
interface StudyPaperDao {
    
    /**
     * 插入或替换论文资源
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(resources: List<StudyPaperResourceEntity>)
    
    /**
     * 获取所有论文资源
     */
    @Query("SELECT * FROM study_paper_resources")
    fun getAllResources(): Flow<List<StudyPaperResourceEntity>>
    
    /**
     * 根据ID获取单个资源
     */
    @Query("SELECT * FROM study_paper_resources WHERE id = :resourceId")
    suspend fun getResourceById(resourceId: String): StudyPaperResourceEntity?
    
    /**
     * 获取指定父节点的子资源
     */
    @Query("SELECT * FROM study_paper_resources WHERE parentId = :parentId")
    fun getChildResources(parentId: String): Flow<List<StudyPaperResourceEntity>>
    
    /**
     * 清空表数据
     */
    @Query("DELETE FROM study_paper_resources")
    suspend fun clearAll()
}

