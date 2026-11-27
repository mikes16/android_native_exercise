package com.itexico.android_native.feature.moviedetail.presentation

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.itexico.android_native.core.designsystem.animation.MoviePosterSharedKey
import com.itexico.android_native.core.designsystem.animation.SharedElement
import com.itexico.android_native.core.designsystem.component.ErrorState
import com.itexico.android_native.core.designsystem.component.PosterImage
import com.itexico.android_native.core.designsystem.component.SkeletonBlock
import com.itexico.android_native.core.designsystem.icon.PopMoviesIcons
import com.itexico.android_native.core.designsystem.theme.PopMoviesTheme
import com.itexico.android_native.feature.moviedetail.R
import com.itexico.android_native.feature.moviedetail.domain.model.MovieDetail
import com.itexico.android_native.feature.moviedetail.presentation.component.DetailSection
import com.itexico.android_native.feature.moviedetail.presentation.component.DetailTopBar
import com.itexico.android_native.feature.moviedetail.presentation.component.GenreTag
import com.itexico.android_native.feature.moviedetail.presentation.component.InfoRow
import com.itexico.android_native.feature.moviedetail.presentation.component.MovieDetailHero
import com.itexico.android_native.feature.moviedetail.presentation.component.RatingSummary
import java.time.LocalDate

/**
 * What the screen that opened the detail already knew about the movie. It is drawn right away,
 * so the poster can fly in with a shared element transition while the full detail loads.
 */
internal data class MovieDetailPreview(
    val title: String? = null,
    val posterUrl: String? = null,
)

private val PosterWidth = 120.dp

/** How far the poster climbs over the bottom of the hero artwork. */
private val PosterOverlap = 88.dp
private val ScreenMargin = 16.dp

/** Stateful entry point: creates the ViewModel for [movieId] and connects it to the screen. */
@Composable
internal fun MovieDetailRoute(
    movieId: Int,
    preview: MovieDetailPreview,
    onBack: () -> Unit,
) {
    val viewModel = hiltViewModel<MovieDetailViewModel, MovieDetailViewModel.Factory>(
        creationCallback = { factory -> factory.create(movieId) },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MovieDetailScreen(
        movieId = movieId,
        uiState = uiState,
        preview = preview,
        onBack = onBack,
        onRetry = viewModel::onRetry,
    )
}

/**
 * Stateless detail screen. The artwork, poster and title are always on screen (from [preview]
 * while loading); only the body below them switches between skeleton, error and content.
 */
@Composable
internal fun MovieDetailScreen(
    movieId: Int,
    uiState: MovieDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    preview: MovieDetailPreview = MovieDetailPreview(),
) {
    val movie = (uiState as? MovieDetailUiState.Success)?.movie
    val title = movie?.title ?: preview.title
    val posterUrl = movie?.posterUrl ?: preview.posterUrl

    val scrollState = rememberScrollState()
    var heroHeight by remember { mutableIntStateOf(0) }
    // Derived so that scrolling only recomposes the top bar when it crosses the threshold.
    val isTopBarCollapsed by remember {
        derivedStateOf { heroHeight > 0 && scrollState.value > heroHeight * 2 / 3 }
    }
    val contentPadding = Modifier
        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
        .padding(horizontal = ScreenMargin)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState),
        ) {
            MovieDetailHero(
                backdropUrl = movie?.backdropUrl,
                posterUrl = posterUrl,
                modifier = Modifier.onSizeChanged { heroHeight = it.height },
            )
            MovieHeadline(
                movieId = movieId,
                title = title,
                posterUrl = posterUrl,
                movie = movie,
                isLoading = uiState is MovieDetailUiState.Loading,
                modifier = Modifier
                    .overlapPrevious(PosterOverlap)
                    .then(contentPadding),
            )
            Crossfade(
                targetState = uiState,
                label = "detail body",
                modifier = Modifier.padding(top = 28.dp),
            ) { state ->
                when (state) {
                    MovieDetailUiState.Loading -> DetailBodySkeleton(modifier = contentPadding)
                    is MovieDetailUiState.Error -> ErrorState(error = state.error, onRetry = onRetry)
                    is MovieDetailUiState.Success -> DetailBody(movie = state.movie, modifier = contentPadding)
                }
            }
            // The last lines can scroll above the navigation bar (edge-to-edge).
            Spacer(Modifier.height(32.dp))
            Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
        }

        DetailTopBar(title = title, isCollapsed = isTopBarCollapsed, onBack = onBack)
    }
}

/**
 * Poster (shared with the grid) next to the title, year and runtime. It overlaps the bottom of
 * the hero, which is what gives the screen its depth.
 */
