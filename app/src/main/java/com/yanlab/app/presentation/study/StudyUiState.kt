package com.yanlab.app.presentation.study

import com.yanlab.app.domain.study.model.LearningItem
import com.yanlab.app.domain.study.model.PaperResource
import com.yanlab.app.domain.study.model.QuestionBank

/**
 * 学习板块 UI 状态
 * 
 * 定义学习板块根页面的UI状态数据结构
 */
data class StudyUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    
    // 论文资源
    val paperResources: List<PaperResource> = emptyList(),
    
    // 学习项目
    val learningItems: List<LearningItem> = emptyList(),
    
    // 题库
    val questionBanks: List<QuestionBank> = emptyList(),
    
    // 统计数据
    val totalCourses: Int = 0,
    val completedCourses: Int = 0,
    val totalQuestions: Int = 0,
    val consecutiveCheckInDays: Int = 0,

    // 今日学习进度（来自今日计划）
    val todayTotalPlans: Int = 0,
    val todayCompletedPlans: Int = 0,
    val todayFocusedMinutes: Int = 0,
    val todayTargetMinutes: Int = 0
)
