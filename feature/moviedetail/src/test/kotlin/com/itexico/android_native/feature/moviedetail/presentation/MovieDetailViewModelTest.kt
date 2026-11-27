package com.itexico.android_native.feature.moviedetail.presentation

import com.itexico.android_native.core.common.result.AppError
import com.itexico.android_native.core.common.result.AppResult
import com.itexico.android_native.core.testing.MainDispatcherRule
import com.itexico.android_native.feature.moviedetail.domain.model.MovieDetail
import com.itexico.android_native.feature.moviedetail.domain.repository.MovieDetailRepository
import com.itexico.android_native.feature.moviedetail.domain.usecase.GetMovieDetailUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.CompletableDeferred
import org.junit.Rule

class MovieDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val movie = MovieDetail(
        id = 7,
        title = "Up",
        originalTitle = "Up",
        overview = "Balloons.",
        posterUrl = null,
        backdropUrl = null,
        releaseDate = null,
        voteAverage = 7.9,
        voteCount = 100,
        runtimeMinutes = 96,
        genres = emptyList(),
    )

    private class FakeMovieDetailRepository(
        var result: AppResult<MovieDetail>,
    ) : MovieDetailRepository {
        val requestedIds = mutableListOf<Int>()
        var gate: CompletableDeferred<Unit>? = null

        override suspend fun getMovieDetail(movieId: Int): AppResult<MovieDetail> {
            requestedIds += movieId
            gate?.await()
            return result
        }
    }

    private fun createViewModel(repository: MovieDetailRepository) = MovieDetailViewModel(
        movieId = 7,
        getMovieDetail = GetMovieDetailUseCase(repository),
    )

    @Test
    fun `shows loading until the detail arrives`() {
        val gate = CompletableDeferred<Unit>()
        val repository = FakeMovieDetailRepository(AppResult.Success(movie)).apply { this.gate = gate }

        val viewModel = createViewModel(repository)

        assertEquals(MovieDetailUiState.Loading, viewModel.uiState.value)

        gate.complete(Unit)

        assertEquals(MovieDetailUiState.Success(movie), viewModel.uiState.value)
    }

    @Test
    fun `loads the detail of the movie it was created for`() {
        val repository = FakeMovieDetailRepository(AppResult.Success(movie))

        val viewModel = createViewModel(repository)

        assertEquals(listOf(7), repository.requestedIds)
        assertEquals(MovieDetailUiState.Success(movie), viewModel.uiState.value)
    }

    @Test
    fun `shows the error and recovers on retry`() {
        val repository = FakeMovieDetailRepository(AppResult.Failure(AppError.NoConnection))
        val viewModel = createViewModel(repository)

        assertEquals(MovieDetailUiState.Error(AppError.NoConnection), viewModel.uiState.value)

        repository.result = AppResult.Success(movie)
        viewModel.onRetry()

        assertEquals(MovieDetailUiState.Success(movie), viewModel.uiState.value)
    }
}
