package com.itexico.android_native.feature.movies.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.itexico.android_native.core.network.TmdbConfig
import com.itexico.android_native.feature.movies.data.datasource.MockMoviesDataSource
import com.itexico.android_native.feature.movies.data.datasource.MoviesDataSource
import com.itexico.android_native.feature.movies.data.datasource.RemoteMoviesDataSource
import com.itexico.android_native.feature.movies.data.local.DataStoreSortOrderRepository
import com.itexico.android_native.feature.movies.data.remote.MoviesApi
import com.itexico.android_native.feature.movies.data.repository.MoviesRepositoryImpl
import com.itexico.android_native.feature.movies.domain.repository.MoviesRepository
import com.itexico.android_native.feature.movies.domain.repository.SortOrderRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Provider
import javax.inject.Singleton
import retrofit2.Retrofit
import retrofit2.create

private val Context.moviesDataStore: DataStore<Preferences> by preferencesDataStore(name = "movies_preferences")

/** Binds the domain contracts of this feature to their data layer implementations. */
@Module
@InstallIn(SingletonComponent::class)
internal interface MoviesBindingsModule {

    @Binds
    fun bindMoviesRepository(impl: MoviesRepositoryImpl): MoviesRepository

    @Binds
    fun bindSortOrderRepository(impl: DataStoreSortOrderRepository): SortOrderRepository
}

@Module
@InstallIn(SingletonComponent::class)
internal object MoviesProvidersModule {

    @Provides
    fun provideMoviesApi(retrofit: Retrofit): MoviesApi = retrofit.create()

    /**
     * Uses TMDB when an API key is configured and the bundled mocks otherwise. `Provider` makes sure
     * only the selected implementation is ever created.
     */
    @Provides
    fun provideMoviesDataSource(
        config: TmdbConfig,
        remote: Provider<RemoteMoviesDataSource>,
        mock: Provider<MockMoviesDataSource>,
    ): MoviesDataSource = if (config.hasApiKey) remote.get() else mock.get()

    @Provides
    @Singleton
    @MoviesPreferences
    fun provideMoviesDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
        context.moviesDataStore
}
