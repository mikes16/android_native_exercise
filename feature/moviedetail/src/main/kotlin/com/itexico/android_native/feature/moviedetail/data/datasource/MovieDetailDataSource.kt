package com.itexico.android_native.feature.moviedetail.data.datasource

import com.itexico.android_native.feature.moviedetail.data.remote.dto.MovieDetailDto

/**
 * Where raw movie details come from: [RemoteMovieDetailDataSource] (TMDB) or
 * [MockMovieDetailDataSource] (bundled JSON). Implementations may throw; the repository converts
 * exceptions into domain errors.
 */
internal interface MovieDetailDataSource {
    suspend fun getMovieDetail(movieId: Int): MovieDetailDto
}
