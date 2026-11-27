package com.itexico.android_native.feature.movies.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.itexico.android_native.feature.movies.di.MoviesPreferences
import com.itexico.android_native.feature.movies.domain.model.SortOrder
import com.itexico.android_native.feature.movies.domain.repository.SortOrderRepository
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/**
 * Persists the sort order with Jetpack DataStore (asynchronous and main-safe, unlike
 * SharedPreferences). Values are stored with explicit keys instead of enum names, so renaming an
 * enum constant never breaks what users already saved.
 */
internal class DataStoreSortOrderRepository @Inject constructor(
    @param:MoviesPreferences private val dataStore: DataStore<Preferences>,
) : SortOrderRepository {

    override val sortOrder: Flow<SortOrder> = dataStore.data
        // A corrupted or unreadable file must not crash the app: fall back to the default order.
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .map { preferences -> preferences[SORT_ORDER_KEY].toSortOrder() }
        .distinctUntilChanged()

    override suspend fun setSortOrder(sortOrder: SortOrder) {
        dataStore.edit { preferences -> preferences[SORT_ORDER_KEY] = sortOrder.toStoredValue() }
    }

    private fun SortOrder.toStoredValue(): String = when (this) {
        SortOrder.POPULAR -> POPULAR_VALUE
        SortOrder.TOP_RATED -> TOP_RATED_VALUE
    }

    private fun String?.toSortOrder(): SortOrder = when (this) {
        TOP_RATED_VALUE -> SortOrder.TOP_RATED
        else -> SortOrder.POPULAR
    }

    private companion object {
        val SORT_ORDER_KEY = stringPreferencesKey("sort_order")
        const val POPULAR_VALUE = "popular"
        const val TOP_RATED_VALUE = "top_rated"
    }
}
