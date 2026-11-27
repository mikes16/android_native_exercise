package com.itexico.android_native.feature.movies.domain.model

/** One page of results. The API is paginated, so the grid loads more pages while scrolling. */
internal data class MoviesPage(
    val movies: List<Movie>,
    val page: Int,
    val totalPages: Int,
) {
    val hasNextPage: Boolean get() = page < totalPages
}
