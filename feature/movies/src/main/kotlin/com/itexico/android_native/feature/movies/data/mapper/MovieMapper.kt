package com.itexico.android_native.feature.movies.data.mapper

import com.itexico.android_native.core.network.image.TmdbImageSize
import com.itexico.android_native.core.network.image.TmdbImageUrl
import com.itexico.android_native.feature.movies.data.remote.dto.MovieDto
import com.itexico.android_native.feature.movies.data.remote.dto.MoviesPageDto
import com.itexico.android_native.feature.movies.domain.model.Movie
import com.itexico.android_native.feature.movies.domain.model.MoviesPage

/** TMDB refuses pages above 500 for these endpoints even if `total_pages` reports more. */
internal const val TMDB_MAX_PAGES = 500

internal fun MoviesPageDto.toDomain(): MoviesPage = MoviesPage(
    movies = results.map { it.toDomain() },
    page = page,
    totalPages = totalPages.coerceAtMost(TMDB_MAX_PAGES),
)

// w342 keeps posters sharp in a two column grid on high density screens.
internal fun MovieDto.toDomain(): Movie = Movie(
    id = id,
    title = title,
    posterUrl = TmdbImageUrl.build(posterPath, TmdbImageSize.W342),
    voteAverage = voteAverage,
)
