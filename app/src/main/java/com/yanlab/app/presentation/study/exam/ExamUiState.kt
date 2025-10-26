package com.yanlab.app.presentation.study.exam

import com.yanlab.app.domain.study.model.CheckInRecord
import com.yanlab.app.domain.study.model.ExamType
import com.yanlab.app.domain.study.model.QuestionBank

/**
 * 考公考公！UI 状态
 * 
 * 管理题库列表、打卡记录、统计数据
 */
data class ExamUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    
    // 题库列表
    val allBanks: List<QuestionBank> = emptyList(),
    val filteredBanks: List<QuestionBank> = emptyList(),
    
    // 当前选中的考试类型
    val selectedType: ExamType = ExamType.CIVIL_SERVICE,
    
    // 打卡数据
    val checkInRecords: List<CheckInRecord> = emptyList(),
    val consecutiveDays: Int = 0,
    val hasCheckedInToday: Boolean = false,
    val totalCheckInDays: Int = 0,
    
    // 统计数据
    val totalBanks: Int = 0,
    val totalQuestions: Int = 0,
    val completedQuestions: Int = 0,
    val averageCorrectRate: Float = 0f,
    
    // UI 交互状态
    val snackbarMessage: String? = null,
    val showCheckInDialog: Boolean = false
)