@Composable
private fun MovieHeadline(
    movieId: Int,
    title: String?,
    posterUrl: String?,
    movie: MovieDetail?,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    val posterShape = MaterialTheme.shapes.medium
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        SharedElement(
            key = MoviePosterSharedKey(movieId),
            clipShape = posterShape,
            modifier = Modifier
                .width(PosterWidth)
                .aspectRatio(2f / 3f),
        ) {
            PosterImage(
                url = posterUrl,
                contentDescription = title?.let { stringResource(R.string.moviedetail_poster_description, it) },
                modifier = Modifier
                    .shadow(12.dp, posterShape)
                    .clip(posterShape),
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 4.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (title != null) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.semantics { heading() },
                )
            } else {
                SkeletonBlock(
                    Modifier
                        .fillMaxWidth(0.8f)
                        .height(28.dp),
                )
            }
            if (movie != null) {
                // Only when it differs; it is always listed again under "Details".
                if (movie.originalTitle != movie.title) {
                    Text(
                        text = movie.originalTitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                val facts = listOfNotNull(
                    movie.releaseDate?.year?.toString(),
                    movie.runtimeMinutes?.let { runtimeText(it) },
                )
                if (facts.isNotEmpty()) {
                    Text(
                        text = facts.joinToString(separator = " · "),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else if (isLoading) {
                SkeletonBlock(
                    Modifier
                        .fillMaxWidth(0.5f)
                        .height(16.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailBody(movie: MovieDetail, modifier: Modifier = Modifier) {
    val locale = LocalConfiguration.current.locales[0]
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(28.dp),
    ) {
        val rating = MovieDetailFormatter.rating(movie.voteAverage, locale)
        val votes = pluralStringResource(
            R.plurals.moviedetail_votes,
            movie.voteCount,
            MovieDetailFormatter.voteCount(movie.voteCount, locale),
        )
        RatingSummary(
            voteAverage = movie.voteAverage,
            rating = rating,
            label = stringResource(R.string.moviedetail_user_score),
            votes = votes,
            accessibilityDescription = stringResource(R.string.moviedetail_rating_description, rating, votes),
        )

        if (movie.genres.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                movie.genres.forEach { GenreTag(it) }
            }
        }

        DetailSection(title = stringResource(R.string.moviedetail_synopsis)) {
            Text(
                text = movie.overview.ifBlank { stringResource(R.string.moviedetail_synopsis_empty) },
                style = MaterialTheme.typography.bodyLarge,
            )
        }

        DetailSection(title = stringResource(R.string.moviedetail_details)) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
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
                InfoRow(
                    icon = PopMoviesIcons.Movie,
                    label = stringResource(R.string.moviedetail_original_title),
                    value = movie.originalTitle,
                )
            }
        }
    }
}

/** Placeholders shaped like [DetailBody], announced once as "Loading details". */
@Composable
private fun DetailBodySkeleton(modifier: Modifier = Modifier) {
    val description = stringResource(R.string.moviedetail_loading)
    Column(
        modifier = modifier.clearAndSetSemantics { contentDescription = description },
        verticalArrangement = Arrangement.spacedBy(28.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SkeletonBlock(Modifier.size(64.dp), shape = CircleShape)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SkeletonBlock(
                    Modifier
                        .width(140.dp)
                        .height(18.dp),
                )
                SkeletonBlock(
                    Modifier
                        .width(96.dp)
                        .height(14.dp),
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(3) {
                SkeletonBlock(
                    Modifier
                        .width(88.dp)
                        .height(32.dp),
                    shape = CircleShape,
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SkeletonBlock(
                Modifier
                    .width(120.dp)
                    .height(22.dp),
            )
            repeat(SKELETON_SYNOPSIS_LINES) { line ->
                val isLastLine = line == SKELETON_SYNOPSIS_LINES - 1
                SkeletonBlock(
                    Modifier
                        .fillMaxWidth(if (isLastLine) 0.6f else 1f)
                        .height(14.dp),
                )
            }
        }
    }
}

private const val SKELETON_SYNOPSIS_LINES = 4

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

/**
 * Moves the element up by [overlap] so it is drawn over the previous one, and reports a height
 * that much smaller so the elements after it don't leave a gap.
 */
private fun Modifier.overlapPrevious(overlap: Dp): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val overlapPx = overlap.roundToPx()
    layout(placeable.width, (placeable.height - overlapPx).coerceAtLeast(0)) {
        placeable.place(0, -overlapPx)
    }
}

private val PreviewMovie = MovieDetail(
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
)

@Preview
@Composable
private fun MovieDetailScreenPreview() {
    PopMoviesTheme {
        MovieDetailScreen(
            movieId = PreviewMovie.id,
            uiState = MovieDetailUiState.Success(PreviewMovie),
            onBack = {},
            onRetry = {},
        )
    }
}

@Preview
@Composable
private fun MovieDetailScreenLoadingPreview() {
    PopMoviesTheme {
        MovieDetailScreen(
            movieId = PreviewMovie.id,
            uiState = MovieDetailUiState.Loading,
            preview = MovieDetailPreview(title = PreviewMovie.title),
            onBack = {},
            onRetry = {},
        )
    }
}
