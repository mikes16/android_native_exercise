package com.itexico.android_native.feature.moviedetail.data.datasource

import com.itexico.android_native.feature.moviedetail.data.remote.MovieDetailApi
import com.itexico.android_native.feature.moviedetail.data.remote.dto.MovieDetailDto
import javax.inject.Inject

internal class RemoteMovieDetailDataSource @Inject constructor(
    private val api: MovieDetailApi,
) : MovieDetailDataSource {

    override suspend fun getMovieDetail(movieId: Int): MovieDetailDto = api.getMovieDetail(movieId)
}
