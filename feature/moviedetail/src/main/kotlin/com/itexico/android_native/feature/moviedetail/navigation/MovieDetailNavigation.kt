package com.itexico.android_native.feature.moviedetail.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.itexico.android_native.feature.moviedetail.presentation.MovieDetailPreview
import com.itexico.android_native.feature.moviedetail.presentation.MovieDetailRoute
import kotlinx.serialization.Serializable

/*
 * Public API of the feature. Everything else in this module is `internal`.
 */

/**
 * Destination of the detail screen. The id is all the feature needs: it loads the rest itself,
 * so it never depends on the models of the screen that opened it.
 *
 * [title] and [posterUrl] are an optional preview of what the opener already shows. With them the
 * detail draws the poster and title immediately, which is what lets the poster fly in with a
 * shared element transition instead of appearing after the request finishes.
 */
@Serializable
data class MovieDetailNavKey(
    val movieId: Int,
    val title: String? = null,
    val posterUrl: String? = null,
) : NavKey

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
        MovieDetailRoute(
            movieId = key.movieId,
            preview = MovieDetailPreview(title = key.title, posterUrl = key.posterUrl),
            onBack = onBack,
        )
    }
}
