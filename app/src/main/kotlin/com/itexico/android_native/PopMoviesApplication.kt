package com.itexico.android_native

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import dagger.Lazy
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/**
 * Entry point of the Hilt dependency graph, which aggregates the modules of every feature.
 *
 * It is also the bridge between Hilt and Coil: every `AsyncImage` asks Coil for its singleton
 * [ImageLoader], and Coil asks this class to create it. Returning the instance from the Hilt graph
 * (configured in `core:network`) gives the whole app one shared, configured loader without passing
 * it through the UI.
 */
@HiltAndroidApp
class PopMoviesApplication : Application(), SingletonImageLoader.Factory {

    // Lazy: the loader is only built when the first image is requested, not at app startup.
    @Inject
    lateinit var imageLoader: Lazy<ImageLoader>

    override fun newImageLoader(context: PlatformContext): ImageLoader = imageLoader.get()
}
