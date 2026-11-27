package com.itexico.android_native.feature.moviedetail.data.remote

import com.itexico.android_native.feature.moviedetail.data.remote.dto.MovieDetailDto
import retrofit2.http.GET
import retrofit2.http.Path

/** TMDB endpoints used by this feature. The API key and language are added by core:network. */
internal interface MovieDetailApi {

    @GET("movie/{movie_id}")
    suspend fun getMovieDetail(@Path("movie_id") movieId: Int): MovieDetailDto
}
