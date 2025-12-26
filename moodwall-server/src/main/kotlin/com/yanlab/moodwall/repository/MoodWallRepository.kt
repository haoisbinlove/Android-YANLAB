package com.yanlab.moodwall.repository

import com.yanlab.moodwall.config.FeatureFlags
import com.yanlab.moodwall.database.DatabaseFactory
import com.yanlab.moodwall.database.tables.MoodAuthorsTable
import com.yanlab.moodwall.database.tables.MoodCommentsTable
import com.yanlab.moodwall.database.tables.MoodLikesTable
import com.yanlab.moodwall.database.tables.MoodPostsTable
import com.yanlab.moodwall.models.CommentRequest
import com.yanlab.moodwall.models.CreateMoodRequest
import com.yanlab.moodwall.models.MoodCommentResponse
import com.yanlab.moodwall.models.MoodFeedResponse
import com.yanlab.moodwall.models.MoodPostResponse
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.toJavaInstant
import kotlinx.datetime.toKotlinInstant
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SortOrder
import org.jetbrains.exposed.sql.SqlExpressionBuilder
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.SqlExpressionBuilder.inList
import org.jetbrains.exposed.sql.SqlExpressionBuilder.lessEq
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.andWhere
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.insertIgnore
import org.jetbrains.exposed.sql.select
import org.jetbrains.exposed.sql.update
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.util.UUID

private const val STATUS_NORMAL = "normal"

