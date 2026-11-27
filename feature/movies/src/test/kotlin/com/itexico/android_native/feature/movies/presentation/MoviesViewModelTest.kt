package com.itexico.android_native.feature.movies.presentation

import com.itexico.android_native.core.common.result.AppError
import com.itexico.android_native.core.common.result.AppResult
import com.itexico.android_native.core.testing.MainDispatcherRule
import com.itexico.android_native.feature.movies.domain.model.SortOrder
import com.itexico.android_native.feature.movies.domain.usecase.GetMoviesUseCase
import com.itexico.android_native.feature.movies.domain.usecase.ObserveSortOrderUseCase
import com.itexico.android_native.feature.movies.domain.usecase.UpdateSortOrderUseCase
import com.itexico.android_native.feature.movies.fake.FakeMoviesRepository
import com.itexico.android_native.feature.movies.fake.FakeSortOrderRepository
import com.itexico.android_native.feature.movies.fake.moviesPage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import org.junit.Rule

class MoviesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val moviesRepository = FakeMoviesRepository()
    private val sortOrderRepository = FakeSortOrderRepository()

    private fun createViewModel() = MoviesViewModel(
        observeSortOrder = ObserveSortOrderUseCase(sortOrderRepository),
        getMovies = GetMoviesUseCase(moviesRepository),
        updateSortOrder = UpdateSortOrderUseCase(sortOrderRepository),
    )

    @Test
    fun `loads the first page of the saved order on start`() {
        moviesRepository.setResult(SortOrder.POPULAR, 1, moviesPage(1, 1, 10, 20))

        val state = createViewModel().uiState.value

        assertEquals(SortOrder.POPULAR, state.sortOrder)
        assertEquals(listOf(10, 20), state.movies.map { it.id })
        assertEquals(LoadStatus.Idle, state.firstPageStatus)
    }

    @Test
    fun `shows a full screen error when the first page fails`() {
        moviesRepository.setResult(SortOrder.POPULAR, 1, AppResult.Failure(AppError.NoConnection))

        val state = createViewModel().uiState.value

        assertEquals(LoadStatus.Failed(AppError.NoConnection), state.firstPageStatus)
        assertEquals(emptyList(), state.movies)
    }

    @Test
    fun `retry loads the first page again`() {
        moviesRepository.setResult(SortOrder.POPULAR, 1, AppResult.Failure(AppError.NoConnection))
        val viewModel = createViewModel()
        moviesRepository.setResult(SortOrder.POPULAR, 1, moviesPage(1, 1, 10))

        viewModel.onRetry()

        assertEquals(listOf(10), viewModel.uiState.value.movies.map { it.id })
        assertEquals(LoadStatus.Idle, viewModel.uiState.value.firstPageStatus)
    }

    @Test
    fun `selecting another order saves it and reloads the grid`() {
        moviesRepository.setResult(SortOrder.POPULAR, 1, moviesPage(1, 1, 10))
        moviesRepository.setResult(SortOrder.TOP_RATED, 1, moviesPage(1, 1, 99))
        val viewModel = createViewModel()

        viewModel.onSortOrderSelected(SortOrder.TOP_RATED)

        val state = viewModel.uiState.value
        assertEquals(SortOrder.TOP_RATED, state.sortOrder)
        assertEquals(listOf(99), state.movies.map { it.id })
    }

    @Test
    fun `selecting the current order does not reload`() {
        moviesRepository.setResult(SortOrder.POPULAR, 1, moviesPage(1, 1, 10))
        val viewModel = createViewModel()

        viewModel.onSortOrderSelected(SortOrder.POPULAR)

        assertEquals(1, moviesRepository.requests.size)
    }

    @Test
    fun `loading more appends the next page without duplicates`() {
        moviesRepository.setResult(SortOrder.POPULAR, 1, moviesPage(1, 2, 1, 2, 3))
        // Movie 3 moved down in the ranking between requests and comes back in page 2.
        moviesRepository.setResult(SortOrder.POPULAR, 2, moviesPage(2, 2, 3, 4, 5))
        val viewModel = createViewModel()

        viewModel.onLoadMore()

        assertEquals(listOf(1, 2, 3, 4, 5), viewModel.uiState.value.movies.map { it.id })
        assertEquals(LoadStatus.Idle, viewModel.uiState.value.nextPageStatus)
    }

    @Test
    fun `does not request more pages after the last one`() {
        moviesRepository.setResult(SortOrder.POPULAR, 1, moviesPage(1, 1, 1, 2))
        val viewModel = createViewModel()

        viewModel.onLoadMore()

        assertEquals(listOf(SortOrder.POPULAR to 1), moviesRepository.requests)
    }

    @Test
    fun `a failed next page is shown and only retried on demand`() {
        moviesRepository.setResult(SortOrder.POPULAR, 1, moviesPage(1, 2, 1))
        moviesRepository.setResult(SortOrder.POPULAR, 2, AppResult.Failure(AppError.Server(500)))
        val viewModel = createViewModel()

        viewModel.onLoadMore()
        viewModel.onLoadMore() // e.g. the user keeps scrolling at the end of the grid

        assertEquals(LoadStatus.Failed(AppError.Server(500)), viewModel.uiState.value.nextPageStatus)
        assertEquals(2, moviesRepository.requests.size)

        moviesRepository.setResult(SortOrder.POPULAR, 2, moviesPage(2, 2, 2))
        viewModel.onRetryNextPage()

        assertEquals(listOf(1, 2), viewModel.uiState.value.movies.map { it.id })
        assertEquals(LoadStatus.Idle, viewModel.uiState.value.nextPageStatus)
    }

    @Test
    fun `a failed refresh keeps the movies on screen and reports the error once`() {
        moviesRepository.setResult(SortOrder.POPULAR, 1, moviesPage(1, 1, 10))
        val viewModel = createViewModel()
        moviesRepository.setResult(SortOrder.POPULAR, 1, AppResult.Failure(AppError.NoConnection))

        viewModel.onRefresh()

        val state = viewModel.uiState.value
        assertEquals(listOf(10), state.movies.map { it.id })
        assertEquals(AppError.NoConnection, state.refreshError)
        assertFalse(state.isRefreshing)

        viewModel.onRefreshErrorShown()

        assertNull(viewModel.uiState.value.refreshError)
    }
}
