package com.itexico.android_native.core.network.interceptor

import kotlin.test.Test
import kotlin.test.assertEquals

class ApiKeyInterceptorTest {

    @Test
    fun `adds the api key as a query parameter and keeps existing ones`() {
        val request = interceptedRequest(
            interceptor = ApiKeyInterceptor(apiKey = "secret"),
            url = "https://api.themoviedb.org/3/movie/popular?page=2",
        )

        assertEquals("secret", request.url.queryParameter("api_key"))
        assertEquals("2", request.url.queryParameter("page"))
    }
}
