package com.yanlab.moodwall.database.tables

import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.date
import org.jetbrains.exposed.sql.javatime.datetime
import java.time.LocalDateTime
import java.time.ZoneOffset

object MoodAuthorsTable : Table("mood_author_map") {
    val userId = varchar("user_id", 64)
    val anonymousUuid = uuid("anonymous_uuid")

    override val primaryKey = PrimaryKey(userId)
}

object MoodPostsTable : Table("mood_posts") {
    val id = uuid("id")
    val anonymousUuid = uuid("anonymous_uuid")
    val content = text("content")
    val imageUrl = varchar("image_url", length = 512).nullable()
    val likeCount = integer("like_count").default(0)
    val commentCount = integer("comment_count").default(0)
    val status = varchar("status", 32).default("normal")
    val createdAt = datetime("created_at").clientDefault { utcNow() }
    val updatedAt = datetime("updated_at").clientDefault { utcNow() }

    override val primaryKey = PrimaryKey(id)
}

object MoodLikesTable : Table("mood_likes") {
    val postId = uuid("post_id").references(MoodPostsTable.id, onDelete = ReferenceOption.CASCADE)
    val userId = varchar("user_id", 64)
    val createdAt = datetime("created_at").clientDefault { utcNow() }

    override val primaryKey = PrimaryKey(postId, userId)
}

object MoodCommentsTable : Table("mood_comments") {
    val id = uuid("id")
    val postId = uuid("post_id").references(MoodPostsTable.id, onDelete = ReferenceOption.CASCADE)
    val anonymousUuid = uuid("anonymous_uuid")
    val content = text("content")
    val createdAt = datetime("created_at").clientDefault { utcNow() }

    override val primaryKey = PrimaryKey(id)
}

object StudyPlansTable : Table("study_plans") {
    val id = uuid("id")
    val userId = varchar("user_id", length = 64)
    val subject = varchar("subject", length = 64)
    val expectedMinutes = integer("expected_minutes")
    val targetDate = date("target_date")
    val status = varchar("status", length = 24).default("active")
    val note = varchar("note", length = 512).nullable()
    val createdAt = datetime("created_at").clientDefault { utcNow() }
    val updatedAt = datetime("updated_at").clientDefault { utcNow() }

    override val primaryKey = PrimaryKey(id)
}

object StudySessionsTable : Table("study_sessions") {
    val id = uuid("id")
    val planId = uuid("plan_id").references(StudyPlansTable.id, onDelete = ReferenceOption.CASCADE)
    val userId = varchar("user_id", 64)
    val studySubject = varchar("subject", 64)
    val actualMinutes = integer("actual_minutes")
    val startTime = datetime("start_time")
    val endTime = datetime("end_time")
    val note = varchar("note", 512).nullable()
    val createdAt = datetime("created_at").clientDefault { utcNow() }

    override val primaryKey = PrimaryKey(id)
}

private fun utcNow(): LocalDateTime = LocalDateTime.now(ZoneOffset.UTC)
