package com.yanlab.app.data.entertainment.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface MoodWallApi {
    @GET("moods")
    suspend fun fetchMoods(
        @Query("limit") limit: Int? = null,
        @Query("cursor") cursor: String? = null
    ): MoodFeedResponse

    @POST("moods")
    suspend fun createMood(@Body request: CreateMoodRequest): MoodPostDto

    @POST("moods/{id}/like")
    suspend fun like(@Path("id") id: String): MoodPostDto

    @DELETE("moods/{id}/like")
    suspend fun unlike(@Path("id") id: String): MoodPostDto

    @POST("moods/{id}/comments")
    suspend fun comment(
        @Path("id") id: String,
        @Body request: CommentRequest
    ): MoodCommentDto
}

@Serializable
data class MoodFeedResponse(
    val items: List<MoodPostDto>,
    @SerialName("next_cursor")
    val nextCursor: String? = null
)

@Serializable
data class MoodPostDto(
    val id: String,
    @SerialName("anonymous_id")
    val anonymousId: String,
    val content: String,
    @SerialName("image_url")
    val imageUrl: String? = null,
    @SerialName("like_count")
    val likeCount: Int,
    @SerialName("comment_count")
    val commentCount: Int,
    val liked: Boolean = false,
    @SerialName("created_at")
    val createdAt: String,
    @SerialName("comments_preview")
    val commentsPreview: List<MoodCommentDto> = emptyList()
)

@Serializable
data class MoodCommentDto(
    val id: String,
    @SerialName("anonymous_id")
    val anonymousId: String,
    val content: String,
    @SerialName("created_at")
    val createdAt: String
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
