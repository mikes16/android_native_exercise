package com.itexico.android_native.feature.moviedetail.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import com.itexico.android_native.core.designsystem.component.PosterImage

private const val HERO_ASPECT_RATIO = 16f / 10f

/**
 * In landscape or wide panes a full-width banner would push all the content off screen, so the
 * hero never takes more than this height nor this fraction of the window.
 */
private val MaxHeroHeight = 320.dp
private const val MAX_HERO_WINDOW_FRACTION = 0.5f
private val PosterBlur = 28.dp

/**
 * Full-bleed artwork at the top of the detail screen, drawn behind the status bar.
 *
 * Layers, bottom to top: a tinted gradient (always there), the poster blurred (visible while the
 * backdrop loads, or for movies without one), the backdrop (fades in), and two scrims: the top one
 * keeps the status bar and the back button legible on any image, the bottom one melts the artwork
 * into the page so the title below reads as part of it.
 */
@Composable
internal fun MovieDetailHero(
    backdropUrl: String?,
    posterUrl: String?,
    modifier: Modifier = Modifier,
) {
    val background = MaterialTheme.colorScheme.background
    val windowHeight = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() }
    val maxHeight = minOf(MaxHeroHeight, windowHeight * MAX_HERO_WINDOW_FRACTION)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(max = maxHeight)
            .aspectRatio(HERO_ASPECT_RATIO)
            .background(
                Brush.verticalGradient(listOf(MaterialTheme.colorScheme.primaryContainer, background)),
            ),
    ) {
        // Decorative images: the title and poster below already describe the movie.
        if (posterUrl != null) {
            PosterImage(
                url = posterUrl,
                contentDescription = null,
                showPlaceholder = false,
                modifier = Modifier
                    .matchParentSize()
                    // Blur needs Android 12+; on older versions the dimmed poster is still a backdrop.
                    .blur(PosterBlur, BlurredEdgeTreatment.Rectangle)
                    .alpha(0.6f),
            )
        }
        if (backdropUrl != null) {
            PosterImage(
                url = backdropUrl,
                contentDescription = null,
                showPlaceholder = false,
                modifier = Modifier.matchParentSize(),
            )
        }
        Box(
            Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        0f to background.copy(alpha = 0.75f),
                        0.3f to Color.Transparent,
                    ),
                ),
        )
        Box(
            Modifier
                .matchParentSize()
                .background(Brush.verticalGradient(0.45f to Color.Transparent, 1f to background)),
        )
    }
}
