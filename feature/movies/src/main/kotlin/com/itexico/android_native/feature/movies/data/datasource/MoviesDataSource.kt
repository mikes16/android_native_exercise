package com.itexico.android_native.feature.movies.data.datasource

import com.itexico.android_native.feature.movies.data.remote.dto.MoviesPageDto
import com.itexico.android_native.feature.movies.domain.model.SortOrder

/**
 * Where raw movie pages come from. Two implementations exist: [RemoteMoviesDataSource] (TMDB) and
 * [MockMoviesDataSource] (bundled JSON). Both return the same DTOs, so the repository and the
 * mappers are exercised identically whichever one is active.
 *
 * Implementations may throw; the repository converts exceptions into domain errors.
 */
internal interface MoviesDataSource {
    suspend fun getMovies(sortOrder: SortOrder, page: Int): MoviesPageDto
}
