package com.itexico.android_native.feature.movies.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.itexico.android_native.core.common.result.AppError
import com.itexico.android_native.core.designsystem.component.LOADING_STATE_TEST_TAG
import com.itexico.android_native.core.designsystem.theme.PopMoviesTheme
import com.itexico.android_native.feature.movies.R
import com.itexico.android_native.feature.movies.domain.model.Movie
import com.itexico.android_native.feature.movies.domain.model.SortOrder
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import com.itexico.android_native.core.designsystem.R as DesignSystemR

/** UI tests of the stateless screen: any state can be rendered without a ViewModel or network. */
@RunWith(AndroidJUnit4::class)
class MoviesScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    // Strings are read from resources so the tests pass whatever the device language is.
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private var clickedMovieId: Int? = null
    private var selectedSortOrder: SortOrder? = null
    private var retries = 0

    private fun setScreen(uiState: MoviesUiState) {
        composeRule.setContent {
            PopMoviesTheme {
                MoviesScreen(
                    uiState = uiState,
                    selectedMovieId = null,
                    onMovieClick = { clickedMovieId = it },
                    onSortOrderSelected = { selectedSortOrder = it },
                    onRetry = { retries++ },
                    onRefresh = {},
                    onLoadMore = {},
                    onRetryNextPage = {},
                    onRefreshErrorShown = {},
                )
            }
        }
    }

    @Test
    fun showsLoadingWhileTheFirstPageLoads() {
        setScreen(MoviesUiState(firstPageStatus = LoadStatus.Loading))

        composeRule.onNodeWithTag(LOADING_STATE_TEST_TAG).assertIsDisplayed()
    }

    @Test
    fun showsTheErrorAndRetries() {
        setScreen(MoviesUiState(firstPageStatus = LoadStatus.Failed(AppError.NoConnection)))

        composeRule.onNodeWithText(context.getString(DesignSystemR.string.ds_error_no_connection_title))
            .assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(DesignSystemR.string.ds_retry)).performClick()

        assertEquals(1, retries)
    }

    @Test
    fun clickingAPosterOpensThatMovie() {
        setScreen(
            MoviesUiState(
                movies = listOf(Movie(id = 550, title = "Fight Club", posterUrl = null, voteAverage = 8.4)),
                firstPageStatus = LoadStatus.Idle,
            ),
        )

        composeRule.onNodeWithContentDescription("Fight Club").performClick()

        assertEquals(550, clickedMovieId)
    }

    @Test
    fun theSortMenuChangesTheOrder() {
        setScreen(
            MoviesUiState(
                sortOrder = SortOrder.POPULAR,
                movies = listOf(Movie(id = 1, title = "Up", posterUrl = null, voteAverage = 7.9)),
                firstPageStatus = LoadStatus.Idle,
            ),
        )

        composeRule.onNodeWithContentDescription(context.getString(R.string.movies_sort_by)).performClick()
        composeRule.onNodeWithText(context.getString(R.string.movies_sort_top_rated)).performClick()

        assertEquals(SortOrder.TOP_RATED, selectedSortOrder)
    }
}
