package com.itexico.android_native.feature.movies.domain.repository

import com.itexico.android_native.core.common.result.AppResult
import com.itexico.android_native.feature.movies.domain.model.MoviesPage
import com.itexico.android_native.feature.movies.domain.model.SortOrder

/**
 * Source of movies for the grid. The domain only knows this contract; whether data comes from TMDB
 * or from bundled mocks is decided in the data layer.
 */
internal interface MoviesRepository {
    suspend fun getMovies(sortOrder: SortOrder, page: Int): AppResult<MoviesPage>
}
