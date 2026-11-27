package com.itexico.android_native.feature.movies.data

import com.itexico.android_native.core.network.image.TmdbImageUrls
import com.itexico.android_native.feature.movies.data.mapper.TMDB_MAX_PAGES
import com.itexico.android_native.feature.movies.data.mapper.toDomain
import com.itexico.android_native.feature.movies.data.remote.dto.MovieDto
import com.itexico.android_native.feature.movies.data.remote.dto.MoviesPageDto
import com.itexico.android_native.feature.movies.domain.model.Movie
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class MovieMapperTest {

    // 1.5x density: posters resolve to w342, the size these expectations use.
    private val imageUrls = TmdbImageUrls(screenDensity = 1.5f)

    @Test
    fun `maps a movie building the full poster url`() {
        val dto = MovieDto(id = 157336, title = "Interstellar", posterPath = "/poster.jpg", voteAverage = 8.4)

        assertEquals(
            Movie(
                id = 157336,
                title = "Interstellar",
                posterUrl = "https://image.tmdb.org/t/p/w342/poster.jpg",
                voteAverage = 8.4,
            ),
            dto.toDomain(imageUrls),
        )
    }

    @Test
    fun `movies without poster get a null url`() {
        assertNull(MovieDto(id = 1, posterPath = null).toDomain(imageUrls).posterUrl)
    }

    @Test
    fun `caps total pages to the maximum TMDB serves`() {
        val page = MoviesPageDto(page = TMDB_MAX_PAGES, totalPages = 47_000).toDomain(imageUrls)

        assertEquals(TMDB_MAX_PAGES, page.totalPages)
        assertFalse(page.hasNextPage)
    }
}
