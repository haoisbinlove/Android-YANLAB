package com.yanlab.moodwall.repository

import com.yanlab.moodwall.database.DatabaseFactory
import com.yanlab.moodwall.database.tables.StudyPlansTable
import com.yanlab.moodwall.database.tables.StudySessionsTable
import com.yanlab.moodwall.models.plans.CreatePlanRequest
import com.yanlab.moodwall.models.plans.DailyBreakdown
import com.yanlab.moodwall.models.plans.DailyStatsResponse
import com.yanlab.moodwall.models.plans.PlanDto
import com.yanlab.moodwall.models.plans.SubjectMinutes
import com.yanlab.moodwall.models.plans.StudySessionRequest
import com.yanlab.moodwall.models.plans.UpdatePlanRequest
import com.yanlab.moodwall.models.plans.WeeklyStatsResponse
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.toJavaInstant
import kotlinx.datetime.toKotlinInstant
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SortOrder
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.SqlExpressionBuilder.greaterEq
import org.jetbrains.exposed.sql.SqlExpressionBuilder.less
import org.jetbrains.exposed.sql.SqlExpressionBuilder.lessEq
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.andWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.select
import org.jetbrains.exposed.sql.update
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.temporal.TemporalAdjusters
import java.util.UUID

class StudyPlanRepository {

    suspend fun createPlan(userId: String, request: CreatePlanRequest): PlanDto {
        val subject = request.subject.trim()
        require(subject.isNotEmpty()) { "科目不能为空" }
        require(request.expectedMinutes > 0) { "预计时长必须大于 0" }

        val targetDate = LocalDate.parse(request.targetDate)
        val now = nowUtc()
        val planId = UUID.randomUUID()

        DatabaseFactory.dbQuery {
            StudyPlansTable.insert {
                it[id] = planId
                it[StudyPlansTable.userId] = userId
                it[StudyPlansTable.subject] = subject
                it[expectedMinutes] = request.expectedMinutes
                it[StudyPlansTable.targetDate] = targetDate
                it[note] = request.note
                it[createdAt] = now
                it[updatedAt] = now
            }
        }

        return getPlan(userId, planId) ?: error("创建计划失败")
    }

    suspend fun updatePlan(userId: String, planId: UUID, request: UpdatePlanRequest): PlanDto {
        val now = nowUtc()
        val updated = DatabaseFactory.dbQuery {
            StudyPlansTable.update({
                (StudyPlansTable.id eq planId) and (StudyPlansTable.userId eq userId)
            }) {
                request.subject?.let { subject ->
                    require(subject.isNotBlank()) { "科目不能为空" }
                    it[StudyPlansTable.subject] = subject.trim()
                }
                request.expectedMinutes?.let { minutes ->
                    require(minutes > 0) { "预计时长必须大于 0" }
                    it[StudyPlansTable.expectedMinutes] = minutes
                }
                request.targetDate?.let { date ->
                    it[StudyPlansTable.targetDate] = LocalDate.parse(date)
                }
                if (request.note != null) {
                    it[note] = request.note
                }
                request.status?.let { statusValue ->
                    it[status] = statusValue
                }
                it[updatedAt] = now
            }
        }
        if (updated == 0) throw NotFoundException("计划不存在")
        return getPlan(userId, planId)!!
    }

    suspend fun completePlan(userId: String, planId: UUID): PlanDto {
        val updated = DatabaseFactory.dbQuery {
            StudyPlansTable.update({
                (StudyPlansTable.id eq planId) and (StudyPlansTable.userId eq userId)
            }) {
                it[status] = "completed"
                it[updatedAt] = nowUtc()
            }
        }
        if (updated == 0) throw NotFoundException("计划不存在")
        return getPlan(userId, planId)!!
    }

    suspend fun addSession(userId: String, planId: UUID, request: StudySessionRequest) {
        val plan = getPlan(userId, planId) ?: throw NotFoundException("计划不存在")
        require(request.actualMinutes > 0) { "学习时长必须大于 0" }

        val startTime = request.startTime?.let { LocalDateTime.parse(it) } ?: nowUtc()
        val endTime = request.endTime?.let { LocalDateTime.parse(it) }
            ?: startTime.plusMinutes(request.actualMinutes.toLong())

        DatabaseFactory.dbQuery {
            StudySessionsTable.insert {
                it[id] = UUID.randomUUID()
                it[StudySessionsTable.planId] = planId
                it[StudySessionsTable.userId] = userId
                it[StudySessionsTable.studySubject] = plan.subject
                it[StudySessionsTable.actualMinutes] = request.actualMinutes
                it[StudySessionsTable.startTime] = startTime
                it[StudySessionsTable.endTime] = endTime
                it[StudySessionsTable.note] = request.note
                it[StudySessionsTable.createdAt] = nowUtc()
            }
        }
    }

