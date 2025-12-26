package com.yanlab.app.data.study.datasource

import kotlinx.serialization.Serializable

/**
 * JSON数据传输对象(DTO)
 * 
 * 用于解析assets目录下的JSON文件
 */

// ========== 论文资源 ==========
@Serializable
data class PaperResourceDto(
    val id: String,
    val title: String,
    val url: String,
    val type: String,
    val parentId: String? = null
)

@Serializable
data class PapersWrapper(
    val papers: List<PaperResourceDto>
)

// ========== 学习项目 ==========
@Serializable
data class LearningItemDto(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val tags: List<String>,
    val difficulty: String,
    val progress: Float = 0.0f,
    val isFavorite: Boolean = false,
    val coverUrl: String = "",
    val totalDuration: Int = 0,
    val chapterCount: Int = 0,
    // 可选：课程资源清单（随 APK 打包的章节/视频列表），例如 "study/resources/android-basic.json"
    val resourceManifest: String? = null
)

@Serializable
data class LessonsWrapper(
    val lessons: List<LearningItemDto>
)

// ========== 题库 ==========
@Serializable
data class QuestionBankDto(
    val id: String,
    val title: String,
    val type: String,
    val description: String,
    val totalQuestions: Int,
    val difficulty: String,
    val tags: List<String>,
    val lastUpdated: Long,
    val completedQuestions: Int = 0,
    val correctRate: Float = 0.0f
)

@Serializable
data class ExamBanksWrapper(
    val examBanks: List<QuestionBankDto>
)

// ========== 示例题目（刷题演示） ==========
@Serializable
data class PracticeQuestionDto(
    val id: String,
    val stem: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String = "",
    val source: String = "示例题（自编）"
)

@Serializable
data class PracticeQuestionSetDto(
    val bankId: String,
    val questions: List<PracticeQuestionDto>
)

@Serializable
data class ExamQuestionsWrapper(
    val banks: List<PracticeQuestionSetDto>
)
