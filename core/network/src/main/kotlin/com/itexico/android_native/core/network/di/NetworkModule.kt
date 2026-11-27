package com.itexico.android_native.core.network.di

import com.itexico.android_native.core.network.BuildConfig
import com.itexico.android_native.core.network.TmdbConfig
import com.itexico.android_native.core.network.interceptor.ApiKeyInterceptor
import com.itexico.android_native.core.network.interceptor.LanguageInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.util.concurrent.TimeUnit
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/**
 * Provides the HTTP stack: a base OkHttp client shared by every HTTP user, the TMDB client derived
 * from it, and a single Retrofit instance. Each feature creates its own service interface from
 * Retrofit, so endpoints stay inside the feature that uses them.
 */
@Module
@InstallIn(SingletonComponent::class)
internal object NetworkModule {

    private const val TMDB_BASE_URL = "https://api.themoviedb.org/3/"
    private const val TIMEOUT_SECONDS = 15L

    @Provides
    @Singleton
    fun provideTmdbConfig(): TmdbConfig =
        TmdbConfig(apiKey = BuildConfig.TMDB_API_KEY, baseUrl = TMDB_BASE_URL)

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        // The API returns many fields we don't use; new fields must not break the app.
        ignoreUnknownKeys = true
        // Treats `null` as "use the default value" for non-nullable properties with defaults.
        coerceInputValues = true
    }

    @Provides
    @Singleton
    @BaseHttpClient
    fun provideBaseOkHttpClient(): OkHttpClient =
        OkHttpClient.Builder()
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()

    @Provides
    @Singleton
    @TmdbHttpClient
    fun provideTmdbOkHttpClient(
        @BaseHttpClient baseClient: OkHttpClient,
        config: TmdbConfig,
    ): OkHttpClient =
        // newBuilder() shares the base client's connection and thread pools.
        baseClient.newBuilder()
            .addInterceptor(ApiKeyInterceptor(config.apiKey))
            .addInterceptor(LanguageInterceptor())
            .apply {
                if (BuildConfig.DEBUG) {
                    addInterceptor(
                        HttpLoggingInterceptor().apply {
                            level = HttpLoggingInterceptor.Level.BASIC
                            // Keeps the key out of Logcat.
                            redactQueryParams("api_key")
                        },
                    )
                }
            }
            .build()

    @Provides
    @Singleton
    fun provideRetrofit(
        config: TmdbConfig,
        @TmdbHttpClient okHttpClient: OkHttpClient,
        json: Json,
    ): Retrofit =
        Retrofit.Builder()
            .baseUrl(config.baseUrl)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
}
