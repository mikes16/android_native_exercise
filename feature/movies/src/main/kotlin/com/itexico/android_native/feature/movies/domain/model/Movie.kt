package com.itexico.android_native.feature.movies.domain.model

/** A movie as shown in the grid. Only what this feature needs; the detail feature has its own model. */
internal data class Movie(
    val id: Int,
    val title: String,
    val posterUrl: String?,
    val voteAverage: Double,
)
