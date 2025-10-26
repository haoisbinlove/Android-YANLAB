package com.yanlab.app.domain.study.model

/**
 * 题库 Domain 模型
 */
data class QuestionBank(
    val id: String,
    val title: String,
    val type: ExamType,
    val description: String,
    val totalQuestions: Int,
    val difficulty: Difficulty,
    val tags: List<String>,
    val lastUpdated: Long,  // 时间戳
    val completedQuestions: Int = 0,
    val correctRate: Float = 0.0f  // 0.0 ~ 1.0
)

/**
 * 考试类型枚举
 */
enum class ExamType(val displayName: String) {
    CIVIL_SERVICE("公务员"),
    INSTITUTION("事业单位");
    
    companion object {
        fun fromString(value: String): ExamType {
            return when (value) {
                "CivilService", "公务员" -> CIVIL_SERVICE
                "Institution", "事业单位" -> INSTITUTION
                else -> CIVIL_SERVICE
            }
        }
    }
}

/**
 * 打卡记录 Domain 模型
 */
data class CheckInRecord(
    val id: String = "",
    val date: Long,  // 日期时间戳
    val questionCount: Int,  // 当日刷题数量
    val duration: Int  // 用时（秒）
)

/**
 * 考试统计 Domain 模型
 */
data class ExamStats(
    val bankId: String,
    val completedQuestions: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val correctRate: Float,  // 0.0 ~ 1.0
    val lastPracticeTime: Long  // 最后练习时间
)

