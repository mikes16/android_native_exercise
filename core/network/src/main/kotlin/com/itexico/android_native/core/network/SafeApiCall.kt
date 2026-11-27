package com.itexico.android_native.core.network

import com.itexico.android_native.core.common.result.AppError
import com.itexico.android_native.core.common.result.AppResult
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import retrofit2.HttpException

/**
 * Runs a remote call and turns expected failures into an [AppError], so Retrofit and OkHttp
 * exceptions never leak out of the data layer.
 */
suspend fun <T> safeApiCall(call: suspend () -> T): AppResult<T> =
    try {
        AppResult.Success(call())
    } catch (e: CancellationException) {
        // Cancellation is how coroutines stop work (e.g. the screen was closed); never swallow it.
        throw e
    } catch (e: Exception) {
        AppResult.Failure(e.toAppError())
    }

internal fun Throwable.toAppError(): AppError = when (this) {
    is HttpException -> when (code()) {
        401 -> AppError.Unauthorized
        404 -> AppError.NotFound
        else -> AppError.Server(code())
    }
    // Covers no connectivity, unknown host and timeouts (SocketTimeoutException is an IOException).
    is IOException -> AppError.NoConnection
    else -> AppError.Unknown(this)
}
