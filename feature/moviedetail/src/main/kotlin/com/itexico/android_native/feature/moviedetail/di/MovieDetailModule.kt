package com.itexico.android_native.feature.moviedetail.di

import com.itexico.android_native.core.network.TmdbConfig
import com.itexico.android_native.feature.moviedetail.data.datasource.MockMovieDetailDataSource
import com.itexico.android_native.feature.moviedetail.data.datasource.MovieDetailDataSource
import com.itexico.android_native.feature.moviedetail.data.datasource.RemoteMovieDetailDataSource
import com.itexico.android_native.feature.moviedetail.data.remote.MovieDetailApi
import com.itexico.android_native.feature.moviedetail.data.repository.MovieDetailRepositoryImpl
import com.itexico.android_native.feature.moviedetail.domain.repository.MovieDetailRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Provider
import retrofit2.Retrofit
import retrofit2.create

/** Binds the domain contract of this feature to its data layer implementation. */
@Module
@InstallIn(SingletonComponent::class)
internal interface MovieDetailBindingsModule {

    @Binds
    fun bindMovieDetailRepository(impl: MovieDetailRepositoryImpl): MovieDetailRepository
}

@Module
@InstallIn(SingletonComponent::class)
internal object MovieDetailProvidersModule {

    @Provides
    fun provideMovieDetailApi(retrofit: Retrofit): MovieDetailApi = retrofit.create()

    /** Uses TMDB when an API key is configured and the bundled mocks otherwise. */
    @Provides
    fun provideMovieDetailDataSource(
        config: TmdbConfig,
        remote: Provider<RemoteMovieDetailDataSource>,
        mock: Provider<MockMovieDetailDataSource>,
    ): MovieDetailDataSource = if (config.hasApiKey) remote.get() else mock.get()
}
