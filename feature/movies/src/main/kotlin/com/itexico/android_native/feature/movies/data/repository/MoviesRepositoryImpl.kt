package com.itexico.android_native.feature.movies.data.repository

import com.itexico.android_native.core.common.result.AppResult
import com.itexico.android_native.core.common.result.map
import com.itexico.android_native.core.network.image.TmdbImageUrls
import com.itexico.android_native.core.network.safeApiCall
import com.itexico.android_native.feature.movies.data.datasource.MoviesDataSource
import com.itexico.android_native.feature.movies.data.mapper.toDomain
import com.itexico.android_native.feature.movies.domain.model.MoviesPage
import com.itexico.android_native.feature.movies.domain.model.SortOrder
import com.itexico.android_native.feature.movies.domain.repository.MoviesRepository
import javax.inject.Inject

/** Fetches pages from the active data source and maps DTOs and exceptions into domain types. */
internal class MoviesRepositoryImpl @Inject constructor(
    private val dataSource: MoviesDataSource,
    private val imageUrls: TmdbImageUrls,
) : MoviesRepository {

    override suspend fun getMovies(sortOrder: SortOrder, page: Int): AppResult<MoviesPage> =
        safeApiCall { dataSource.getMovies(sortOrder, page) }.map { it.toDomain(imageUrls) }
}
