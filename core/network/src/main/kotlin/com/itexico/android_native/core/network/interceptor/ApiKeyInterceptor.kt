package com.itexico.android_native.core.network.interceptor

import okhttp3.Interceptor
import okhttp3.Response

/**
 * Appends the TMDB key as the `api_key` query parameter, as the API expects, so individual
 * Retrofit services don't need to declare it on every endpoint.
 */
internal class ApiKeyInterceptor(private val apiKey: String) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val url = request.url.newBuilder()
            .addQueryParameter("api_key", apiKey)
            .build()
        return chain.proceed(request.newBuilder().url(url).build())
    }
}
