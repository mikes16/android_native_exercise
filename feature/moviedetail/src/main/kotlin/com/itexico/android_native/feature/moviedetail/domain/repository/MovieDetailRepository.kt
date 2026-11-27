package com.itexico.android_native.feature.moviedetail.domain.repository

import com.itexico.android_native.core.common.result.AppResult
import com.itexico.android_native.feature.moviedetail.domain.model.MovieDetail

internal interface MovieDetailRepository {
    suspend fun getMovieDetail(movieId: Int): AppResult<MovieDetail>
}
