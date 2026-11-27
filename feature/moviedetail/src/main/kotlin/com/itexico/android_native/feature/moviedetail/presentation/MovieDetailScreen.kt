package com.itexico.android_native.feature.moviedetail.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.itexico.android_native.core.designsystem.component.ErrorState
import com.itexico.android_native.core.designsystem.component.LoadingState
import com.itexico.android_native.core.designsystem.component.PosterImage
import com.itexico.android_native.core.designsystem.icon.PopMoviesIcons
import com.itexico.android_native.core.designsystem.theme.PopMoviesTheme
import com.itexico.android_native.feature.moviedetail.R
import com.itexico.android_native.feature.moviedetail.domain.model.MovieDetail
import com.itexico.android_native.feature.moviedetail.presentation.component.DetailSection
import com.itexico.android_native.feature.moviedetail.presentation.component.GenreTag
import com.itexico.android_native.feature.moviedetail.presentation.component.InfoRow
import com.itexico.android_native.feature.moviedetail.presentation.component.MovieDetailHeader
import com.itexico.android_native.feature.moviedetail.presentation.component.RatingInfo
import java.time.LocalDate

/** Stateful entry point: creates the ViewModel for [movieId] and connects it to the screen. */
@Composable
internal fun MovieDetailRoute(
    movieId: Int,
    onBack: () -> Unit,
) {
    val viewModel = hiltViewModel<MovieDetailViewModel, MovieDetailViewModel.Factory>(
        creationCallback = { factory -> factory.create(movieId) },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MovieDetailScreen(
        uiState = uiState,
        onBack = onBack,
        onRetry = viewModel::onRetry,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MovieDetailScreen(
    uiState: MovieDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.moviedetail_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(PopMoviesIcons.ArrowBack),
                            contentDescription = stringResource(R.string.moviedetail_back),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        when (uiState) {
            MovieDetailUiState.Loading -> LoadingState(Modifier.padding(innerPadding))
            is MovieDetailUiState.Error -> ErrorState(
                error = uiState.error,
                onRetry = onRetry,
                modifier = Modifier.padding(innerPadding),
            )
            is MovieDetailUiState.Success -> MovieDetailContent(
                movie = uiState.movie,
                contentPadding = innerPadding,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MovieDetailContent(
    movie: MovieDetail,
    contentPadding: PaddingValues,
) {
    val locale = LocalConfiguration.current.locales[0]
    val layoutDirection = LocalLayoutDirection.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                start = contentPadding.calculateStartPadding(layoutDirection),
                top = contentPadding.calculateTopPadding(),
                end = contentPadding.calculateEndPadding(layoutDirection),
                // The last lines can scroll above the navigation bar (edge-to-edge).
                bottom = contentPadding.calculateBottomPadding() + 24.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        MovieDetailHeader(title = movie.title, backdropUrl = movie.backdropUrl)

        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PosterImage(
                url = movie.posterUrl,
                contentDescription = stringResource(R.string.moviedetail_poster_description, movie.title),
                modifier = Modifier
                    .width(120.dp)
                    .aspectRatio(2f / 3f)
                    .clip(MaterialTheme.shapes.medium),
            )
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                InfoRow(
                    icon = PopMoviesIcons.Calendar,
                    label = stringResource(R.string.moviedetail_release_date_label),
                    value = movie.releaseDate
                        ?.let { MovieDetailFormatter.releaseDate(it, locale) }
                        ?: stringResource(R.string.moviedetail_unknown),
                )
                movie.runtimeMinutes?.let { minutes ->
                    InfoRow(
                        icon = PopMoviesIcons.Schedule,
                        label = stringResource(R.string.moviedetail_runtime_label),
                        value = runtimeText(minutes),
                    )
                }
                val rating = MovieDetailFormatter.rating(movie.voteAverage, locale)
                val votes = pluralStringResource(
                    R.plurals.moviedetail_votes,
                    movie.voteCount,
                    MovieDetailFormatter.voteCount(movie.voteCount, locale),
                )
                RatingInfo(
                    rating = stringResource(R.string.moviedetail_rating_value, rating),
                    votes = votes,
                    accessibilityDescription = stringResource(
                        R.string.moviedetail_rating_description,
                        rating,
                        votes,
                    ),
                )
            }
        }

        if (movie.genres.isNotEmpty()) {
            FlowRow(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                movie.genres.forEach { GenreTag(it) }
            }
        }

        DetailSection(title = stringResource(R.string.moviedetail_original_title)) {
            Text(text = movie.originalTitle, style = MaterialTheme.typography.bodyLarge)
        }

        DetailSection(title = stringResource(R.string.moviedetail_synopsis)) {
            Text(
                text = movie.overview.ifBlank { stringResource(R.string.moviedetail_synopsis_empty) },
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}

@Composable
private fun runtimeText(minutes: Int): String {
    val hours = minutes / 60
    val remainingMinutes = minutes % 60
    return if (hours > 0) {
        stringResource(R.string.moviedetail_runtime_hours_minutes, hours, remainingMinutes)
    } else {
        stringResource(R.string.moviedetail_runtime_minutes, minutes)
    }
}

@Preview
@Composable
private fun MovieDetailScreenPreview() {
    PopMoviesTheme {
        MovieDetailScreen(
            uiState = MovieDetailUiState.Success(
                MovieDetail(
                    id = 157336,
                    title = "Interstellar",
                    originalTitle = "Interstellar",
                    overview = "A former pilot leads a crew through a wormhole in search of a new home for humanity.",
                    posterUrl = null,
                    backdropUrl = null,
                    releaseDate = LocalDate.of(2014, 11, 5),
                    voteAverage = 8.4,
                    voteCount = 36000,
                    runtimeMinutes = 169,
                    genres = listOf("Adventure", "Drama", "Science Fiction"),
                ),
            ),
            onBack = {},
            onRetry = {},
        )
    }
}
