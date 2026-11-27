package com.itexico.android_native.feature.movies.fake

import com.itexico.android_native.core.common.result.AppError
import com.itexico.android_native.core.common.result.AppResult
import com.itexico.android_native.feature.movies.domain.model.Movie
import com.itexico.android_native.feature.movies.domain.model.MoviesPage
import com.itexico.android_native.feature.movies.domain.model.SortOrder
import com.itexico.android_native.feature.movies.domain.repository.MoviesRepository

/** In-memory repository: tests decide the answer for each (sort order, page) and read the calls. */
internal class FakeMoviesRepository : MoviesRepository {

    val requests = mutableListOf<Pair<SortOrder, Int>>()
    private val results = mutableMapOf<Pair<SortOrder, Int>, AppResult<MoviesPage>>()

    fun setResult(sortOrder: SortOrder, page: Int, result: AppResult<MoviesPage>) {
        results[sortOrder to page] = result
    }

    override suspend fun getMovies(sortOrder: SortOrder, page: Int): AppResult<MoviesPage> {
        requests += sortOrder to page
        return results[sortOrder to page] ?: AppResult.Failure(AppError.NotFound)
    }
}

internal fun movie(id: Int) = Movie(id = id, title = "Movie $id", posterUrl = null, voteAverage = 7.0)

internal fun moviesPage(page: Int, totalPages: Int, vararg ids: Int) = AppResult.Success(
    MoviesPage(movies = ids.map(::movie), page = page, totalPages = totalPages),
)
