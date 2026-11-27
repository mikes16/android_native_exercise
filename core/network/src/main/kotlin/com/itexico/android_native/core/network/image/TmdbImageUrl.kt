package com.itexico.android_native.core.network.image

/**
 * Widths offered by the TMDB image CDN. The README suggests `w185` for phones, but current
 * devices have much denser screens, so features pick the size based on how big the image is drawn.
 */
enum class TmdbImageSize(val path: String) {
    W185("w185"),
    W342("w342"),
    W500("w500"),
    W780("w780"),
    ORIGINAL("original"),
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
