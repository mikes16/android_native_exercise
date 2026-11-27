package com.itexico.android_native.feature.moviedetail.data.datasource

import android.content.Context
import com.itexico.android_native.core.common.dispatcher.IoDispatcher
import com.itexico.android_native.feature.moviedetail.data.remote.dto.MovieDetailDto
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response

/**
 * Serves the details of the movies bundled under `assets/mock/moviedetail`. Used when no API key
 * is configured. Unknown ids fail with HTTP 404, exactly like the real API.
 */
internal class MockMovieDetailDataSource @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val json: Json,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : MovieDetailDataSource {

    override suspend fun getMovieDetail(movieId: Int): MovieDetailDto =
        withContext(ioDispatcher) {
            // Simulates network latency so the loading state can be seen with mock data too.
            delay(SIMULATED_LATENCY_MS)
            readMovies().firstOrNull { it.id == movieId }
                ?: throw HttpException(Response.error<Unit>(404, "".toResponseBody()))
        }

    private fun readMovies(): List<MovieDetailDto> {
        val content = context.assets.open(MOCK_FILE).bufferedReader().use { it.readText() }
        return json.decodeFromString(content)
    }

    private companion object {
        // Prefixed with the feature name: assets of every module are merged into the same folder.
        const val MOCK_FILE = "mock/moviedetail/movies.json"
        const val SIMULATED_LATENCY_MS = 400L
    }
}
