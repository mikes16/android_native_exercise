package com.itexico.android_native.core.common.result

/**
 * Failures the app knows how to explain to the user. Each one maps to a different message in the
 * UI, so a new case should only be added when the user needs to see something different.
 */
sealed interface AppError {

    /** The server could not be reached: no connectivity, DNS failure or timeout. */
    data object NoConnection : AppError

    /** The API rejected the credentials (HTTP 401), usually an invalid TMDB API key. */
    data object Unauthorized : AppError

    /** The requested resource does not exist (HTTP 404). */
    data object NotFound : AppError

    /** Any other HTTP error returned by the server. */
    data class Server(val httpCode: Int) : AppError

    /** Something unexpected, e.g. a malformed response. The cause is kept for logging. */
    data class Unknown(val cause: Throwable? = null) : AppError
}
