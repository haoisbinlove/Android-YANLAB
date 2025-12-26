package com.yanlab.moodwall.models

import kotlinx.datetime.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MoodPostResponse(
    val id: String,
    @SerialName("anonymous_id")
    val anonymousId: String,
    val content: String,
    @SerialName("image_url")
    val imageUrl: String?,
    @SerialName("like_count")
    val likeCount: Int,
    @SerialName("comment_count")
    val commentCount: Int,
    val liked: Boolean,
    @Serializable(with = InstantSerializer::class)
    @SerialName("created_at")
    val createdAt: Instant,
    @SerialName("comments_preview")
    val commentsPreview: List<MoodCommentResponse> = emptyList()
)

@Serializable
data class MoodCommentResponse(
    val id: String,
    @SerialName("anonymous_id")
    val anonymousId: String,
    val content: String,
    @Serializable(with = InstantSerializer::class)
    @SerialName("created_at")
    val createdAt: Instant
)

@Serializable
data class MoodFeedResponse(
    val items: List<MoodPostResponse>,
    @SerialName("next_cursor")
    val nextCursor: String?
)

@Serializable
data class CreateMoodRequest(
    val content: String,
    @SerialName("image_url")
    val imageUrl: String? = null
)

@Serializable
data class CommentRequest(
    val content: String
)

@Serializable
data class ApiError(
    val code: String,
    val message: String
)
