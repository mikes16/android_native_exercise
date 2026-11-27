package com.itexico.android_native.feature.movies.domain.repository

import com.itexico.android_native.feature.movies.domain.model.SortOrder
import kotlinx.coroutines.flow.Flow

/** The classification chosen by the user, persisted so it survives app restarts. */
internal interface SortOrderRepository {
    val sortOrder: Flow<SortOrder>

    suspend fun setSortOrder(sortOrder: SortOrder)
}
