package com.itexico.android_native.core.common.result

/**
 * Outcome of an operation that can fail in an expected way (no connectivity, server errors...).
 *
 * Repositories return this type instead of throwing, so the failure case is part of the contract
 * and the compiler forces every caller to handle it.
 */
sealed interface AppResult<out T> {
    data class Success<out T>(val data: T) : AppResult<T>
    data class Failure(val error: AppError) : AppResult<Nothing>
}

/** Transforms the value of a successful result, leaving failures untouched. */
inline fun <T, R> AppResult<T>.map(transform: (T) -> R): AppResult<R> = when (this) {
    is AppResult.Success -> AppResult.Success(transform(data))
    is AppResult.Failure -> this
}
