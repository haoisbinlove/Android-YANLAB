package com.yanlab.app.service

import android.content.Context
import com.yanlab.app.data.local.YANLABDatabase
import com.yanlab.app.data.local.preferences.PreferencesManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface DataManager {
    suspend fun clearAll(): Result<Unit>
}

@Singleton
class DefaultDataManager @Inject constructor(
    private val database: YANLABDatabase,
    private val preferencesManager: PreferencesManager,
    @ApplicationContext private val context: Context
) : DataManager {

    override suspend fun clearAll(): Result<Unit> = runCatching {
        withContext(Dispatchers.IO) {
            database.clearAllTables()
            preferencesManager.clearAll()
            clearDirectory(context.cacheDir)
            context.filesDir?.let { dir ->
                listOf(
                    dir.resolve("ai_cache"),
                    dir.resolve("tts_cache"),
                    dir.resolve("logs")
                ).forEach { clearDirectory(it) }
            }
        }
    }

    private fun clearDirectory(target: File?) {
        target?.takeIf { it.exists() }?.deleteRecursively()
    }
}
