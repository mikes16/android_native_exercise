package com.itexico.android_native.feature.moviedetail.domain.usecase

import com.itexico.android_native.core.common.result.AppResult
import com.itexico.android_native.feature.moviedetail.domain.model.MovieDetail
import com.itexico.android_native.feature.moviedetail.domain.repository.MovieDetailRepository
import javax.inject.Inject

/** Gets the full details of a movie from its id, the only thing this feature receives. */
internal class GetMovieDetailUseCase @Inject constructor(
    private val repository: MovieDetailRepository,
) {
    suspend operator fun invoke(movieId: Int): AppResult<MovieDetail> =
        repository.getMovieDetail(movieId)
}
