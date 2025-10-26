package com.yanlab.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.yanlab.app.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow     // 用于响应式数据流（实时更新）

@Dao
interface UserDao {
    // 获取用户数据，返回的 Flow 对象是可观察的数据库流（用户数据发生变化时，Flow会自动发出新值，实时刷新UI）
    @Query("SELECT * FROM users WHERE id = :userId")
    fun getUserById(userId: String): Flow<UserEntity?>

    // 获取当前用户，同样支持实时更新
    @Query("SELECT * FROM users LIMIT 1")
    fun getCurrentUser(): Flow<UserEntity?>

    // 插入新的用户数据 UserEntity 到数据库，主键冲突则新换旧，suspend关键字表示此函数运行在协程中（异步）
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    // 更新已有用户数据
    @Update
    suspend fun updateUser(user: UserEntity)

    // 删除指定用户数据，一般用于退出登录时清空本地用户缓存
    @Query("DELETE FROM users WHERE id = :userId")
    suspend fun deleteUser(userId: String)
}