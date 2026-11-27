package com.itexico.android_native.navigation

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.SinglePaneSceneStrategy
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import androidx.navigation3.ui.NavDisplay
import com.itexico.android_native.core.designsystem.animation.LocalNavAnimatedVisibilityScope
import com.itexico.android_native.core.designsystem.animation.LocalSharedTransitionScope
import com.itexico.android_native.feature.moviedetail.navigation.MovieDetailNavKey
import com.itexico.android_native.feature.moviedetail.navigation.movieDetailEntry
import com.itexico.android_native.feature.movies.navigation.MoviesNavKey
import com.itexico.android_native.feature.movies.navigation.moviesEntry

/** Duration of the fade between destinations; the shared poster flies on top of it. */
private const val SCREEN_FADE_MS = 300

/**
 * Navigation graph of the app, built with Navigation 3: the back stack is a plain list of keys
 * owned by the app, and each feature contributes its destinations through an entry function.
 *
 * This is the only place that knows about more than one feature. It connects them: a click in the
 * grid pushes the detail key. Features never import each other.
 *
 * The layout adapts to the window:
 * - Single pane (phones in portrait): each destination fills the screen, and the poster flies from
 *   the grid to the detail with a shared element transition (also during predictive back).
 * - Two panes (tablets, landscape, wide windows): the list-detail strategy shows the grid and the
 *   detail side by side, with a placeholder until a movie is selected. Both are visible at once,
 *   so there is nothing to fly between and shared elements are turned off.
 *
 * The adaptive scenes API is still marked experimental, hence the opt-in.
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun PopMoviesApp(modifier: Modifier = Modifier) {
    // Saved across configuration changes and process death (the keys are @Serializable).
    val backStack = rememberNavBackStack(MoviesNavKey)

    val directive = calculatePaneScaffoldDirective(currentWindowAdaptiveInfoV2())
    val isTwoPane = directive.maxHorizontalPartitions > 1
    val listDetailStrategy = rememberListDetailSceneStrategy<NavKey>(directive = directive)
    // In a single pane every destination is its own scene, so moving between them runs the
    // NavDisplay transition that shared elements hook into.
    val sceneStrategies = remember(isTwoPane, listDetailStrategy) {
        if (isTwoPane) listOf(listDetailStrategy) else listOf(SinglePaneSceneStrategy<NavKey>())
    }

    Surface(modifier = modifier, color = MaterialTheme.colorScheme.background) {
        SharedTransitionLayout {
            CompositionLocalProvider(LocalSharedTransitionScope provides this.takeUnless { isTwoPane }) {
                NavDisplay(
                    backStack = backStack,
                    onBack = { backStack.removeLastOrNull() },
                    entryDecorators = listOf(
                        // Keeps each destination's rememberSaveable state (e.g. scroll position).
                        rememberSaveableStateHolderNavEntryDecorator(),
                        // Scopes ViewModels to their destination, cleared when it leaves the back stack.
                        rememberViewModelStoreNavEntryDecorator(),
                        // Lets the features declare shared elements (see SharedElement).
                        rememberAnimatedVisibilityScopeNavEntryDecorator(),
                    ),
                    sceneStrategies = sceneStrategies,
                    sharedTransitionScope = this,
                    transitionSpec = { fadeThrough() },
                    popTransitionSpec = { fadeThrough() },
                    predictivePopTransitionSpec = { fadeThrough() },
                    entryProvider = entryProvider {
                        moviesEntry(
                            onMovieClick = { movieId, title, posterUrl ->
                                backStack.showMovieDetail(MovieDetailNavKey(movieId, title, posterUrl))
                            },
                            selectedMovieId = { (backStack.lastOrNull() as? MovieDetailNavKey)?.movieId },
                            metadata = ListDetailSceneStrategy.listPane(
                                detailPlaceholder = { MovieDetailPlaceholder() },
                            ),
                        )
                        movieDetailEntry(
                            onBack = { backStack.removeLastOrNull() },
                            metadata = ListDetailSceneStrategy.detailPane(),
                        )
                    },
                )
            }
        }
    }
}

/**
 * Cross-fade between destinations. It stays out of the way of the shared poster, which carries
 * the sense of motion; a slide would compete with it.
 */
private fun fadeThrough(): ContentTransform =
    fadeIn(tween(SCREEN_FADE_MS)) togetherWith fadeOut(tween(SCREEN_FADE_MS))

/**
 * Hands each destination's enter/exit animation scope to the features through the design system.
 * Features can then declare shared elements without depending on Navigation 3 UI, whose scope
 * only exists inside NavDisplay (it would crash previews and UI tests).
 */
@Composable
private fun <T : Any> rememberAnimatedVisibilityScopeNavEntryDecorator(): NavEntryDecorator<T> = remember {
    NavEntryDecorator { entry ->
        CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides LocalNavAnimatedContentScope.current) {
            entry.Content()
        }
    }
}

/**
 * Shows the detail of a movie. Only one detail lives in the back stack at a time, so in two-pane
 * layouts selecting another movie replaces the detail pane instead of piling up screens that the
 * back button would have to go through.
 */
private fun NavBackStack<NavKey>.showMovieDetail(key: MovieDetailNavKey) {
    removeAll { it is MovieDetailNavKey }
    add(key)
}
