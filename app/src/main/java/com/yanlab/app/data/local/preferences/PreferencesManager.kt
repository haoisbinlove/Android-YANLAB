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
        val KEY_AUTH_TOKEN_SAVED_AT = longPreferencesKey("auth_token_saved_at")
        val KEY_PROFILE_NICKNAME = stringPreferencesKey("profile_nickname")
        val KEY_PROFILE_SIGNATURE = stringPreferencesKey("profile_signature")
        val KEY_PROFILE_AVATAR = stringPreferencesKey("profile_avatar")
        val KEY_THEME_MODE = stringPreferencesKey("theme_mode") // "pink", "yellow", "blue"
        val KEY_DARK_MODE = booleanPreferencesKey("dark_mode")
        val KEY_FIRST_LAUNCH = booleanPreferencesKey("first_launch")
        val KEY_ENTERTAINMENT_FAVORITE_TRACKS = stringSetPreferencesKey("entertainment_favorite_tracks")
        val KEY_ENTERTAINMENT_SELECTED_WALLPAPER = stringPreferencesKey("entertainment_selected_wallpaper")
        val KEY_ENTERTAINMENT_SELECTED_WALLPAPER_RES = intPreferencesKey("entertainment_selected_wallpaper_res")
    }

    // User ID，底层 DataStore 文件内容发生变化时，会自动发射出最新的数据（响应式）
    val userId: Flow<String?> = dataStore.data.map { it[KEY_USER_ID] }

    suspend fun setUserId(userId: String) {
        dataStore.edit { it[KEY_USER_ID] = userId }
    }

    // Auth Token
    val authToken: Flow<String?> = dataStore.data.map { it[KEY_AUTH_TOKEN] }
    val authTokenSavedAt: Flow<Long> = dataStore.data.map { it[KEY_AUTH_TOKEN_SAVED_AT] ?: 0L }

    // suspend fun 挂起函数，all 对 DataStore 的写入操作都必须在协程中执行
    suspend fun setAuthToken(token: String) {
        dataStore.edit { it[KEY_AUTH_TOKEN] = token }
    }

    suspend fun setAuthTokenSavedAt(timestampMillis: Long) {
        dataStore.edit { it[KEY_AUTH_TOKEN_SAVED_AT] = timestampMillis }
    }

    suspend fun clearAuthToken() {
        dataStore.edit {
            it.remove(KEY_AUTH_TOKEN)
            it.remove(KEY_AUTH_TOKEN_SAVED_AT)
        }
    }
    suspend fun clearUserId() {
        dataStore.edit { it.remove(KEY_USER_ID) }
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

    // Entertainment - 收藏曲目
    val entertainmentFavoriteTracks: Flow<Set<String>> =
        dataStore.data.map { it[KEY_ENTERTAINMENT_FAVORITE_TRACKS] ?: emptySet() }

    suspend fun updateFavoriteTracks(transform: (Set<String>) -> Set<String>): Set<String> {
        var updated = emptySet<String>()
        dataStore.edit { prefs ->
            val current = prefs[KEY_ENTERTAINMENT_FAVORITE_TRACKS] ?: emptySet()
            updated = transform(current)
            if (updated.isEmpty()) {
                prefs.remove(KEY_ENTERTAINMENT_FAVORITE_TRACKS)
            } else {
                prefs[KEY_ENTERTAINMENT_FAVORITE_TRACKS] = updated
            }
        }
        return updated
    }

    // Entertainment - 壁纸设置
    val entertainmentSelectedWallpaperId: Flow<String?> =
        dataStore.data.map { it[KEY_ENTERTAINMENT_SELECTED_WALLPAPER] }

    val entertainmentSelectedWallpaperResId: Flow<Int?> =
        dataStore.data.map { it[KEY_ENTERTAINMENT_SELECTED_WALLPAPER_RES] }

    suspend fun setSelectedWallpaperId(wallpaperId: String) {
        dataStore.edit { it[KEY_ENTERTAINMENT_SELECTED_WALLPAPER] = wallpaperId }
    }

    suspend fun setSelectedWallpaperResId(resId: Int?) {
        dataStore.edit { prefs ->
            if (resId == null || resId == 0) {
                prefs.remove(KEY_ENTERTAINMENT_SELECTED_WALLPAPER_RES)
            } else {
                prefs[KEY_ENTERTAINMENT_SELECTED_WALLPAPER_RES] = resId
            }
        }
    }

    // Profile nickname/signature/avatar
    val profileNickname: Flow<String?> = dataStore.data.map { it[KEY_PROFILE_NICKNAME] }

    val profileSignature: Flow<String?> = dataStore.data.map { it[KEY_PROFILE_SIGNATURE] }

    val profileAvatar: Flow<String?> = dataStore.data.map { it[KEY_PROFILE_AVATAR] }

    suspend fun setProfileNickname(nickname: String) {
        dataStore.edit { prefs -> prefs[KEY_PROFILE_NICKNAME] = nickname }
    }

    suspend fun setProfileSignature(signature: String) {
        dataStore.edit { prefs -> prefs[KEY_PROFILE_SIGNATURE] = signature }
    }

    suspend fun setProfileAvatar(avatar: String?) {
        dataStore.edit { prefs ->
            if (avatar.isNullOrBlank()) {
                prefs.remove(KEY_PROFILE_AVATAR)
            } else {
                prefs[KEY_PROFILE_AVATAR] = avatar
            }
        }
    }
    suspend fun clearProfileInfo() {
        dataStore.edit { prefs ->
            prefs.remove(KEY_PROFILE_NICKNAME)
            prefs.remove(KEY_PROFILE_SIGNATURE)
            prefs.remove(KEY_PROFILE_AVATAR)
        }
    }

    // Clear All
    suspend fun clearAll() {
        dataStore.edit { it.clear() }
    }
}
