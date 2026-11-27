package com.itexico.android_native.core.network.di

import android.content.Context
import coil3.ImageLoader
import coil3.disk.DiskCache
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.crossfade
import dagger.Lazy
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import okhttp3.OkHttpClient
import okio.Path.Companion.toOkioPath

/**
 * Provides the app's only Coil [ImageLoader], so image loading is configured in one place and
 * can be replaced in tests. The app registers it as Coil's singleton (see `PopMoviesApplication`),
 * which is the instance every `AsyncImage` uses: the UI doesn't need to know about it.
 */
@Module
@InstallIn(SingletonComponent::class)
internal object ImageLoaderModule {

    private const val DISK_CACHE_FOLDER = "tmdb_images"

    /**
     * Roughly 1,500 posters. The folder lives in the cache directory, which Android can clear
     * when the device runs out of space.
     */
    private const val DISK_CACHE_MAX_BYTES = 100L * 1024 * 1024

    @Provides
    @Singleton
    fun provideImageLoader(
        @ApplicationContext context: Context,
        // Lazy: the HTTP client is only built when the first image needs downloading.
        @BaseHttpClient httpClient: Lazy<OkHttpClient>,
    ): ImageLoader =
        ImageLoader.Builder(context)
            // The base client: shares pools with the API calls but never sends the API key.
            .components { add(OkHttpNetworkFetcherFactory(callFactory = { httpClient.get() })) }
            // The memory cache keeps Coil's default on purpose: it adapts to the device (20% of
            // the app's memory, 15% on low-RAM phones), which a fixed number would not.
            .diskCache {
                DiskCache.Builder()
                    .directory(context.cacheDir.resolve(DISK_CACHE_FOLDER).toOkioPath())
                    .maxSizeBytes(DISK_CACHE_MAX_BYTES)
                    .build()
            }
            // Images fade in when downloaded; memory cache hits appear instantly.
            .crossfade(true)
            .build()
}
