package com.itexico.android_native.core.network

/** Static configuration of the TMDB API, provided by Hilt from the build configuration. */
data class TmdbConfig(
    val apiKey: String,
    val baseUrl: String,
) {
    /**
     * Without a key every request would fail with HTTP 401, so features use their bundled mock
     * data source instead. This keeps the app usable for anyone who clones the repository.
     */
    val hasApiKey: Boolean get() = apiKey.isNotBlank()
}
