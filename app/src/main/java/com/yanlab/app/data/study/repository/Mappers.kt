package com.yanlab.app.data.study.repository

import com.yanlab.app.data.study.datasource.*
import com.yanlab.app.data.study.entity.*
import com.yanlab.app.domain.study.model.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * 数据映射器
 * 
 * 负责Domain模型、Entity和DTO之间的相互转换
 */

// ========== Paper Resource Mappers ==========

fun PaperResourceDto.toEntity() = StudyPaperResourceEntity(
    id = id,
    title = title,
    url = url,
    type = type,
    parentId = parentId
)

fun StudyPaperResourceEntity.toDomain() = PaperResource(
    id = id,
    title = title,
    url = url,
    type = ResourceType.valueOf(type),
    parentId = parentId
)

// ========== Learning Item Mappers ==========

fun LearningItemDto.toEntity() = StudyLearningItemEntity(
    id = id,
    title = title,
    description = description,
    category = category,
    tags = Json.encodeToString(tags),  // 转为JSON字符串
    difficulty = difficulty,
    progress = progress,
    isFavorite = isFavorite,
    coverUrl = coverUrl,
    totalDuration = totalDuration,
    chapterCount = chapterCount,
    resourceManifest = resourceManifest
)

fun StudyLearningItemEntity.toDomain() = LearningItem(
    id = id,
    title = title,
    description = description,
    category = LearningCategory.fromString(category),
    tags = try { Json.decodeFromString<List<String>>(tags) } catch (e: Exception) { emptyList() },
    difficulty = Difficulty.fromString(difficulty),
    progress = progress,
    isFavorite = isFavorite,
    coverUrl = coverUrl,
    totalDuration = totalDuration,
    chapterCount = chapterCount,
    resourceManifest = resourceManifest
)

// ========== Question Bank Mappers ==========

fun QuestionBankDto.toEntity() = StudyQuestionBankEntity(
    id = id,
    title = title,
    type = type,
    description = description,
    totalQuestions = totalQuestions,
    difficulty = difficulty,
    tags = Json.encodeToString(tags),
    lastUpdated = lastUpdated,
    completedQuestions = completedQuestions,
    correctRate = correctRate
)

fun StudyQuestionBankEntity.toDomain() = QuestionBank(
    id = id,
    title = title,
    type = ExamType.fromString(type),
    description = description,
    totalQuestions = totalQuestions,
    difficulty = Difficulty.fromString(difficulty),
    tags = try { Json.decodeFromString<List<String>>(tags) } catch (e: Exception) { emptyList() },
    lastUpdated = lastUpdated,
    completedQuestions = completedQuestions,
    correctRate = correctRate
)

// ========== Check In Mappers ==========

fun StudyCheckInEntity.toDomain() = CheckInRecord(
    id = id.toString(),
    date = date,
    questionCount = questionCount,
    duration = duration
)

fun CheckInRecord.toEntity() = StudyCheckInEntity(
    id = if (id.isEmpty()) 0 else id.toLongOrNull() ?: 0,
    date = date,
    questionCount = questionCount,
    duration = duration
)

// ========== Exam Stats Mappers ==========

fun StudyExamStatsEntity.toDomain() = ExamStats(
    bankId = bankId,
    completedQuestions = completedQuestions,
    correctCount = correctCount,
    wrongCount = wrongCount,
    correctRate = correctRate,
    lastPracticeTime = lastPracticeTime
)

fun ExamStats.toEntity() = StudyExamStatsEntity(
    bankId = bankId,
    completedQuestions = completedQuestions,
    correctCount = correctCount,
    wrongCount = wrongCount,
    correctRate = correctRate,
    lastPracticeTime = lastPracticeTime
)

