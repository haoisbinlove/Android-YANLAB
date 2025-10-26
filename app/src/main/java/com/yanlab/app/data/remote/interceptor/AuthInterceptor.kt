package com.yanlab.app.data.remote.interceptor

import okhttp3.Interceptor
import okhttp3.Response
import timber.log.Timber

class AuthInterceptor : Interceptor{

    private var authToken: String? = null

    fun setAuthToken(token: String?){
        this.authToken = token
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        val requestBuilder = originalRequest.newBuilder()
            .header("Accept", "application/json")
            .header("Content-Type", "application/json")

        authToken?.let { token ->
            requestBuilder.header("Authorization", "Bearer $token")
        }

        val request = requestBuilder.build()
        Timber.d("Request: ${request.method} ${request.url}")

        return chain.proceed(request)
    }

}
