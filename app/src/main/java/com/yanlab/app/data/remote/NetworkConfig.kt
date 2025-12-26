package com.yanlab.app.data.remote

import com.yanlab.app.BuildConfig

object NetworkConfig{
    // 默认使用 BuildConfig 中的 AUTH_BASE_URL（调试期可通过 gradle.properties 覆盖）
    const val CONNECT_TIMEOUT = 30L
    const val READ_TIMEOUT = 30L
    const val WRITE_TIMEOUT = 30L

    val BASE_URL: String
        get() = BuildConfig.AUTH_BASE_URL

    val MOOD_BASE_URL: String
        get() = BuildConfig.MOOD_BASE_URL
}
