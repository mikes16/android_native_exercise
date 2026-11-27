package com.itexico.android_native.feature.movies.domain.usecase

import com.itexico.android_native.core.common.result.AppResult
import com.itexico.android_native.feature.movies.domain.model.MoviesPage
import com.itexico.android_native.feature.movies.domain.model.SortOrder
import com.itexico.android_native.feature.movies.domain.repository.MoviesRepository
import javax.inject.Inject

/**
 * Gets one page of movies in the requested order. Thin today, but it keeps the ViewModel depending
 * on a single business action instead of on the repository, and gives business rules (filtering,
 * combining sources...) a home that is not the UI.
 */
internal class GetMoviesUseCase @Inject constructor(
    private val repository: MoviesRepository,
) {
    suspend operator fun invoke(sortOrder: SortOrder, page: Int): AppResult<MoviesPage> =
        repository.getMovies(sortOrder, page)
}
