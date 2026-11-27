package com.itexico.android_native.core.network.di

import javax.inject.Qualifier

/**
 * Plain OkHttp client with the app-wide settings (timeouts) and no API specific interceptors.
 * Every HTTP user derives from it with `newBuilder()`, so they all share one connection pool and
 * one thread pool. Image downloads use it as is: they must never carry the TMDB API key.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
internal annotation class BaseHttpClient

/** Client for the TMDB API: the base client plus the API key, language and logging interceptors. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
internal annotation class TmdbHttpClient
