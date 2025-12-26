package com.yanlab.moodwall

import com.yanlab.moodwall.config.AppSettings
import com.yanlab.moodwall.config.AppSettingsProvider
import com.yanlab.moodwall.database.DatabaseFactory
import com.yanlab.moodwall.auth.PocketBaseAuth
import com.yanlab.moodwall.plugins.configureHttp
import com.yanlab.moodwall.plugins.configureMonitoring
import com.yanlab.moodwall.plugins.configureRouting
import com.yanlab.moodwall.plugins.configureSerialization
import com.yanlab.moodwall.repository.MoodWallRepository
import com.yanlab.moodwall.repository.StudyPlanRepository
import io.ktor.server.application.Application
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty

fun main() {
    val settings = AppSettingsProvider.load()
    DatabaseFactory.init(settings.database)

    embeddedServer(
        Netty,
        port = settings.port,
        module = {
            moodWallModule(settings)
        }
    ).start(wait = true)
}

fun Application.moodWallModule(settings: AppSettings) {
    val moodRepository = MoodWallRepository(settings.featureFlags)
    val planRepository = StudyPlanRepository()
    val pbAuth = PocketBaseAuth(settings.pocketBaseUrl)
    configureMonitoring()
    configureSerialization()
    configureHttp(settings)
    configureRouting(
        moodRepository = moodRepository,
        studyPlanRepository = planRepository,
        pocketBaseAuth = pbAuth
    )
}
