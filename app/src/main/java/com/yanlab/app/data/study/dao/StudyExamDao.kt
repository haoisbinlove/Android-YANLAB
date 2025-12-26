package com.yanlab.app.data.study.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.yanlab.app.data.study.entity.StudyExamStatsEntity
import com.yanlab.app.data.study.entity.StudyQuestionBankEntity
import kotlinx.coroutines.flow.Flow

/**
 * 考试题库 DAO
 * 
 * 提供题库和统计信息的数据库操作接口
 */
@Dao
interface StudyExamDao {
    
    // ========== 题库操作 ==========
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBanks(banks: List<StudyQuestionBankEntity>)
    
    @Query("SELECT * FROM study_question_banks")
    fun getAllBanks(): Flow<List<StudyQuestionBankEntity>>
    
    @Query("SELECT * FROM study_question_banks WHERE type = :type")
    fun getBanksByType(type: String): Flow<List<StudyQuestionBankEntity>>
    
    @Query("SELECT * FROM study_question_banks WHERE id = :bankId")
    suspend fun getBankById(bankId: String): StudyQuestionBankEntity?

    @Query("""
        UPDATE study_question_banks 
        SET completedQuestions = :completedQuestions, correctRate = :correctRate 
        WHERE id = :bankId
    """)
    suspend fun updateBankProgress(
        bankId: String,
        completedQuestions: Int,
        correctRate: Float
    )
    
    // ========== 统计操作 ==========
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStats(stats: StudyExamStatsEntity)
    
    @Query("SELECT * FROM study_exam_stats WHERE bankId = :bankId")
    suspend fun getStatsByBankId(bankId: String): StudyExamStatsEntity?
}
