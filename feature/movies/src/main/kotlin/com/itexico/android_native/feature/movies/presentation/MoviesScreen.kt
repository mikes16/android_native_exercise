package com.itexico.android_native.feature.movies.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.itexico.android_native.core.designsystem.component.EmptyState
import com.itexico.android_native.core.designsystem.component.ErrorState
import com.itexico.android_native.core.designsystem.component.LoadingState
import com.itexico.android_native.core.designsystem.component.messageRes
import com.itexico.android_native.core.designsystem.theme.PopMoviesTheme
import com.itexico.android_native.feature.movies.R
import com.itexico.android_native.feature.movies.domain.model.Movie
import com.itexico.android_native.feature.movies.domain.model.SortOrder
import com.itexico.android_native.feature.movies.presentation.component.MoviePosterCard
import com.itexico.android_native.feature.movies.presentation.component.SortOrderMenu
import com.itexico.android_native.core.designsystem.R as DesignSystemR

internal const val MOVIES_GRID_TEST_TAG = "movies_grid"

/** Minimum poster width: 2 columns on phones in portrait, more in landscape and on tablets. */
private val MinPosterWidth = 140.dp

/** How many items before the end the next page starts loading. */
private const val LOAD_MORE_THRESHOLD = 6

/** Stateful entry point: connects the ViewModel to the stateless [MoviesScreen]. */
@Composable
internal fun MoviesRoute(
    onMovieClick: (Int) -> Unit,
    selectedMovieId: Int?,
    viewModel: MoviesViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MoviesScreen(
        uiState = uiState,
        selectedMovieId = selectedMovieId,
        onMovieClick = onMovieClick,
        onSortOrderSelected = viewModel::onSortOrderSelected,
        onRetry = viewModel::onRetry,
        onRefresh = viewModel::onRefresh,
        onLoadMore = viewModel::onLoadMore,
        onRetryNextPage = viewModel::onRetryNextPage,
        onRefreshErrorShown = viewModel::onRefreshErrorShown,
    )
}

