package com.itexico.android_native.feature.movies.presentation

import com.itexico.android_native.core.common.result.AppError
import com.itexico.android_native.feature.movies.domain.model.Movie
import com.itexico.android_native.feature.movies.domain.model.SortOrder

/**
 * Everything the movies screen renders. A single immutable object exposed through a StateFlow
 * (unidirectional data flow): the UI never mutates it, it sends events to the ViewModel instead.
 */
internal data class MoviesUiState(
    val sortOrder: SortOrder = SortOrder.POPULAR,
    val movies: List<Movie> = emptyList(),
    /** Status of the first page; drives the full screen loading and error views. */
    val firstPageStatus: LoadStatus = LoadStatus.Loading,
    /** Status of the following pages; shown as a footer at the end of the grid. */
    val nextPageStatus: LoadStatus = LoadStatus.Idle,
    /** True while a pull-to-refresh is in progress. */
    val isRefreshing: Boolean = false,
    /** Error of a failed refresh while content is on screen; shown once in a snackbar. */
    val refreshError: AppError? = null,
)

internal sealed interface LoadStatus {
    data object Idle : LoadStatus
    data object Loading : LoadStatus
    data class Failed(val error: AppError) : LoadStatus
}
