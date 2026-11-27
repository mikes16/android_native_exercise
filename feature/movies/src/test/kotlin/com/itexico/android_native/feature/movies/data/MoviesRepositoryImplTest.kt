package com.itexico.android_native.feature.movies.data

import com.itexico.android_native.core.common.result.AppError
import com.itexico.android_native.core.common.result.AppResult
import com.itexico.android_native.core.network.image.TmdbImageUrls
import com.itexico.android_native.feature.movies.data.datasource.MoviesDataSource
import com.itexico.android_native.feature.movies.data.remote.dto.MovieDto
import com.itexico.android_native.feature.movies.data.remote.dto.MoviesPageDto
import com.itexico.android_native.feature.movies.data.repository.MoviesRepositoryImpl
import com.itexico.android_native.feature.movies.domain.model.Movie
import com.itexico.android_native.feature.movies.domain.model.MoviesPage
import com.itexico.android_native.feature.movies.domain.model.SortOrder
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.test.runTest

class MoviesRepositoryImplTest {

    // 1.5x density: posters resolve to w342, the size these expectations use.
    private val imageUrls = TmdbImageUrls(screenDensity = 1.5f)

    @Test
    fun `returns the mapped page from the data source`() = runTest {
        val dataSource = object : MoviesDataSource {
            override suspend fun getMovies(sortOrder: SortOrder, page: Int) = MoviesPageDto(
                page = page,
                totalPages = 3,
                results = listOf(MovieDto(id = 1, title = "Up")),
            )
        }

        val result = MoviesRepositoryImpl(dataSource, imageUrls).getMovies(SortOrder.TOP_RATED, page = 2)

        val page = assertIs<AppResult.Success<MoviesPage>>(result).data
        assertEquals(
            MoviesPage(
                movies = listOf(
                    Movie(id = 1, title = "Up", posterUrl = null, voteAverage = 0.0),
                ),
                page = 2,
                totalPages = 3,
            ),
            page,
        )
    }

    @Test
    fun `asks the data source for the requested order and page`() = runTest {
        val requests = mutableListOf<Pair<SortOrder, Int>>()
        val dataSource = object : MoviesDataSource {
            override suspend fun getMovies(sortOrder: SortOrder, page: Int): MoviesPageDto {
                requests += sortOrder to page
                return MoviesPageDto(page = page)
            }
        }

        MoviesRepositoryImpl(dataSource, imageUrls).getMovies(SortOrder.TOP_RATED, page = 4)

        assertEquals(listOf(SortOrder.TOP_RATED to 4), requests)
    }

    @Test
    fun `turns data source exceptions into domain errors`() = runTest {
        val dataSource = object : MoviesDataSource {
            override suspend fun getMovies(sortOrder: SortOrder, page: Int): MoviesPageDto =
                throw IOException("offline")
        }

        val result = MoviesRepositoryImpl(dataSource, imageUrls).getMovies(SortOrder.POPULAR, page = 1)

        assertEquals(AppResult.Failure(AppError.NoConnection), result)
    }
}
