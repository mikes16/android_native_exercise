package com.itexico.android_native.feature.moviedetail.data

import com.itexico.android_native.core.network.image.TmdbImageUrls
import com.itexico.android_native.feature.moviedetail.data.mapper.toDomain
import com.itexico.android_native.feature.moviedetail.data.remote.dto.GenreDto
import com.itexico.android_native.feature.moviedetail.data.remote.dto.MovieDetailDto
import com.itexico.android_native.feature.moviedetail.domain.model.MovieDetail
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MovieDetailMapperTest {

    // 1.5x density: posters resolve to w342, the size these expectations use.
    private val imageUrls = TmdbImageUrls(screenDensity = 1.5f)

    @Test
    fun `maps every field the detail screen needs`() {
        val dto = MovieDetailDto(
            id = 129,
            title = "Spirited Away",
            originalTitle = "千と千尋の神隠し",
            overview = "  A girl wanders into a world of spirits.  ",
            posterPath = "/poster.jpg",
            backdropPath = "/backdrop.jpg",
            releaseDate = "2001-07-20",
            voteAverage = 8.5,
            voteCount = 17000,
            runtime = 125,
            genres = listOf(GenreDto(16, "Animation"), GenreDto(14, "Fantasy")),
        )

        assertEquals(
            MovieDetail(
                id = 129,
                title = "Spirited Away",
                originalTitle = "千と千尋の神隠し",
                overview = "A girl wanders into a world of spirits.",
                posterUrl = "https://image.tmdb.org/t/p/w342/poster.jpg",
                backdropUrl = "https://image.tmdb.org/t/p/w780/backdrop.jpg",
                releaseDate = LocalDate.of(2001, 7, 20),
                voteAverage = 8.5,
                voteCount = 17000,
                runtimeMinutes = 125,
                genres = listOf("Animation", "Fantasy"),
            ),
            dto.toDomain(imageUrls),
        )
    }

    @Test
    fun `unknown or malformed release dates become null`() {
        assertNull(MovieDetailDto(id = 1, releaseDate = "").toDomain(imageUrls).releaseDate)
        assertNull(MovieDetailDto(id = 1, releaseDate = null).toDomain(imageUrls).releaseDate)
        assertNull(MovieDetailDto(id = 1, releaseDate = "2001-13-45").toDomain(imageUrls).releaseDate)
    }

    @Test
    fun `a zero runtime means unknown`() {
        assertNull(MovieDetailDto(id = 1, runtime = 0).toDomain(imageUrls).runtimeMinutes)
    }

    @Test
    fun `falls back to the title when the original title is missing`() {
        assertEquals("Up", MovieDetailDto(id = 1, title = "Up", originalTitle = "").toDomain(imageUrls).originalTitle)
    }
}
