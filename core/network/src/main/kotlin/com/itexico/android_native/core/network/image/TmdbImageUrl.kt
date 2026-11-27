package com.itexico.android_native.core.network.image

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Widths offered by the TMDB image CDN, in pixels ([widthPx] is null for the original file).
 * The README suggests `w185` for phones, but current screens are much denser.
 */
enum class TmdbImageSize(val path: String, val widthPx: Int?) {
    W185("w185", 185),
    W342("w342", 342),
    W500("w500", 500),
    W780("w780", 780),
    ORIGINAL("original", null),
    ;

    companion object {
        /** Smallest width that covers [targetWidthPx], so the image is never stretched. */
        fun covering(targetWidthPx: Float): TmdbImageSize =
            entries.firstOrNull { size -> size.widthPx != null && size.widthPx >= targetWidthPx }
                ?: ORIGINAL
    }
}

/**
 * Builds image URLs from the relative paths returned by the API:
 * `https://image.tmdb.org/t/p/` + size + path, e.g. `.../t/p/w342/nBNZadXqJSdt05SHLqgT0HuC5Gm.jpg`.
 */
object TmdbImageUrl {

    // HTTPS instead of the README's http:// because Android blocks cleartext traffic by default.
    private const val BASE_URL = "https://image.tmdb.org/t/p/"

    /** Returns `null` when the movie has no image, so the UI can show a placeholder. */
    fun build(path: String?, size: TmdbImageSize): String? {
        if (path.isNullOrBlank()) return null
        return BASE_URL + size.path + "/" + path.removePrefix("/")
    }
}

/**
 * Image URLs sized for this device. Features use it in their mappers instead of hardcoding a width.
 *
 * Posters are requested with the smallest TMDB width that covers how big they are drawn on this
 * screen: sharp on dense screens without downloading (and keeping in memory) more than needed.
 * Every screen uses that same poster URL on purpose: the detail finds the grid's poster in Coil's
 * memory cache, so the shared element transition never waits for a download.
 */
@Singleton
class TmdbImageUrls(screenDensity: Float) {

    @Inject
    constructor(@ApplicationContext context: Context) : this(context.resources.displayMetrics.density)

    /** Width chosen for posters on this screen. */
    val posterSize: TmdbImageSize = TmdbImageSize.covering(POSTER_DISPLAY_WIDTH_DP * screenDensity)

    fun poster(path: String?): String? = TmdbImageUrl.build(path, posterSize)

    // Backdrops sit under a gradient and scrims, so w780 is enough even on large screens.
    fun backdrop(path: String?): String? = TmdbImageUrl.build(path, TmdbImageSize.W780)

    private companion object {
        /** About how wide a poster is drawn in the grid: two columns on a typical phone. */
        const val POSTER_DISPLAY_WIDTH_DP = 185f
    }
}
