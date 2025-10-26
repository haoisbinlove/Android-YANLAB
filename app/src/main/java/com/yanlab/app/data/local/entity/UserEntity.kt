package com.yanlab.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import org.w3c.dom.Attr
import java.security.Signature
// 用户实体 —— 存储用户的基础身份信息、认证凭据、展示信息等信息
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val id: String,         // 唯一用户id，主键
    val nickname: String,   // 用户昵称
    val avatarUrl: String?, // 用户头像图片的网络资源地址
    val email: String?,     // 用户邮箱
    var school: String?,    // 学校
    val grade: String?,     // 年级
    val major: String?,     // 主修课程
    val signature: String?, // 数字签名（私钥签发）
    val createAt: Long,     // 创建时间
    val updateAt: Long      // 更新时间
)
