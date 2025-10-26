package com.yanlab.app.data.study.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.yanlab.app.data.study.entity.StudyLearningItemEntity
import kotlinx.coroutines.flow.Flow

/**
 * 学习项目 DAO
 * 
 * 提供学习项目的数据库操作接口
 */
@Dao
interface StudyLearningDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<StudyLearningItemEntity>)
    
    @Query("SELECT * FROM study_learning_items")
    fun getAllItems(): Flow<List<StudyLearningItemEntity>>
    
    @Query("SELECT * FROM study_learning_items WHERE category = :category")
    fun getItemsByCategory(category: String): Flow<List<StudyLearningItemEntity>>
    
    @Query("SELECT * FROM study_learning_items WHERE id = :itemId")
    suspend fun getItemById(itemId: String): StudyLearningItemEntity?
    
    @Query("UPDATE study_learning_items SET isFavorite = :isFavorite WHERE id = :itemId")
    suspend fun updateFavoriteStatus(itemId: String, isFavorite: Boolean)
    
    @Query("UPDATE study_learning_items SET progress = :progress WHERE id = :itemId")
    suspend fun updateProgress(itemId: String, progress: Float)
    
    @Query("SELECT * FROM study_learning_items WHERE isFavorite = 1")
    fun getFavoriteItems(): Flow<List<StudyLearningItemEntity>>
    
    @Query("DELETE FROM study_learning_items")
    suspend fun clearAll()
}

