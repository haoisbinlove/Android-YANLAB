package com.yanlab.app.data.focus

import com.yanlab.app.data.local.dao.FocusSessionDao
import com.yanlab.app.data.local.entity.FocusSessionEntity
import com.yanlab.app.domain.focus.FocusTimerRepository
import java.util.UUID
import javax.inject.Inject

/**
 * 番茄钟Repository实现
 * 
 * 负责专注记录的数据库操作
 */
class FocusTimerRepositoryImpl @Inject constructor(
    private val focusSessionDao: FocusSessionDao
) : FocusTimerRepository {
    
    override suspend fun createFocusSession(
        planId: String?,
        title: String,
        durationMinutes: Int
    ): String {
        val sessionId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        
        val session = FocusSessionEntity(
            id = sessionId,
            title = title,
            taskId = null,
            planId = planId,
            startTime = now,
            endTime = null,
            duration = durationMinutes * 60L, // 转为秒
            isPaused = false,
            pausedDuration = 0L,
            createdAt = now
        )
        
        focusSessionDao.insertSession(session)
        
        return sessionId
    }
    
    override suspend fun updateFocusSession(
        sessionId: String,
        endTime: Long,
        actualDuration: Long,
        isCompleted: Boolean
    ) {
        // 查询现有记录
        val existingSession = focusSessionDao.getSessionById(sessionId)
        
        if (existingSession != null) {
            // 更新记录
            val updatedSession = existingSession.copy(
                endTime = endTime,
                duration = actualDuration,
                isPaused = false
            )
            
            focusSessionDao.updateSession(updatedSession)
        }
    }
}

