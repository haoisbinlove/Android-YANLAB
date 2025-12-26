package com.yanlab.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.yanlab.app.data.local.entity.FocusSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusSessionDao {
    // 查询最近的 10 条专注记录，并按开始时间（降序）排序
    @Query("SELECT * FROM focus_sessions ORDER BY startTime DESC LIMIT 10")
    fun getRecentSessions(): Flow<List<FocusSessionEntity>>

    // 根据给定的时间范围查询专注记录
    @Query("SELECT * FROM focus_sessions WHERE startTime >= :startTime AND startTime <= :endTime")
    fun getSessionsByTimeRange(startTime: Long, endTime: Long): Flow<List<FocusSessionEntity>>

    // 插入一个新的专注时段记录，如果记录已存在则替换
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: FocusSessionEntity)

    // 更新一个已存在的专注时段记录
    @Update
    suspend fun updateSession(session: FocusSessionEntity)
    
    // 根据ID查询单个专注记录
    @Query("SELECT * FROM focus_sessions WHERE id = :sessionId LIMIT 1")
    suspend fun getSessionById(sessionId: String): FocusSessionEntity?
    
    // 根据计划ID查询相关的专注记录
    @Query("SELECT * FROM focus_sessions WHERE planId = :planId ORDER BY startTime DESC")
    fun getSessionsByPlanId(planId: String): Flow<List<FocusSessionEntity>>
}