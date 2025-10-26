package com.yanlab.app.data.study.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 考试统计 Room Entity
 * 
 * 数据库表：study_exam_stats
 * 用于存储用户在各题库的答题统计信息
 */
@Entity(tableName = "study_exam_stats")
data class StudyExamStatsEntity(
    @PrimaryKey
    val bankId: String,  // 关联题库ID
    val completedQuestions: Int = 0,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val correctRate: Float = 0.0f,  // 0.0 ~ 1.0
    val lastPracticeTime: Long = 0L  // 最后练习时间戳
)

