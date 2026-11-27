package com.itexico.android_native.feature.moviedetail.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.itexico.android_native.core.designsystem.component.PosterImage

/**
 * Title banner. With a backdrop image the title sits on a dark gradient; without one it uses the
 * primary color block from the mockup, so the screen looks intentional either way.
 */
@Composable
internal fun MovieDetailHeader(
    title: String,
    backdropUrl: String?,
    modifier: Modifier = Modifier,
) {
    if (backdropUrl != null) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                // In landscape or wide panes a 16:9 banner would push all the content off screen.
                .heightIn(max = MaxBackdropHeight)
                .aspectRatio(16f / 9f),
        ) {
            PosterImage(
                url = backdropUrl,
                // Decorative: the title right below already describes it.
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
            )
            Box(
                Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            0.4f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.8f),
                        ),
                    ),
            )
            HeaderTitle(
                title = title,
                color = Color.White,
                modifier = Modifier.align(Alignment.BottomStart),
            )
        }
    } else {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .heightIn(min = 120.dp)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.BottomStart,
        ) {
            HeaderTitle(title = title, color = MaterialTheme.colorScheme.onPrimaryContainer)
        }
    }
}

@Composable
private fun HeaderTitle(title: String, color: Color, modifier: Modifier = Modifier) {
    Text(
        text = title,
        style = MaterialTheme.typography.headlineMedium,
        color = color,
        modifier = modifier
            .padding(horizontal = 16.dp, vertical = 20.dp)
            .semantics { heading() },
    )
}

private val MaxBackdropHeight = 260.dp
