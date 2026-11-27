package com.itexico.android_native.feature.moviedetail.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Response of `/movie/{movie_id}`. Only the fields the app uses. */
@Serializable
internal data class MovieDetailDto(
    val id: Int,
    val title: String = "",
    @SerialName("original_title") val originalTitle: String = "",
    val overview: String = "",
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("backdrop_path") val backdropPath: String? = null,
    /** `yyyy-MM-dd`, or an empty string when unknown. */
    @SerialName("release_date") val releaseDate: String? = null,
    @SerialName("vote_average") val voteAverage: Double = 0.0,
    @SerialName("vote_count") val voteCount: Int = 0,
    /** Minutes; `0` or `null` when unknown. */
    val runtime: Int? = null,
    val genres: List<GenreDto> = emptyList(),
)

@Serializable
internal data class GenreDto(
    val id: Int,
    val name: String,
)
