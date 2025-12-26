package com.yanlab.moodwall.models.plans

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PlanDto(
    val id: String,
    val subject: String,
    @SerialName("expected_minutes")
    val expectedMinutes: Int,
    @SerialName("target_date")
    val targetDate: String,
    val status: String,
    val note: String? = null,
    @SerialName("created_at")
    val createdAt: String,
    @SerialName("updated_at")
    val updatedAt: String
)

@Serializable
data class CreatePlanRequest(
    val subject: String,
    @SerialName("expected_minutes")
    val expectedMinutes: Int,
    @SerialName("target_date")
    val targetDate: String,
    val note: String? = null
)

@Serializable
data class UpdatePlanRequest(
    val subject: String? = null,
    @SerialName("expected_minutes")
    val expectedMinutes: Int? = null,
    @SerialName("target_date")
    val targetDate: String? = null,
    val note: String? = null,
    val status: String? = null
)

@Serializable
data class StudySessionRequest(
    @SerialName("actual_minutes")
    val actualMinutes: Int,
    @SerialName("start_time")
    val startTime: String? = null,
    @SerialName("end_time")
    val endTime: String? = null,
    val note: String? = null
)

@Serializable
data class DailyStatsResponse(
    val date: String,
    @SerialName("completed_plans")
    val completedPlans: Int,
    @SerialName("total_minutes")
    val totalMinutes: Int,
    @SerialName("subject_minutes")
    val subjectMinutes: List<SubjectMinutes>
)

@Serializable
data class WeeklyStatsResponse(
    @SerialName("start_date")
    val startDate: String,
    @SerialName("end_date")
    val endDate: String,
    @SerialName("completed_plans")
    val completedPlans: Int,
    @SerialName("total_minutes")
    val totalMinutes: Int,
    @SerialName("average_daily_minutes")
    val averageDailyMinutes: Int,
    @SerialName("daily_breakdown")
    val dailyBreakdown: List<DailyBreakdown>,
    @SerialName("subject_minutes")
    val subjectMinutes: List<SubjectMinutes>
)

@Serializable
data class SubjectMinutes(
    val subject: String,
    val minutes: Int
)

@Serializable
data class DailyBreakdown(
    val date: String,
    @SerialName("study_minutes")
    val studyMinutes: Int
)