    suspend fun dailyStats(userId: String, date: LocalDate): DailyStatsResponse {
        val start = date.atStartOfDay()
        val end = start.plusDays(1)

        val completedPlans = DatabaseFactory.dbQuery {
            StudyPlansTable
                .select {
                    (StudyPlansTable.userId eq userId) and
                        (StudyPlansTable.targetDate eq date) and
                        (StudyPlansTable.status eq "completed")
                }
                .count()
        }.toInt()

        val sessions = sessionRows(userId, start, end)
        val totalMinutes = sessions.sumOf { it.minutes }
        val subjectMinutes = sessions
            .groupBy { it.subject }
            .map { SubjectMinutes(it.key, it.value.sumOf(SessionRow::minutes)) }

        return DailyStatsResponse(
            date = date.toString(),
            completedPlans = completedPlans,
            totalMinutes = totalMinutes,
            subjectMinutes = subjectMinutes
        )
    }

    suspend fun weeklyStats(userId: String, requestedStart: LocalDate): WeeklyStatsResponse {
        val start = requestedStart.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val end = start.plusDays(6)
        val startDateTime = start.atStartOfDay()
        val endDateTime = end.plusDays(1).atStartOfDay()

        val completedPlans = DatabaseFactory.dbQuery {
            StudyPlansTable
                .select {
                    (StudyPlansTable.userId eq userId) and
                        (StudyPlansTable.targetDate greaterEq start) and
                        (StudyPlansTable.targetDate lessEq end) and
                        (StudyPlansTable.status eq "completed")
                }
                .count()
        }.toInt()

        val sessions = sessionRows(userId, startDateTime, endDateTime)
        val totalMinutes = sessions.sumOf { it.minutes }
        val days = 7
        val averageMinutes = if (days > 0) totalMinutes / days else 0

        val subjectMinutes = sessions
            .groupBy { it.subject }
            .map { SubjectMinutes(it.key, it.value.sumOf(SessionRow::minutes)) }

        val dailyBreakdown = (0 until days).map { offset ->
            val day = start.plusDays(offset.toLong())
            val minutes = sessions
                .filter { it.date == day }
                .sumOf(SessionRow::minutes)
            DailyBreakdown(
                date = day.toString(),
                studyMinutes = minutes
            )
        }

        return WeeklyStatsResponse(
            startDate = start.toString(),
            endDate = end.toString(),
            completedPlans = completedPlans,
            totalMinutes = totalMinutes,
            averageDailyMinutes = averageMinutes,
            dailyBreakdown = dailyBreakdown,
            subjectMinutes = subjectMinutes
        )
    }

    private suspend fun getPlan(userId: String, planId: UUID): PlanDto? {
        val row = DatabaseFactory.dbQuery {
            StudyPlansTable
                .select { (StudyPlansTable.id eq planId) and (StudyPlansTable.userId eq userId) }
                .singleOrNull()
        } ?: return null

        return row.toPlanDto()
    }

    private fun ResultRow.toPlanDto(): PlanDto =
        PlanDto(
            id = this[StudyPlansTable.id].toString(),
            subject = this[StudyPlansTable.subject],
            expectedMinutes = this[StudyPlansTable.expectedMinutes],
            targetDate = this[StudyPlansTable.targetDate].toString(),
            status = this[StudyPlansTable.status],
            note = this[StudyPlansTable.note],
            createdAt = this[StudyPlansTable.createdAt].toInstantUtc().toString(),
            updatedAt = this[StudyPlansTable.updatedAt].toInstantUtc().toString()
        )

    private data class SessionRow(
        val subject: String,
        val minutes: Int,
        val date: LocalDate
    )

    private suspend fun sessionRows(
        userId: String,
        start: LocalDateTime,
        end: LocalDateTime
    ): List<SessionRow> {
        val rows = DatabaseFactory.dbQuery {
            StudySessionsTable
                .select {
                    (StudySessionsTable.userId eq userId) and
                        (StudySessionsTable.startTime greaterEq start) and
                        (StudySessionsTable.startTime less end)
                }
                .orderBy(StudySessionsTable.startTime, SortOrder.ASC)
                .toList()
        }

        return rows.map {
            SessionRow(
                subject = it[StudySessionsTable.studySubject],
                minutes = it[StudySessionsTable.actualMinutes],
                date = it[StudySessionsTable.startTime].toLocalDate()
            )
        }
    }

    private fun LocalDateTime.toInstantUtc(): Instant =
        this.toInstant(ZoneOffset.UTC).toKotlinInstant()

    private fun LocalDateTime.toLocalDate(): LocalDate =
        LocalDate.of(year, monthValue, dayOfMonth)

    private fun nowUtc(): LocalDateTime =
        LocalDateTime.ofInstant(Clock.System.now().toJavaInstant(), ZoneOffset.UTC)
}
