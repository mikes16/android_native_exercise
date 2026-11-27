package com.itexico.android_native.feature.movies.domain.model

/** The two classifications required by the README. */
internal enum class SortOrder {
    /** Most popular movies right now (`/movie/popular`). */
    POPULAR,

    /** Highest rated by the audience (`/movie/top_rated`). */
    TOP_RATED,
}
