package com.itexico.android_native.feature.moviedetail.data

import com.itexico.android_native.core.network.image.TmdbImageUrls
import com.itexico.android_native.feature.moviedetail.data.mapper.toDomain
import com.itexico.android_native.feature.moviedetail.data.remote.dto.MovieDetailDto
import java.io.File
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.serialization.json.Json

/**
 * The mock data is written by hand, so this guards it: if it stops matching the DTOs or misses a
 * field the screen shows, the build fails instead of the app showing empty values.
 */
class MockMovieDetailJsonTest {

    // 1.5x density: posters resolve to w342, the size these expectations use.
    private val imageUrls = TmdbImageUrls(screenDensity = 1.5f)

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `bundled mock details are complete`() {
        // Local unit tests run with the module folder as working directory.
        val content = File("src/main/assets/mock/moviedetail/movies.json").readText()

        val movies = json.decodeFromString<List<MovieDetailDto>>(content).map { it.toDomain(imageUrls) }

        assertTrue(movies.isNotEmpty())
        assertTrue(movies.map { it.id }.toSet().size == movies.size, "Duplicated ids in the mock")
        movies.forEach { movie ->
            assertTrue(movie.overview.isNotBlank(), "${movie.title} has no synopsis")
            assertNotNull(movie.releaseDate, "${movie.title} has no release date")
            assertNotNull(movie.runtimeMinutes, "${movie.title} has no runtime")
            assertNotNull(movie.posterUrl, "${movie.title} has no poster")
        }
    }
}
