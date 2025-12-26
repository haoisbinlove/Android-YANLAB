package com.yanlab.app.data.study.repository

import com.yanlab.app.data.study.dao.StudyCheckInDao
import com.yanlab.app.data.study.dao.StudyExamDao
import com.yanlab.app.data.study.datasource.AssetDataSource
import com.yanlab.app.domain.study.model.CheckInRecord
import com.yanlab.app.domain.study.model.ExamStats
import com.yanlab.app.domain.study.model.ExamType
import com.yanlab.app.domain.study.model.QuestionBank
import com.yanlab.app.domain.study.repository.ExamRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.Calendar
import javax.inject.Inject

/**
 * 考试题库仓库实现
 * 
 * Data层具体实现，协调Asset数据源、Room数据库
 * 管理题库、统计、打卡记录等数据
 */
class ExamRepositoryImpl @Inject constructor(
    private val examDao: StudyExamDao,
    private val checkInDao: StudyCheckInDao,
    private val assetDataSource: AssetDataSource
) : ExamRepository {
    
    private var isDataImported = false
    
    override fun getAllQuestionBanks(): Flow<List<QuestionBank>> {
        return examDao.getAllBanks().map { entities ->
            // 如果数据库为空，先导入数据
            if (entities.isEmpty() && !isDataImported) {
                importQuestionBanks()
                isDataImported = true
            }
            entities.map { it.toDomain() }
        }
    }
    
    override fun getQuestionBanksByType(type: ExamType): Flow<List<QuestionBank>> {
        return examDao.getBanksByType(type.name).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override suspend fun getQuestionBankById(bankId: String): QuestionBank? {
        ensureDataImported()
        return examDao.getBankById(bankId)?.toDomain()
    }
    
    override suspend fun importQuestionBanks(): Boolean {
        return try {
            val dtos = assetDataSource.loadQuestionBanks()
            val entities = dtos.map { it.toEntity() }
            examDao.insertBanks(entities)
            isDataImported = true
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
    
    override suspend fun updateExamStats(stats: ExamStats) {
        examDao.insertStats(stats.toEntity())
    }
    
    override suspend fun getExamStats(bankId: String): ExamStats? {
        return examDao.getStatsByBankId(bankId)?.toDomain()
    }

    override suspend fun recordPracticeResult(bankId: String, isCorrect: Boolean) {
        ensureDataImported()

        val now = System.currentTimeMillis()
        val bankEntity = examDao.getBankById(bankId) ?: return
        val existingStats = examDao.getStatsByBankId(bankId)?.toDomain()

        val currentCompleted = existingStats?.completedQuestions ?: 0
        val currentCorrect = existingStats?.correctCount ?: 0
        val currentWrong = existingStats?.wrongCount ?: 0

        val nextCompleted = currentCompleted + 1
        val nextCorrect = currentCorrect + if (isCorrect) 1 else 0
        val nextWrong = currentWrong + if (isCorrect) 0 else 1
        val nextRate = if (nextCompleted > 0) nextCorrect.toFloat() / nextCompleted else 0f

        updateExamStats(
            ExamStats(
                bankId = bankId,
                completedQuestions = nextCompleted,
                correctCount = nextCorrect,
                wrongCount = nextWrong,
                correctRate = nextRate,
                lastPracticeTime = now
            )
        )

        val cappedCompleted = nextCompleted.coerceAtMost(bankEntity.totalQuestions)
        examDao.updateBankProgress(
            bankId = bankId,
            completedQuestions = cappedCompleted,
            correctRate = nextRate
        )
    }
    
    // ========== 打卡相关 ==========
    
    override suspend fun addCheckInRecord(record: CheckInRecord) {
        checkInDao.insert(record.toEntity())
    }
    
    override fun getCheckInRecords(startDate: Long, endDate: Long): Flow<List<CheckInRecord>> {
        return checkInDao.getRecordsByDateRange(startDate, endDate).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override suspend fun getConsecutiveCheckInDays(): Int {
        val allRecords = checkInDao.getAllRecords().first()
        if (allRecords.isEmpty()) return 0
        
        // 按日期降序排列
        val sortedRecords = allRecords.sortedByDescending { it.date }
        
        // 获取今天的日期（只保留年月日）
        val today = getTodayDateTimestamp()
        
        // 检查今天是否打卡
        val hasCheckedToday = sortedRecords.firstOrNull()?.date == today
        
        var consecutiveDays = 0
        var currentDate = today
        
        for (record in sortedRecords) {
            if (record.date == currentDate) {
                consecutiveDays++
                currentDate = getPreviousDateTimestamp(currentDate)
            } else if (record.date < currentDate) {
                // 中断了连续打卡
                break
            }
        }
        
        return consecutiveDays
    }
    
    override suspend fun hasCheckedInToday(): Boolean {
        val today = getTodayDateTimestamp()
        return checkInDao.getRecordByDate(today) != null
    }
    
    /**
     * 确保数据已导入
     */
    private suspend fun ensureDataImported() {
        if (!isDataImported) {
            val currentData = examDao.getAllBanks().first()
            if (currentData.isEmpty()) {
                importQuestionBanks()
            }
            isDataImported = true
        }
    }
    
    /**
     * 获取今天的日期时间戳（只保留年月日）
     */
    private fun getTodayDateTimestamp(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
    
    /**
     * 获取前一天的日期时间戳
     */
    private fun getPreviousDateTimestamp(timestamp: Long): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        calendar.add(Calendar.DAY_OF_YEAR, -1)
        return calendar.timeInMillis
    }
}
