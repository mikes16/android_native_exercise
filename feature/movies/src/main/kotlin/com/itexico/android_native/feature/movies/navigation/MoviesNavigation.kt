package com.itexico.android_native.feature.movies.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.itexico.android_native.feature.movies.presentation.MoviesRoute
import kotlinx.serialization.Serializable

/*
 * Public API of the feature. Everything else in this module is `internal`, so other teams can
 * only interact with it through these declarations.
 */

/** Destination of the movie grid, the start screen of the app. */
@Serializable
data object MoviesNavKey : NavKey

/**
 * Registers the movie grid in the host's navigation graph.
 *
 * The feature does not know what happens when a movie is clicked: the host decides through
 * [onMovieClick]. That is what keeps this module independent from the detail feature.
 *
 * @param selectedMovieId movie currently shown next to the grid (two-pane layouts), highlighted.
 * @param metadata scene metadata chosen by the host, e.g. to place the grid in a list pane.
 */
fun EntryProviderScope<NavKey>.moviesEntry(
    onMovieClick: (movieId: Int) -> Unit,
    selectedMovieId: () -> Int? = { null },
    metadata: Map<String, Any> = emptyMap(),
) {
    entry<MoviesNavKey>(metadata = metadata) {
        MoviesRoute(onMovieClick = onMovieClick, selectedMovieId = selectedMovieId())
    }
}
