package com.itexico.android_native.feature.moviedetail.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.itexico.android_native.core.common.result.AppError
import com.itexico.android_native.core.designsystem.theme.PopMoviesTheme
import com.itexico.android_native.feature.moviedetail.R
import com.itexico.android_native.feature.moviedetail.domain.model.MovieDetail
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import com.itexico.android_native.core.designsystem.R as DesignSystemR

@RunWith(AndroidJUnit4::class)
class MovieDetailScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private val movie = MovieDetail(
        id = 129,
        title = "Spirited Away",
        originalTitle = "千と千尋の神隠し",
        overview = "A girl wanders into a world of spirits.",
        posterUrl = null,
        backdropUrl = null,
        releaseDate = LocalDate.of(2001, 7, 20),
        voteAverage = 8.5,
        voteCount = 17000,
        runtimeMinutes = 125,
        genres = listOf("Animation"),
    )

    private var backPresses = 0
    private var retries = 0

    private fun setScreen(uiState: MovieDetailUiState) {
        composeRule.setContent {
            PopMoviesTheme {
                MovieDetailScreen(
                    movieId = movie.id,
                    uiState = uiState,
                    onBack = { backPresses++ },
                    onRetry = { retries++ },
                )
            }
        }
    }

    @Test
    fun showsTheInformationRequiredByTheReadme() {
        setScreen(MovieDetailUiState.Success(movie))

        // Title, original title, poster, synopsis, rating and release date.
        composeRule.onNodeWithText("Spirited Away").assertIsDisplayed()
        composeRule.onNodeWithText("千と千尋の神隠し").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription(
            context.getString(R.string.moviedetail_poster_description, "Spirited Away"),
        ).assertIsDisplayed()
        composeRule.onNodeWithText(movie.overview).performScrollTo().assertIsDisplayed()
        val locale = context.resources.configuration.locales[0]
        val votes = context.resources.getQuantityString(
            R.plurals.moviedetail_votes,
            movie.voteCount,
            MovieDetailFormatter.voteCount(movie.voteCount, locale),
        )
        composeRule.onNodeWithContentDescription(
            context.getString(
                R.string.moviedetail_rating_description,
                MovieDetailFormatter.rating(movie.voteAverage, locale),
                votes,
            ),
        ).assertExists()
        composeRule.onNodeWithContentDescription("2001", substring = true).assertExists()
    }

    @Test
    fun showsTheErrorAndRetries() {
        setScreen(MovieDetailUiState.Error(AppError.Server(500)))

        composeRule.onNodeWithText(context.getString(DesignSystemR.string.ds_error_server_title))
            .assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(DesignSystemR.string.ds_retry)).performClick()

        assertEquals(1, retries)
    }

    @Test
    fun theBackButtonNavigatesBack() {
        setScreen(MovieDetailUiState.Loading)

        composeRule.onNodeWithContentDescription(context.getString(R.string.moviedetail_back)).performClick()

        assertEquals(1, backPresses)
    }
}
