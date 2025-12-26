package com.yanlab.app.domain.study.repository

import com.yanlab.app.domain.study.model.CheckInRecord
import com.yanlab.app.domain.study.model.ExamStats
import com.yanlab.app.domain.study.model.ExamType
import com.yanlab.app.domain.study.model.QuestionBank
import kotlinx.coroutines.flow.Flow

/**
 * 考试题库仓库接口
 * 
 * Domain层定义的数据访问契约，具体实现在Data层
 * 负责管理题库、统计、打卡记录等数据
 */
interface ExamRepository {
    
    /**
     * 获取所有题库
     * 
     * @return Flow<List<QuestionBank>> 题库列表的Flow流
     */
    fun getAllQuestionBanks(): Flow<List<QuestionBank>>
    
    /**
     * 根据类型获取题库
     * 
     * @param type 考试类型（公务员/事业单位）
     * @return Flow<List<QuestionBank>> 筛选后的题库列表
     */
    fun getQuestionBanksByType(type: ExamType): Flow<List<QuestionBank>>
    
    /**
     * 根据ID获取单个题库
     * 
     * @param bankId 题库ID
     * @return QuestionBank? 题库，不存在时返回null
     */
    suspend fun getQuestionBankById(bankId: String): QuestionBank?
    
    /**
     * 导入题库数据（从assets JSON）
     * 
     * @return Boolean 导入是否成功
     */
    suspend fun importQuestionBanks(): Boolean
    
    /**
     * 更新题库统计
     * 
     * @param stats 考试统计数据
     */
    suspend fun updateExamStats(stats: ExamStats)
    
    /**
     * 获取题库统计
     * 
     * @param bankId 题库ID
     * @return ExamStats? 统计数据，不存在时返回null
     */
    suspend fun getExamStats(bankId: String): ExamStats?

    /**
     * 记录一次刷题结果（用于更新题库进度与统计）
     *
     * 注意：不会修改题库总题数 totalQuestions。
     */
    suspend fun recordPracticeResult(bankId: String, isCorrect: Boolean)
    
    // ========== 打卡相关 ==========
    
    /**
     * 添加打卡记录
     * 
     * @param record 打卡记录
     */
    suspend fun addCheckInRecord(record: CheckInRecord)
    
    /**
     * 获取指定日期范围内的打卡记录
     * 
     * @param startDate 开始日期时间戳
     * @param endDate 结束日期时间戳
     * @return Flow<List<CheckInRecord>> 打卡记录列表
     */
    fun getCheckInRecords(startDate: Long, endDate: Long): Flow<List<CheckInRecord>>
    
    /**
     * 获取连续打卡天数
     * 
     * @return Int 连续天数
     */
    suspend fun getConsecutiveCheckInDays(): Int
    
    /**
     * 检查今天是否已打卡
     * 
     * @return Boolean 是否已打卡
     */
    suspend fun hasCheckedInToday(): Boolean
}
