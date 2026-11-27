package com.itexico.android_native.feature.movies.di

import javax.inject.Qualifier

/**
 * Identifies this feature's DataStore. Hilt bindings are global, so a plain `DataStore<Preferences>`
 * would clash as soon as another feature provides its own.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
internal annotation class MoviesPreferences
