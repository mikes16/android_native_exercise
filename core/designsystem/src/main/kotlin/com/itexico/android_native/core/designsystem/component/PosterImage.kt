package com.itexico.android_native.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.itexico.android_native.core.designsystem.icon.PopMoviesIcons

/**
 * Loads a remote image with Coil (Compose-first, coroutine based, memory + disk cache).
 *
 * A movie icon is drawn behind the image: it acts as placeholder while loading and as fallback
 * when the movie has no image or the download fails, so the layout never shows an empty hole.
 *
 * The description is set on the container rather than on the image, so screen readers announce it
 * in every state: loading, loaded, missing or failed.
 *
 * @param showPlaceholder false to draw nothing until the image arrives, e.g. when it is layered on
 * top of another image that should stay visible meanwhile.
 */
@Composable
fun PosterImage(
    url: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    showPlaceholder: Boolean = true,
) {
    Box(
        modifier = modifier
            .then(if (showPlaceholder) Modifier.background(MaterialTheme.colorScheme.surfaceVariant) else Modifier)
            .semantics {
                if (contentDescription != null) {
                    this.contentDescription = contentDescription
                    role = Role.Image
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        if (showPlaceholder) {
            Icon(
                painter = painterResource(PopMoviesIcons.Movie),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.size(40.dp),
            )
        }
        if (url != null) {
            AsyncImage(
                model = ImageRequest.Builder(LocalPlatformContext.current)
                    .data(url)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
