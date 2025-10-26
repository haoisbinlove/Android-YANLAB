package com.yanlab.app.data.study.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.yanlab.app.data.study.entity.StudyCheckInEntity
import kotlinx.coroutines.flow.Flow

/**
 * 打卡记录 DAO
 * 
 * 提供打卡记录的数据库操作接口
 */
@Dao
interface StudyCheckInDao {
    
    /**
     * 插入打卡记录
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: StudyCheckInEntity)
    
    /**
     * 获取指定日期范围内的打卡记录
     */
    @Query("SELECT * FROM study_check_in_records WHERE date >= :startDate AND date <= :endDate ORDER BY date DESC")
    fun getRecordsByDateRange(startDate: Long, endDate: Long): Flow<List<StudyCheckInEntity>>
    
    /**
     * 获取所有打卡记录（按日期降序）
     */
    @Query("SELECT * FROM study_check_in_records ORDER BY date DESC")
    fun getAllRecords(): Flow<List<StudyCheckInEntity>>
    
    /**
     * 获取指定日期的打卡记录
     */
    @Query("SELECT * FROM study_check_in_records WHERE date = :date LIMIT 1")
    suspend fun getRecordByDate(date: Long): StudyCheckInEntity?
    
    /**
     * 删除所有打卡记录
     */
    @Query("DELETE FROM study_check_in_records")
    suspend fun clearAll()
}