class MoodWallRepository(
    featureFlags: FeatureFlags
) {
    private val commentPreviewLimit = featureFlags.commentPreviewLimit.coerceAtLeast(0)

    suspend fun feed(userId: String?, limit: Int, cursor: Instant?): MoodFeedResponse {
        val normalizedLimit = limit.coerceIn(1, 50)
        val rows = DatabaseFactory.dbQuery {
            var query = MoodPostsTable
                .select { MoodPostsTable.status eq STATUS_NORMAL }
                .orderBy(MoodPostsTable.createdAt, SortOrder.DESC)

            cursor?.let { cursorInstant ->
                val cutoff = cursorInstant.toUtcLocalDateTime()
                query = query.andWhere { MoodPostsTable.createdAt.lessEq(cutoff) }
            }

            query.limit(normalizedLimit).toList()
        }

        val postIds = rows.map { it[MoodPostsTable.id] }
        val likedIds = if (userId != null && postIds.isNotEmpty()) {
            DatabaseFactory.dbQuery {
                MoodLikesTable
                    .select { (MoodLikesTable.userId eq userId) and (MoodLikesTable.postId inList postIds) }
                    .map { it[MoodLikesTable.postId] }
                    .toSet()
            }
        } else emptySet()

        val previews = if (commentPreviewLimit > 0 && postIds.isNotEmpty()) {
            fetchPreviewComments(postIds)
        } else emptyMap()

        val items = rows.map { row ->
            val postId = row[MoodPostsTable.id]
            row.toMoodPostResponse(
                liked = likedIds.contains(postId),
                preview = previews[postId].orEmpty()
            )
        }

        return MoodFeedResponse(
            items = items,
            nextCursor = items.lastOrNull()?.createdAt?.toString()
        )
    }

    suspend fun createPost(userId: String, request: CreateMoodRequest): MoodPostResponse {
        val content = request.content.trim()
        require(content.isNotEmpty()) { "内容不能为空" }
        require(content.length <= 500) { "内容长度不能超过 500 字" }

        val authorId = ensureAnonymousId(userId)
        val now = nowUtc()
        val postId = UUID.randomUUID()

        DatabaseFactory.dbQuery {
            MoodPostsTable.insert {
                it[id] = postId
                it[anonymousUuid] = authorId
                it[MoodPostsTable.content] = content
                it[imageUrl] = request.imageUrl
                it[createdAt] = now
                it[updatedAt] = now
                it[status] = STATUS_NORMAL
            }
        }

        return getPost(postId, userId) ?: error("帖子创建失败")
    }

    suspend fun likePost(userId: String, postId: UUID): MoodPostResponse {
        val inserted = DatabaseFactory.dbQuery {
            MoodLikesTable.insertIgnore {
                it[MoodLikesTable.postId] = postId
                it[MoodLikesTable.userId] = userId
            }
        }
        if (inserted.insertedCount > 0) {
            incrementLikeCount(postId, 1)
        }
        return getPostOrThrow(postId, userId)
    }

    suspend fun unlikePost(userId: String, postId: UUID): MoodPostResponse {
        val deleted = DatabaseFactory.dbQuery {
            MoodLikesTable.deleteWhere {
                (MoodLikesTable.postId eq postId) and (MoodLikesTable.userId eq userId)
            }
        }
        if (deleted > 0) {
            incrementLikeCount(postId, -1)
        }
        return getPostOrThrow(postId, userId)
    }

    suspend fun addComment(userId: String, postId: UUID, request: CommentRequest): MoodCommentResponse {
        val content = request.content.trim()
        require(content.isNotEmpty()) { "评论内容不能为空" }
        require(content.length <= 300) { "评论长度不能超过 300 字" }

        getPost(postId, userId) ?: throw NotFoundException("帖子不存在或已被屏蔽")

        val authorId = ensureAnonymousId(userId)
        val commentId = UUID.randomUUID()
        val now = nowUtc()

        DatabaseFactory.dbQuery {
            MoodCommentsTable.insert {
                it[id] = commentId
                it[MoodCommentsTable.postId] = postId
                it[MoodCommentsTable.anonymousUuid] = authorId
                it[MoodCommentsTable.content] = content
                it[createdAt] = now
            }
        }

        incrementCommentCount(postId, 1)

        return MoodCommentResponse(
            id = commentId.toString(),
            anonymousId = displayName(authorId),
            content = content,
            createdAt = now.toApiInstant()
        )
    }

    suspend fun listComments(postId: UUID, limit: Int?, cursor: Instant?): List<MoodCommentResponse> {
        val defaultLimit = if (commentPreviewLimit > 0) commentPreviewLimit * 5 else 20
        val normalizedLimit = (limit ?: defaultLimit).coerceIn(1, 100)

        return DatabaseFactory.dbQuery {
            var query = MoodCommentsTable
                .select { MoodCommentsTable.postId eq postId }
                .orderBy(MoodCommentsTable.createdAt, SortOrder.DESC)

            cursor?.let { cursorInstant ->
                val cutoff = cursorInstant.toUtcLocalDateTime()
                query = query.andWhere { MoodCommentsTable.createdAt.lessEq(cutoff) }
            }

            query.limit(normalizedLimit).map { it.toCommentResponse() }
        }
    }

    private suspend fun ensureAnonymousId(userId: String): UUID {
        val existing = DatabaseFactory.dbQuery {
            MoodAuthorsTable
                .select { MoodAuthorsTable.userId eq userId }
                .singleOrNull()
                ?.get(MoodAuthorsTable.anonymousUuid)
        }
        if (existing != null) return existing

        val uuid = UUID.randomUUID()
        DatabaseFactory.dbQuery {
            MoodAuthorsTable.insert {
                it[MoodAuthorsTable.userId] = userId
                it[anonymousUuid] = uuid
            }
        }
        return uuid
    }

    private suspend fun getPostOrThrow(postId: UUID, userId: String?): MoodPostResponse =
        getPost(postId, userId) ?: throw NotFoundException("帖子不存在或已被屏蔽")

    private suspend fun getPost(postId: UUID, userId: String?): MoodPostResponse? {
        val row = DatabaseFactory.dbQuery {
            MoodPostsTable
                .select { (MoodPostsTable.id eq postId) and (MoodPostsTable.status eq STATUS_NORMAL) }
                .singleOrNull()
        } ?: return null

        val liked = if (userId != null) {
            DatabaseFactory.dbQuery {
                MoodLikesTable.select {
                    (MoodLikesTable.postId eq postId) and (MoodLikesTable.userId eq userId)
                }.count() > 0
            }
        } else false

        return row.toMoodPostResponse(liked, preview = emptyList())
    }

    private suspend fun incrementLikeCount(postId: UUID, delta: Int) {
        val now = nowUtc()
        DatabaseFactory.dbQuery {
            val current = MoodPostsTable
                .slice(MoodPostsTable.likeCount)
                .select { MoodPostsTable.id eq postId }
                .singleOrNull()
                ?.get(MoodPostsTable.likeCount) ?: return@dbQuery

            MoodPostsTable.update({ MoodPostsTable.id eq postId }) {
                it[likeCount] = (current + delta).coerceAtLeast(0)
                it[updatedAt] = now
            }
        }
    }

    private suspend fun incrementCommentCount(postId: UUID, delta: Int) {
        val now = nowUtc()
        DatabaseFactory.dbQuery {
            val current = MoodPostsTable
                .slice(MoodPostsTable.commentCount)
                .select { MoodPostsTable.id eq postId }
                .singleOrNull()
                ?.get(MoodPostsTable.commentCount) ?: return@dbQuery

            MoodPostsTable.update({ MoodPostsTable.id eq postId }) {
                it[commentCount] = (current + delta).coerceAtLeast(0)
                it[updatedAt] = now
            }
        }
    }

    private fun ResultRow.toMoodPostResponse(
        liked: Boolean,
        preview: List<MoodCommentResponse>
    ): MoodPostResponse =
        MoodPostResponse(
            id = this[MoodPostsTable.id].toString(),
            anonymousId = displayName(this[MoodPostsTable.anonymousUuid]),
            content = this[MoodPostsTable.content],
            imageUrl = this[MoodPostsTable.imageUrl],
            likeCount = this[MoodPostsTable.likeCount],
            commentCount = this[MoodPostsTable.commentCount],
            liked = liked,
            createdAt = this[MoodPostsTable.createdAt].toApiInstant(),
            commentsPreview = preview
        )

    private fun ResultRow.toCommentResponse(): MoodCommentResponse =
        MoodCommentResponse(
            id = this[MoodCommentsTable.id].toString(),
            anonymousId = displayName(this[MoodCommentsTable.anonymousUuid]),
            content = this[MoodCommentsTable.content],
            createdAt = this[MoodCommentsTable.createdAt].toApiInstant()
        )

    private suspend fun fetchPreviewComments(postIds: List<UUID>): Map<UUID, List<MoodCommentResponse>> {
        val rows = DatabaseFactory.dbQuery {
            MoodCommentsTable
                .select { MoodCommentsTable.postId.inList(postIds) }
                .orderBy(MoodCommentsTable.createdAt, SortOrder.DESC)
                .toList()
        }

        return rows.groupBy { it[MoodCommentsTable.postId] }
            .mapValues { entry ->
                entry.value
                    .take(commentPreviewLimit)
                    .map { it.toCommentResponse() }
            }
    }

    private fun displayName(uuid: UUID): String =
        "匿名尾${uuid.toString().takeLast(4)}"
}

class NotFoundException(message: String) : RuntimeException(message)

private fun Instant.toUtcLocalDateTime(): LocalDateTime =
    LocalDateTime.ofInstant(this.toJavaInstant(), ZoneOffset.UTC)

private fun LocalDateTime.toApiInstant(): Instant =
    this.toInstant(ZoneOffset.UTC).toKotlinInstant()

private fun nowUtc(): LocalDateTime = Clock.System.now().toUtcLocalDateTime()
