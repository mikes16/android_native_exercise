package com.itexico.android_native.feature.movies.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.itexico.android_native.core.common.result.AppResult
import com.itexico.android_native.feature.movies.domain.model.SortOrder
import com.itexico.android_native.feature.movies.domain.usecase.GetMoviesUseCase
import com.itexico.android_native.feature.movies.domain.usecase.ObserveSortOrderUseCase
import com.itexico.android_native.feature.movies.domain.usecase.UpdateSortOrderUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Loads the movie grid page by page and reacts to sort order changes.
 *
 * The persisted sort order is the single source of truth: selecting an order only saves it, and
 * the observer below reloads the grid. This way the order is restored after process death too.
 */
@HiltViewModel
internal class MoviesViewModel @Inject constructor(
    observeSortOrder: ObserveSortOrderUseCase,
    private val getMovies: GetMoviesUseCase,
    private val updateSortOrder: UpdateSortOrderUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MoviesUiState())
    val uiState: StateFlow<MoviesUiState> = _uiState.asStateFlow()

    /** The request in flight, cancelled when a newer one makes it obsolete. */
    private var loadJob: Job? = null
    private var lastLoadedPage = 0
    private var hasNextPage = false

    init {
        observeSortOrder()
            .onEach { sortOrder ->
                _uiState.value = MoviesUiState(sortOrder = sortOrder)
                loadFirstPage(isRefresh = false)
            }
            .launchIn(viewModelScope)
    }

    fun onSortOrderSelected(sortOrder: SortOrder) {
        if (sortOrder == _uiState.value.sortOrder) return
        viewModelScope.launch { updateSortOrder(sortOrder) }
    }

    fun onRetry() = loadFirstPage(isRefresh = false)

    fun onRefresh() = loadFirstPage(isRefresh = true)

    /** Called by the grid when the user scrolls close to the end. */
    fun onLoadMore() {
        val state = _uiState.value
        val busy = loadJob?.isActive == true
        // A failed page is not retried automatically, otherwise scrolling would spam requests.
        if (busy || !hasNextPage || state.movies.isEmpty() || state.nextPageStatus != LoadStatus.Idle) {
            return
        }
        loadNextPage()
    }

    fun onRetryNextPage() {
        _uiState.update { it.copy(nextPageStatus = LoadStatus.Idle) }
        onLoadMore()
    }

    fun onRefreshErrorShown() {
        _uiState.update { it.copy(refreshError = null) }
    }

    private fun loadFirstPage(isRefresh: Boolean) {
        loadJob?.cancel()
        _uiState.update { state ->
            if (isRefresh) {
                state.copy(isRefreshing = true, refreshError = null)
            } else {
                state.copy(firstPageStatus = LoadStatus.Loading, nextPageStatus = LoadStatus.Idle)
            }
        }
        loadJob = viewModelScope.launch {
            when (val result = getMovies(_uiState.value.sortOrder, page = FIRST_PAGE)) {
                is AppResult.Success -> {
                    lastLoadedPage = result.data.page
                    hasNextPage = result.data.hasNextPage
                    _uiState.update {
                        it.copy(
                            movies = result.data.movies.distinctBy { movie -> movie.id },
                            firstPageStatus = LoadStatus.Idle,
                            nextPageStatus = LoadStatus.Idle,
                            isRefreshing = false,
                        )
                    }
                }
                is AppResult.Failure -> _uiState.update { state ->
                    if (isRefresh && state.movies.isNotEmpty()) {
                        // Keep what the user is looking at and just report the problem.
                        state.copy(isRefreshing = false, refreshError = result.error)
                    } else {
                        state.copy(
                            movies = emptyList(),
                            firstPageStatus = LoadStatus.Failed(result.error),
                            isRefreshing = false,
                        )
                    }
                }
            }
        }
    }

    private fun loadNextPage() {
        _uiState.update { it.copy(nextPageStatus = LoadStatus.Loading) }
        loadJob = viewModelScope.launch {
            when (val result = getMovies(_uiState.value.sortOrder, page = lastLoadedPage + 1)) {
                is AppResult.Success -> {
                    lastLoadedPage = result.data.page
                    hasNextPage = result.data.hasNextPage
                    _uiState.update {
                        it.copy(
                            // Rankings change between requests, so a movie can come back in the
                            // next page; duplicates would also break the grid's stable keys.
                            movies = (it.movies + result.data.movies).distinctBy { movie -> movie.id },
                            nextPageStatus = LoadStatus.Idle,
                        )
                    }
                }
                is AppResult.Failure -> _uiState.update {
                    it.copy(nextPageStatus = LoadStatus.Failed(result.error))
                }
            }
        }
    }

    private companion object {
        const val FIRST_PAGE = 1
    }
}
