package com.itexico.android_native.feature.movies.data.datasource

import com.itexico.android_native.feature.movies.data.remote.MoviesApi
import com.itexico.android_native.feature.movies.data.remote.dto.MoviesPageDto
import com.itexico.android_native.feature.movies.domain.model.SortOrder
import javax.inject.Inject

internal class RemoteMoviesDataSource @Inject constructor(
    private val api: MoviesApi,
) : MoviesDataSource {

    override suspend fun getMovies(sortOrder: SortOrder, page: Int): MoviesPageDto =
        when (sortOrder) {
            SortOrder.POPULAR -> api.getPopularMovies(page)
            SortOrder.TOP_RATED -> api.getTopRatedMovies(page)
        }
}
