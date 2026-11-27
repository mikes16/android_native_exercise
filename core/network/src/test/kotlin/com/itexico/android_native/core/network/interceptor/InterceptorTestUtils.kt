package com.itexico.android_native.core.network.interceptor

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

/**
 * Runs [interceptor] on a request to [url] and returns the request it forwarded. The last
 * interceptor answers locally, so no network is involved.
 */
internal fun interceptedRequest(interceptor: Interceptor, url: String): Request {
    var forwarded: Request? = null
    val client = OkHttpClient.Builder()
        .addInterceptor(interceptor)
        .addInterceptor { chain ->
            forwarded = chain.request()
            Response.Builder()
                .request(chain.request())
                .protocol(Protocol.HTTP_1_1)
                .code(200)
                .message("OK")
                .body("{}".toResponseBody())
                .build()
        }
        .build()
    client.newCall(Request.Builder().url(url).build()).execute().close()
    return checkNotNull(forwarded)
}