/**
 * Stateless screen: renders [uiState] and reports user actions through callbacks. Keeping it free
 * of the ViewModel makes it previewable and testable with any state.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MoviesScreen(
    uiState: MoviesUiState,
    selectedMovieId: Int?,
    onMovieClick: (Int) -> Unit,
    onSortOrderSelected: (SortOrder) -> Unit,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onRetryNextPage: () -> Unit,
    onRefreshErrorShown: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val snackbarHostState = remember { SnackbarHostState() }

    val refreshErrorMessage = uiState.refreshError?.let { stringResource(it.messageRes()) }
    LaunchedEffect(refreshErrorMessage) {
        if (refreshErrorMessage != null) {
            snackbarHostState.showSnackbar(refreshErrorMessage)
            onRefreshErrorShown()
        }
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            MoviesTopBar(
                sortOrder = uiState.sortOrder,
                onSortOrderSelected = onSortOrderSelected,
                scrollBehavior = scrollBehavior,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        val firstPageStatus = uiState.firstPageStatus
        when {
            uiState.movies.isNotEmpty() -> PullToRefreshBox(
                isRefreshing = uiState.isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding()),
            ) {
                MoviesGrid(
                    movies = uiState.movies,
                    selectedMovieId = selectedMovieId,
                    nextPageStatus = uiState.nextPageStatus,
                    // Content draws behind the navigation bar (edge-to-edge) but stays reachable.
                    contentPadding = innerPadding.withoutTop(extra = 8.dp),
                    onMovieClick = onMovieClick,
                    onLoadMore = onLoadMore,
                    onRetryNextPage = onRetryNextPage,
                )
            }
            firstPageStatus is LoadStatus.Failed -> ErrorState(
                error = firstPageStatus.error,
                onRetry = onRetry,
                modifier = Modifier.padding(innerPadding),
            )
            firstPageStatus == LoadStatus.Loading -> LoadingState(Modifier.padding(innerPadding))
            else -> EmptyState(
                message = stringResource(R.string.movies_empty),
                modifier = Modifier.padding(innerPadding),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MoviesTopBar(
    sortOrder: SortOrder,
    onSortOrderSelected: (SortOrder) -> Unit,
    scrollBehavior: TopAppBarScrollBehavior,
) {
    TopAppBar(
        title = {
            Column {
                Text(stringResource(R.string.movies_title))
                Text(
                    text = stringResource(sortOrder.labelRes),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        actions = {
            SortOrderMenu(selected = sortOrder, onSortOrderSelected = onSortOrderSelected)
        },
        scrollBehavior = scrollBehavior,
    )
}

@Composable
private fun MoviesGrid(
    movies: List<Movie>,
    selectedMovieId: Int?,
    nextPageStatus: LoadStatus,
    contentPadding: PaddingValues,
    onMovieClick: (Int) -> Unit,
    onLoadMore: () -> Unit,
    onRetryNextPage: () -> Unit,
) {
    val gridState = rememberLazyGridState()

    // Infinite scroll: request the next page a few items before reaching the end, so the user
    // rarely sees the footer spinner.
    val isNearTheEnd by remember(gridState) {
        derivedStateOf {
            val layoutInfo = gridState.layoutInfo
            val lastVisibleIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: return@derivedStateOf false
            lastVisibleIndex >= layoutInfo.totalItemsCount - LOAD_MORE_THRESHOLD
        }
    }
    // Keyed on the size too: if a new page still fits on screen, keep asking for more.
    LaunchedEffect(isNearTheEnd, movies.size) {
        if (isNearTheEnd) onLoadMore()
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(MinPosterWidth),
        state = gridState,
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag(MOVIES_GRID_TEST_TAG),
    ) {
        items(items = movies, key = { it.id }, contentType = { "movie" }) { movie ->
            MoviePosterCard(
                movie = movie,
                isSelected = movie.id == selectedMovieId,
                onClick = { onMovieClick(movie.id) },
            )
        }
        if (nextPageStatus != LoadStatus.Idle) {
            item(span = { GridItemSpan(maxLineSpan) }, contentType = "footer") {
                NextPageFooter(status = nextPageStatus, onRetry = onRetryNextPage)
            }
        }
    }
}

@Composable
private fun NextPageFooter(status: LoadStatus, onRetry: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        when (status) {
            LoadStatus.Loading -> CircularProgressIndicator(Modifier.size(32.dp))
            is LoadStatus.Failed -> Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(status.error.messageRes()),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f, fill = false),
                )
                TextButton(onClick = onRetry) {
                    Text(stringResource(DesignSystemR.string.ds_retry))
                }
            }
            LoadStatus.Idle -> Unit
        }
    }
}

/** Keeps the horizontal and bottom insets of [this] and replaces the top one, adding [extra]. */
@Composable
private fun PaddingValues.withoutTop(extra: androidx.compose.ui.unit.Dp): PaddingValues {
    val layoutDirection = LocalLayoutDirection.current
    return PaddingValues(
        start = calculateStartPadding(layoutDirection) + extra,
        top = extra,
        end = calculateEndPadding(layoutDirection) + extra,
        bottom = calculateBottomPadding() + extra,
    )
}

@Preview
@Composable
private fun MoviesScreenPreview() {
    PopMoviesTheme {
        MoviesScreen(
            uiState = MoviesUiState(
                movies = List(6) { index ->
                    Movie(id = index, title = "Movie $index", posterUrl = null, voteAverage = 7.5)
                },
                firstPageStatus = LoadStatus.Idle,
                nextPageStatus = LoadStatus.Loading,
            ),
            selectedMovieId = 1,
            onMovieClick = {},
            onSortOrderSelected = {},
            onRetry = {},
            onRefresh = {},
            onLoadMore = {},
            onRetryNextPage = {},
            onRefreshErrorShown = {},
        )
    }
}
