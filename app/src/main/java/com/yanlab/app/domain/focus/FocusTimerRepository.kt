package com.yanlab.app.domain.focus

/**
 * 番茄钟Repository接口
 * 
 * 定义专注记录的数据操作接口
 */
interface FocusTimerRepository {
    
    /**
     * 创建专注记录
     * 
     * @param planId 关联的计划ID（可为空）
     * @param title 专注标题
     * @param durationMinutes 目标时长（分钟）
     * @return 专注记录ID
     */
    suspend fun createFocusSession(
        planId: String?,
        title: String,
        durationMinutes: Int
    ): String
    
    /**
     * 更新专注记录
     * 
     * @param sessionId 专注记录ID
     * @param endTime 结束时间
     * @param actualDuration 实际时长（秒）
     * @param isCompleted 是否完成
     */
    suspend fun updateFocusSession(
        sessionId: String,
        endTime: Long,
        actualDuration: Long,
        isCompleted: Boolean
    )
}








