package com.yanlab.moodwall.routes

import com.yanlab.moodwall.models.plans.CreatePlanRequest
import com.yanlab.moodwall.models.plans.StudySessionRequest
import com.yanlab.moodwall.models.plans.UpdatePlanRequest
import com.yanlab.moodwall.auth.PocketBaseAuth
import com.yanlab.moodwall.plugins.requireUserId
import com.yanlab.moodwall.plugins.requireUuidParam
import com.yanlab.moodwall.repository.StudyPlanRepository
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.call
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.patch
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import java.time.LocalDate
import java.util.UUID

fun Route.registerPlanRoutes(
    repository: StudyPlanRepository,
    pocketBaseAuth: PocketBaseAuth
) {
    route("/plans") {
        post {
            val userId = call.requireUserId(pocketBaseAuth)
            val request = call.receive<CreatePlanRequest>()
            val plan = repository.createPlan(userId, request)
            call.respond(HttpStatusCode.Created, plan)
        }

        patch("{id}") {
            val userId = call.requireUserId(pocketBaseAuth)
            val planId = call.requireUuidParam("id")
            val request = call.receive<UpdatePlanRequest>()
            val updated = repository.updatePlan(userId, planId, request)
            call.respond(updated)
        }

        post("{id}/complete") {
            val userId = call.requireUserId(pocketBaseAuth)
            val planId = call.requireUuidParam("id")
            val updated = repository.completePlan(userId, planId)
            call.respond(updated)
        }

        post("{id}/sessions") {
            val userId = call.requireUserId(pocketBaseAuth)
            val planId = call.requireUuidParam("id")
            val request = call.receive<StudySessionRequest>()
            repository.addSession(userId, planId, request)
            call.respond(HttpStatusCode.Created)
        }

        route("stats") {
            get("daily") {
                val userId = call.requireUserId(pocketBaseAuth)
                val date = call.request.queryParameters["date"]
                    ?.let { LocalDate.parse(it) }
                    ?: todayUtc()
                val stats = repository.dailyStats(userId, date)
                call.respond(stats)
            }

            get("weekly") {
                val userId = call.requireUserId(pocketBaseAuth)
                val start = call.request.queryParameters["start"]
                    ?.let { LocalDate.parse(it) }
                    ?: todayUtc()
                val stats = repository.weeklyStats(userId, start)
                call.respond(stats)
            }
        }
    }
}

private fun todayUtc(): LocalDate =
    Clock.System.now().toLocalDateTime(TimeZone.UTC).date.toJavaLocalDate()

private fun kotlinx.datetime.LocalDate.toJavaLocalDate(): LocalDate =
    LocalDate.of(year, monthNumber, dayOfMonth)
