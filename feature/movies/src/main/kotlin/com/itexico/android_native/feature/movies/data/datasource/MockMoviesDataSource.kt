package com.itexico.android_native.feature.movies.data.datasource

import android.content.Context
import com.itexico.android_native.core.common.dispatcher.IoDispatcher
import com.itexico.android_native.feature.movies.data.remote.dto.MoviesPageDto
import com.itexico.android_native.feature.movies.domain.model.SortOrder
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/**
 * Serves real TMDB responses saved under `assets/mock/movies`. Used when no API key is configured,
 * so the app can be run and reviewed without creating a TMDB account.
 */
internal class MockMoviesDataSource @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val json: Json,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : MoviesDataSource {

    override suspend fun getMovies(sortOrder: SortOrder, page: Int): MoviesPageDto =
        withContext(ioDispatcher) {
            // Simulates network latency so the loading states can be seen with mock data too.
            delay(SIMULATED_LATENCY_MS)
            val mockPage = readPage(sortOrder)
            // The mocks contain a single page; asking for more behaves like the end of the list.
            if (page == mockPage.page) mockPage else mockPage.copy(page = page, results = emptyList())
        }

    private fun readPage(sortOrder: SortOrder): MoviesPageDto {
        val fileName = when (sortOrder) {
            SortOrder.POPULAR -> "popular.json"
            SortOrder.TOP_RATED -> "top_rated.json"
        }
        val content = context.assets.open("$ASSETS_FOLDER/$fileName").bufferedReader().use { it.readText() }
        return json.decodeFromString(content)
    }

    private companion object {
        // Prefixed with the feature name: assets of every module are merged into the same folder.
        const val ASSETS_FOLDER = "mock/movies"
        const val SIMULATED_LATENCY_MS = 600L
    }
}
