package com.itexico.android_native.feature.movies.data.mapper

import com.itexico.android_native.core.network.image.TmdbImageUrls
import com.itexico.android_native.feature.movies.data.remote.dto.MovieDto
import com.itexico.android_native.feature.movies.data.remote.dto.MoviesPageDto
import com.itexico.android_native.feature.movies.domain.model.Movie
import com.itexico.android_native.feature.movies.domain.model.MoviesPage

/** TMDB refuses pages above 500 for these endpoints even if `total_pages` reports more. */
internal const val TMDB_MAX_PAGES = 500

internal fun MoviesPageDto.toDomain(imageUrls: TmdbImageUrls): MoviesPage = MoviesPage(
    movies = results.map { it.toDomain(imageUrls) },
    page = page,
    totalPages = totalPages.coerceAtMost(TMDB_MAX_PAGES),
)

/** [imageUrls] picks the poster width that fits this device's screen. */
internal fun MovieDto.toDomain(imageUrls: TmdbImageUrls): Movie = Movie(
    id = id,
    title = title,
    posterUrl = imageUrls.poster(posterPath),
    voteAverage = voteAverage,
)
