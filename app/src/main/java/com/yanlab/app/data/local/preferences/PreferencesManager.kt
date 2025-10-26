package com.yanlab.app.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

// 用户偏好设置管理类 - 管理简单、持久化的键值对数据
// 通过 Kotlin 的属性委托 by 创建了一个 DataStore 实例，应用单例模式，实现多次调用只返回同一实例
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "yanlab_preferences")

@Singleton
class PreferencesManager @Inject constructor(
    // 自动注入应用级别的 Context
    @ApplicationContext private val context: Context
) {

    private val dataStore = context.dataStore

    // 类型安全的 Keys
    companion object {
        val KEY_USER_ID = stringPreferencesKey("user_id")
        val KEY_AUTH_TOKEN = stringPreferencesKey("auth_token")
        val KEY_THEME_MODE = stringPreferencesKey("theme_mode") // "pink", "yellow", "blue"
        val KEY_DARK_MODE = booleanPreferencesKey("dark_mode")
        val KEY_FIRST_LAUNCH = booleanPreferencesKey("first_launch")
    }

    // User ID，底层 DataStore 文件内容发生变化时，会自动发射出最新的数据（响应式）
    val userId: Flow<String?> = dataStore.data.map { it[KEY_USER_ID] }

    suspend fun setUserId(userId: String) {
        dataStore.edit { it[KEY_USER_ID] = userId }
    }

    // Auth Token
    val authToken: Flow<String?> = dataStore.data.map { it[KEY_AUTH_TOKEN] }

    // suspend fun 挂起函数，all 对 DataStore 的写入操作都必须在协程中执行
    suspend fun setAuthToken(token: String) {
        dataStore.edit { it[KEY_AUTH_TOKEN] = token }
    }

    suspend fun clearAuthToken() {
        dataStore.edit { it.remove(KEY_AUTH_TOKEN) }
    }

    // Theme Mode
    val themeMode: Flow<String> = dataStore.data.map { it[KEY_THEME_MODE] ?: "pink" }

    suspend fun setThemeMode(mode: String) {
        dataStore.edit { it[KEY_THEME_MODE] = mode }
    }

    // Dark Mode
    val darkMode: Flow<Boolean> = dataStore.data.map { it[KEY_DARK_MODE] ?: false }

    suspend fun setDarkMode(enabled: Boolean) {
        dataStore.edit { it[KEY_DARK_MODE] = enabled }
    }

    // First Launch
    val isFirstLaunch: Flow<Boolean> = dataStore.data.map { it[KEY_FIRST_LAUNCH] ?: true }

    suspend fun setFirstLaunchCompleted() {
        dataStore.edit { it[KEY_FIRST_LAUNCH] = false }
    }

    // Clear All
    suspend fun clearAll() {
        dataStore.edit { it.clear() }
    }
}