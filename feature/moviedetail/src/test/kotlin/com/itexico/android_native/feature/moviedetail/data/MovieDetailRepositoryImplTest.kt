package com.itexico.android_native.feature.moviedetail.data

import com.itexico.android_native.core.common.result.AppError
import com.itexico.android_native.core.common.result.AppResult
import com.itexico.android_native.core.network.image.TmdbImageUrls
import com.itexico.android_native.feature.moviedetail.data.datasource.MovieDetailDataSource
import com.itexico.android_native.feature.moviedetail.data.remote.dto.MovieDetailDto
import com.itexico.android_native.feature.moviedetail.data.repository.MovieDetailRepositoryImpl
import com.itexico.android_native.feature.moviedetail.domain.model.MovieDetail
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response

class MovieDetailRepositoryImplTest {

    // 1.5x density: posters resolve to w342, the size these expectations use.
    private val imageUrls = TmdbImageUrls(screenDensity = 1.5f)

    @Test
    fun `returns the mapped detail of the requested movie`() = runTest {
        val dataSource = object : MovieDetailDataSource {
            override suspend fun getMovieDetail(movieId: Int) = MovieDetailDto(id = movieId, title = "Coco")
        }

        val result = MovieDetailRepositoryImpl(dataSource, imageUrls).getMovieDetail(354912)

        val movie = assertIs<AppResult.Success<MovieDetail>>(result).data
        assertEquals(354912, movie.id)
        assertEquals("Coco", movie.title)
    }

    @Test
    fun `an unknown movie fails with NotFound`() = runTest {
        val dataSource = object : MovieDetailDataSource {
            override suspend fun getMovieDetail(movieId: Int): MovieDetailDto =
                throw HttpException(Response.error<Unit>(404, "".toResponseBody()))
        }

        val result = MovieDetailRepositoryImpl(dataSource, imageUrls).getMovieDetail(-1)

        assertEquals(AppResult.Failure(AppError.NotFound), result)
    }
}
