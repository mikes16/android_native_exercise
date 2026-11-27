package com.itexico.android_native.feature.movies.presentation

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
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
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.itexico.android_native.core.designsystem.component.EmptyState
import com.itexico.android_native.core.designsystem.component.ErrorState
import com.itexico.android_native.core.designsystem.component.SkeletonBlock
import com.itexico.android_native.core.designsystem.component.messageRes
import com.itexico.android_native.core.designsystem.theme.PopMoviesTheme
import com.itexico.android_native.feature.movies.R
import com.itexico.android_native.feature.movies.domain.model.Movie
import com.itexico.android_native.feature.movies.domain.model.SortOrder
import com.itexico.android_native.feature.movies.presentation.component.MoviePosterCard
import com.itexico.android_native.feature.movies.presentation.component.POSTER_ASPECT_RATIO
import com.itexico.android_native.feature.movies.presentation.component.SortOrderSelector
import com.itexico.android_native.core.designsystem.R as DesignSystemR

internal const val MOVIES_GRID_TEST_TAG = "movies_grid"
internal const val MOVIES_LOADING_TEST_TAG = "movies_loading"

/** Minimum poster width: 2 columns on phones in portrait, more in landscape and on tablets. */
private val MinPosterWidth = 140.dp
private val GridSpacing = 12.dp
private val ScreenMargin = 16.dp

/** How many items before the end the next page starts loading. */
private const val LOAD_MORE_THRESHOLD = 6

/** Enough placeholders to fill a large screen while the first page loads. */
private const val SKELETON_ITEM_COUNT = 12

/** Stateful entry point: connects the ViewModel to the stateless [MoviesScreen]. */
@Composable
internal fun MoviesRoute(
    onMovieClick: (Movie) -> Unit,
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
    onMovieClick: (Movie) -> Unit,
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
        // Content draws behind the navigation bar (edge-to-edge) but its last row stays reachable.
        val gridPadding = innerPadding.toGridPadding()
        // Cross-fading between skeleton, grid and error avoids abrupt jumps when the state changes.
        Crossfade(targetState = uiState.content(), label = "movies content") { content ->
            when (content) {
                MoviesContent.Grid -> PullToRefreshBox(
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
                        contentPadding = gridPadding,
                        onMovieClick = onMovieClick,
                        onLoadMore = onLoadMore,
                        onRetryNextPage = onRetryNextPage,
                    )
                }
                MoviesContent.Loading -> MoviesGridSkeleton(
                    contentPadding = gridPadding,
                    modifier = Modifier.padding(top = innerPadding.calculateTopPadding()),
                )
                MoviesContent.Error -> (uiState.firstPageStatus as? LoadStatus.Failed)?.let { failed ->
                    ErrorState(
                        error = failed.error,
                        onRetry = onRetry,
                        modifier = Modifier.padding(innerPadding),
                    )
                }
                MoviesContent.Empty -> EmptyState(
                    message = stringResource(R.string.movies_empty),
                    modifier = Modifier.padding(innerPadding),
                )
            }
        }
    }
}

/** Which of the mutually exclusive contents the screen shows below the top bar. */
private enum class MoviesContent { Grid, Loading, Error, Empty }

private fun MoviesUiState.content(): MoviesContent = when {
    movies.isNotEmpty() -> MoviesContent.Grid
    firstPageStatus is LoadStatus.Failed -> MoviesContent.Error
    firstPageStatus == LoadStatus.Loading -> MoviesContent.Loading
    else -> MoviesContent.Empty
}

/**
 * Title plus the sort selector. The title scrolls away with the grid to leave more room for the
 * posters, while the selector stays pinned so the order can be changed at any time.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MoviesTopBar(
    sortOrder: SortOrder,
    onSortOrderSelected: (SortOrder) -> Unit,
    scrollBehavior: TopAppBarScrollBehavior,
) {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.movies_title),
                        style = MaterialTheme.typography.headlineSmall,
                    )
                },
                scrollBehavior = scrollBehavior,
                // The surrounding Surface paints the background of the title and selector as one.
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent,
                ),
            )
            SortOrderSelector(
                selected = sortOrder,
                onSortOrderSelected = onSortOrderSelected,
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                    .padding(start = ScreenMargin, end = ScreenMargin, bottom = 12.dp)
                    .widthIn(max = 480.dp)
                    .fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun MoviesGrid(
    movies: List<Movie>,
    selectedMovieId: Int?,
    nextPageStatus: LoadStatus,
    contentPadding: PaddingValues,
    onMovieClick: (Movie) -> Unit,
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
        horizontalArrangement = Arrangement.spacedBy(GridSpacing),
        verticalArrangement = Arrangement.spacedBy(GridSpacing),
        modifier = Modifier
            .fillMaxSize()
            .testTag(MOVIES_GRID_TEST_TAG),
    ) {
        items(items = movies, key = { it.id }, contentType = { "movie" }) { movie ->
            MoviePosterCard(
                movie = movie,
                isSelected = movie.id == selectedMovieId,
                onClick = { onMovieClick(movie) },
                // New pages fade in instead of popping into place.
                modifier = Modifier.animateItem(),
            )
        }
        if (nextPageStatus != LoadStatus.Idle) {
            item(span = { GridItemSpan(maxLineSpan) }, contentType = "footer") {
                NextPageFooter(status = nextPageStatus, onRetry = onRetryNextPage)
            }
        }
    }
}

/** Poster-shaped placeholders laid out like the real grid, shown while the first page loads. */
@Composable
private fun MoviesGridSkeleton(contentPadding: PaddingValues, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.movies_loading)
    LazyVerticalGrid(
        columns = GridCells.Adaptive(MinPosterWidth),
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(GridSpacing),
        verticalArrangement = Arrangement.spacedBy(GridSpacing),
        userScrollEnabled = false,
        modifier = modifier
            .fillMaxSize()
            .testTag(MOVIES_LOADING_TEST_TAG)
            // Announced once as "Loading movies" instead of a list of empty boxes.
            .clearAndSetSemantics { contentDescription = description },
    ) {
        items(SKELETON_ITEM_COUNT) {
            SkeletonBlock(
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(POSTER_ASPECT_RATIO),
            )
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

/**
 * Grid padding from the Scaffold's inner padding: the top is handled by the container (so the
 * pull-to-refresh indicator starts below the top bar); sides and bottom keep the system bar insets
 * plus the screen margin.
 */
@Composable
private fun PaddingValues.toGridPadding(): PaddingValues {
    val layoutDirection = LocalLayoutDirection.current
    return PaddingValues(
        start = calculateStartPadding(layoutDirection) + ScreenMargin,
        top = 4.dp,
        end = calculateEndPadding(layoutDirection) + ScreenMargin,
        bottom = calculateBottomPadding() + ScreenMargin,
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

@Preview
@Composable
private fun MoviesScreenLoadingPreview() {
    PopMoviesTheme {
        MoviesScreen(
            uiState = MoviesUiState(firstPageStatus = LoadStatus.Loading),
            selectedMovieId = null,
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
