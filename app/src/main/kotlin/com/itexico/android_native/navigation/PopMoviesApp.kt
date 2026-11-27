package com.itexico.android_native.navigation

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.itexico.android_native.feature.moviedetail.navigation.MovieDetailNavKey
import com.itexico.android_native.feature.moviedetail.navigation.movieDetailEntry
import com.itexico.android_native.feature.movies.navigation.MoviesNavKey
import com.itexico.android_native.feature.movies.navigation.moviesEntry

/**
 * Navigation graph of the app, built with Navigation 3: the back stack is a plain list of keys
 * owned by the app, and each feature contributes its destinations through an entry function.
 *
 * This is the only place that knows about more than one feature. It connects them: a click in the
 * grid pushes the detail key. Features never import each other.
 *
 * The list-detail scene strategy adapts the layout to the window: on phones in portrait each
 * destination fills the screen; on tablets and wide windows the grid and the detail are shown
 * side by side, with a placeholder until a movie is selected (tablet mockup). The adaptive
 * scenes API is still marked experimental, hence the opt-in.
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun PopMoviesApp(modifier: Modifier = Modifier) {
    // Saved across configuration changes and process death (the keys are @Serializable).
    val backStack = rememberNavBackStack(MoviesNavKey)
    val listDetailStrategy = rememberListDetailSceneStrategy<NavKey>()

    Surface(modifier = modifier, color = MaterialTheme.colorScheme.background) {
        NavDisplay(
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            entryDecorators = listOf(
                // Keeps each destination's rememberSaveable state (e.g. scroll position).
                rememberSaveableStateHolderNavEntryDecorator(),
                // Scopes ViewModels to their destination, cleared when it leaves the back stack.
                rememberViewModelStoreNavEntryDecorator(),
            ),
            sceneStrategies = listOf(listDetailStrategy),
            entryProvider = entryProvider {
                moviesEntry(
                    onMovieClick = { movieId -> backStack.showMovieDetail(movieId) },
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

/**
 * Shows the detail of [movieId]. Only one detail lives in the back stack at a time, so in
 * two-pane layouts selecting another movie replaces the detail pane instead of piling up screens
 * that the back button would have to go through.
 */
private fun NavBackStack<NavKey>.showMovieDetail(movieId: Int) {
    removeAll { it is MovieDetailNavKey }
    add(MovieDetailNavKey(movieId))
}
