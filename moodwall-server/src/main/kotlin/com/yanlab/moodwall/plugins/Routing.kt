package com.yanlab.moodwall.plugins

import com.yanlab.moodwall.models.CommentRequest
import com.yanlab.moodwall.models.CreateMoodRequest
import com.yanlab.moodwall.auth.PocketBaseAuth
import com.yanlab.moodwall.repository.MoodWallRepository
import com.yanlab.moodwall.repository.StudyPlanRepository
import com.yanlab.moodwall.routes.registerPlanRoutes
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.call
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import kotlinx.datetime.Instant

fun Application.configureRouting(
    moodRepository: MoodWallRepository,
    studyPlanRepository: StudyPlanRepository,
    pocketBaseAuth: PocketBaseAuth
) {
    routing {
        get("/health") {
            call.respond(mapOf("status" to "ok"))
        }

        route("/moods") {
            get {
                val userId = call.optionalUserId(pocketBaseAuth)
                val limit = call.request.queryParameters["limit"]?.toIntOrNull() ?: 20
                val cursor = call.request.queryParameters["cursor"]?.let { Instant.parse(it) }
                val feed = moodRepository.feed(userId, limit, cursor)
                call.respond(feed)
            }

            post {
                val userId = call.requireUserId(pocketBaseAuth)
                val request = call.receive<CreateMoodRequest>()
                val created = moodRepository.createPost(userId, request)
                call.respond(HttpStatusCode.Created, created)
            }

            route("{id}") {
                post("like") {
                    val userId = call.requireUserId(pocketBaseAuth)
                    val postId = call.requireUuidParam("id")
                    val updated = moodRepository.likePost(userId, postId)
                    call.respond(updated)
                }

                delete("like") {
                    val userId = call.requireUserId(pocketBaseAuth)
                    val postId = call.requireUuidParam("id")
                    val updated = moodRepository.unlikePost(userId, postId)
                    call.respond(updated)
                }

                get("comments") {
                    val postId = call.requireUuidParam("id")
                    val limit = call.request.queryParameters["limit"]?.toIntOrNull()
                    val cursor = call.request.queryParameters["cursor"]?.let { Instant.parse(it) }
                    val comments = moodRepository.listComments(postId, limit, cursor)
                    call.respond(comments)
                }

                post("comments") {
                    val userId = call.requireUserId(pocketBaseAuth)
                    val postId = call.requireUuidParam("id")
                    val request = call.receive<CommentRequest>()
                    val comment = moodRepository.addComment(userId, postId, request)
                    call.respond(HttpStatusCode.Created, comment)
                }
            }
        }

        registerPlanRoutes(
            repository = studyPlanRepository,
            pocketBaseAuth = pocketBaseAuth
        )
    }
}
