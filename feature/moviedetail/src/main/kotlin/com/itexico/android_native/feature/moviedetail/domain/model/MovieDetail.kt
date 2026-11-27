package com.itexico.android_native.feature.moviedetail.domain.model

import java.time.LocalDate

/** Everything the detail screen shows about a movie. */
internal data class MovieDetail(
    val id: Int,
    val title: String,
    val originalTitle: String,
    val overview: String,
    val posterUrl: String?,
    val backdropUrl: String?,
    val releaseDate: LocalDate?,
    /** Average user rating, from 0 to 10. */
    val voteAverage: Double,
    val voteCount: Int,
    val runtimeMinutes: Int?,
    val genres: List<String>,
)
