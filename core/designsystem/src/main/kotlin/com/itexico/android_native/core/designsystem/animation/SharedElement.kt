package com.itexico.android_native.core.designsystem.animation

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape

/*
 * Shared element transitions between screens that live in different feature modules.
 *
 * Features never depend on each other, so they can't hand a scope or a key to one another. The
 * host app provides the scopes through these composition locals, and both sides build the same key
 * (e.g. [MoviePosterSharedKey]) from data they already have. When a scope is missing (previews,
 * UI tests, or two-pane layouts where both screens are visible at once) [SharedElement] renders
 * its content as a plain layout, so the features work with or without the animation.
 */

/** Scope of the host's `SharedTransitionLayout`, or null when shared elements are disabled. */
val LocalSharedTransitionScope = staticCompositionLocalOf<SharedTransitionScope?> { null }

/** Enter/exit animation scope of the current navigation destination, provided by the host. */
val LocalNavAnimatedVisibilityScope = staticCompositionLocalOf<AnimatedVisibilityScope?> { null }

/** Identifies the poster of a movie on every screen, so the grid and the detail can share it. */
data class MoviePosterSharedKey(val movieId: Int)

/**
 * Lays out [content] as a shared element: when the user navigates to a screen that has an element
 * with the same [key], it flies from its old bounds to the new ones instead of fading.
 *
 * @param clipShape shape of the element, kept while it is drawn above both screens mid-transition.
 */
@Composable
fun SharedElement(
    key: Any,
    clipShape: Shape,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val transitionScope = LocalSharedTransitionScope.current
    val visibilityScope = LocalNavAnimatedVisibilityScope.current
    val sharedModifier = if (transitionScope != null && visibilityScope != null) {
        with(transitionScope) {
            Modifier.sharedElement(
                sharedContentState = rememberSharedContentState(key),
                animatedVisibilityScope = visibilityScope,
                clipInOverlayDuringTransition = OverlayClip(clipShape),
            )
        }
    } else {
        Modifier
    }
    Box(modifier = modifier.then(sharedModifier), propagateMinConstraints = true) {
        content()
    }
}
