package com.yanlab.app.data.remote.interceptor

import okhttp3.logging.HttpLoggingInterceptor
import timber.log.Timber

object LoggingInterceptor{
    fun create(): HttpLoggingInterceptor{
        return HttpLoggingInterceptor{message ->
            Timber.tag("OkHttp").d(message)
        }.apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }
}