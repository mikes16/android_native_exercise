package com.itexico.android_native.core.network

import com.itexico.android_native.core.common.result.AppError
import com.itexico.android_native.core.common.result.AppResult
import java.io.IOException
import java.net.SocketTimeoutException
import kotlin.coroutines.cancellation.CancellationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response

class SafeApiCallTest {

    @Test
    fun `returns the value when the call succeeds`() = runTest {
        val result = safeApiCall { "movies" }

        assertEquals(AppResult.Success("movies"), result)
    }

    @Test
    fun `maps connectivity problems to NoConnection`() = runTest {
        assertEquals(AppResult.Failure(AppError.NoConnection), safeApiCall { throw IOException() })
        assertEquals(
            AppResult.Failure(AppError.NoConnection),
            safeApiCall { throw SocketTimeoutException() },
        )
    }

    @Test
    fun `maps HTTP 401 to Unauthorized`() = runTest {
        assertEquals(AppResult.Failure(AppError.Unauthorized), safeApiCall { throw httpError(401) })
    }

    @Test
    fun `maps HTTP 404 to NotFound`() = runTest {
        assertEquals(AppResult.Failure(AppError.NotFound), safeApiCall { throw httpError(404) })
    }

    @Test
    fun `maps other HTTP errors to Server keeping the code`() = runTest {
        assertEquals(AppResult.Failure(AppError.Server(503)), safeApiCall { throw httpError(503) })
    }

    @Test
    fun `maps unexpected exceptions to Unknown keeping the cause`() = runTest {
        val cause = SerializationException("malformed")

        val result = safeApiCall { throw cause }

        val failure = assertIs<AppResult.Failure>(result)
        assertEquals(AppError.Unknown(cause), failure.error)
    }

    @Test
    fun `rethrows cancellation so coroutines can stop`() = runTest {
        assertFailsWith<CancellationException> {
            safeApiCall { throw CancellationException("screen closed") }
        }
    }

    private fun httpError(code: Int) = HttpException(Response.error<Unit>(code, "".toResponseBody()))
}
