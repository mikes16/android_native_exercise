package com.itexico.android_native.feature.moviedetail.data.mapper

import com.itexico.android_native.core.network.image.TmdbImageSize
import com.itexico.android_native.core.network.image.TmdbImageUrl
import com.itexico.android_native.feature.moviedetail.data.remote.dto.MovieDetailDto
import com.itexico.android_native.feature.moviedetail.domain.model.MovieDetail
import java.time.LocalDate
import java.time.format.DateTimeParseException

internal fun MovieDetailDto.toDomain(): MovieDetail = MovieDetail(
    id = id,
    title = title,
    // Some entries come without original title; the localized one is the best fallback.
    originalTitle = originalTitle.ifBlank { title },
    overview = overview.trim(),
    posterUrl = TmdbImageUrl.build(posterPath, TmdbImageSize.W342),
    backdropUrl = TmdbImageUrl.build(backdropPath, TmdbImageSize.W780),
    releaseDate = releaseDate.toLocalDateOrNull(),
    voteAverage = voteAverage,
    voteCount = voteCount,
    runtimeMinutes = runtime?.takeIf { it > 0 },
    genres = genres.map { it.name },
)

/** TMDB sends `""` for unreleased or incomplete entries; that must not crash the screen. */
private fun String?.toLocalDateOrNull(): LocalDate? {
    if (isNullOrBlank()) return null
    return try {
        LocalDate.parse(this)
    } catch (_: DateTimeParseException) {
        null
    }
}
