package com.itexico.android_native.feature.movies.presentation.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.itexico.android_native.core.designsystem.animation.MoviePosterSharedKey
import com.itexico.android_native.core.designsystem.animation.SharedElement
import com.itexico.android_native.core.designsystem.component.PosterImage
import com.itexico.android_native.core.designsystem.icon.PopMoviesIcons
import com.itexico.android_native.core.designsystem.theme.PopMoviesTheme
import com.itexico.android_native.core.designsystem.theme.RatingStarColor
import com.itexico.android_native.feature.movies.R
import com.itexico.android_native.feature.movies.domain.model.Movie

/** Aspect ratio of TMDB posters (2:3). */
internal const val POSTER_ASPECT_RATIO = 2f / 3f

/**
 * A poster in the grid. In two-pane layouts the movie shown in the detail pane is [isSelected]
 * and gets a highlighted border.
 *
 * The poster is a shared element: when the movie is opened it flies to its place in the detail
 * screen, and back when the user returns.
 */
@Composable
internal fun MoviePosterCard(
    movie: Movie,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = MaterialTheme.shapes.medium
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = shape,
        border = if (isSelected) BorderStroke(3.dp, MaterialTheme.colorScheme.primary) else null,
    ) {
        Box {
            SharedElement(
                key = MoviePosterSharedKey(movie.id),
                clipShape = shape,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(POSTER_ASPECT_RATIO),
            ) {
                PosterImage(url = movie.posterUrl, contentDescription = movie.title)
            }
            // Without a poster nothing tells the movies apart, so the title is drawn instead. It is
            // hidden from screen readers because the poster description already says it.
            if (movie.posterUrl == null) {
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.titleSmall,
                    textAlign = TextAlign.Center,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(12.dp)
                        .clearAndSetSemantics {},
                )
            }
            RatingBadge(
                voteAverage = movie.voteAverage,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp),
            )
        }
    }
}

@Composable
private fun RatingBadge(voteAverage: Double, modifier: Modifier = Modifier) {
    // Read from the composition so the badge recomposes if the app language changes.
    val locale = LocalConfiguration.current.locales[0]
    val rating = String.format(locale, "%.1f", voteAverage)
    val description = stringResource(R.string.movies_rating_description, rating)
    Row(
        modifier = modifier
            .clearAndSetSemantics { contentDescription = description }
            // Fixed dark scrim: the badge sits on top of arbitrary poster artwork in both themes.
            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(PopMoviesIcons.Star),
            contentDescription = null,
            tint = RatingStarColor,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = rating,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White,
            modifier = Modifier.padding(start = 3.dp),
        )
    }
}

@Preview
@Composable
private fun MoviePosterCardPreview() {
    PopMoviesTheme {
        MoviePosterCard(
            movie = Movie(id = 1, title = "Interstellar", posterUrl = null, voteAverage = 8.4),
            isSelected = true,
            onClick = {},
        )
    }
}
