package com.itexico.android_native.feature.movies.data.remote

import com.itexico.android_native.feature.movies.data.remote.dto.MoviesPageDto
import retrofit2.http.GET
import retrofit2.http.Query

/** TMDB endpoints used by this feature. The API key and language are added by core:network. */
internal interface MoviesApi {

    @GET("movie/popular")
    suspend fun getPopularMovies(@Query("page") page: Int): MoviesPageDto

    @GET("movie/top_rated")
    suspend fun getTopRatedMovies(@Query("page") page: Int): MoviesPageDto
}
