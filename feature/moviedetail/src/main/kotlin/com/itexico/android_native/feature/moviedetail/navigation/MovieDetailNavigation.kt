package com.itexico.android_native.feature.moviedetail.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.itexico.android_native.feature.moviedetail.presentation.MovieDetailRoute
import kotlinx.serialization.Serializable

/*
 * Public API of the feature. Everything else in this module is `internal`.
 */

/**
 * Destination of the detail screen. Only the id travels through navigation: the feature loads
 * the rest itself, so it never depends on the models of the screen that opened it.
 */
@Serializable
data class MovieDetailNavKey(val movieId: Int) : NavKey

/**
 * Registers the detail screen in the host's navigation graph.
 *
 * @param onBack invoked by the top bar's back button.
 * @param metadata scene metadata chosen by the host, e.g. to place it in a detail pane.
 */
fun EntryProviderScope<NavKey>.movieDetailEntry(
    onBack: () -> Unit,
    metadata: Map<String, Any> = emptyMap(),
) {
    entry<MovieDetailNavKey>(metadata = metadata) { key ->
        MovieDetailRoute(movieId = key.movieId, onBack = onBack)
    }
}
