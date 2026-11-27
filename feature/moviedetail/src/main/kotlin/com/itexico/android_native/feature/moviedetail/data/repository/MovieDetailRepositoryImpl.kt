package com.itexico.android_native.feature.moviedetail.data.repository

import com.itexico.android_native.core.common.result.AppResult
import com.itexico.android_native.core.common.result.map
import com.itexico.android_native.core.network.image.TmdbImageUrls
import com.itexico.android_native.core.network.safeApiCall
import com.itexico.android_native.feature.moviedetail.data.datasource.MovieDetailDataSource
import com.itexico.android_native.feature.moviedetail.data.mapper.toDomain
import com.itexico.android_native.feature.moviedetail.domain.model.MovieDetail
import com.itexico.android_native.feature.moviedetail.domain.repository.MovieDetailRepository
import javax.inject.Inject

internal class MovieDetailRepositoryImpl @Inject constructor(
    private val dataSource: MovieDetailDataSource,
    private val imageUrls: TmdbImageUrls,
) : MovieDetailRepository {

    override suspend fun getMovieDetail(movieId: Int): AppResult<MovieDetail> =
        safeApiCall { dataSource.getMovieDetail(movieId) }.map { it.toDomain(imageUrls) }
}
