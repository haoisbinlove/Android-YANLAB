package com.yanlab.app.domain.settings.model

data class UserProfile(
    val userId: String,
    val nickname: String,
    val signature: String,
    val avatarUrl: String? = null
)
