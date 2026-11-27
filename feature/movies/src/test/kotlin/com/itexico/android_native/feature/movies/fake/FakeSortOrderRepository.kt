package com.itexico.android_native.feature.movies.fake

import com.itexico.android_native.feature.movies.domain.model.SortOrder
import com.itexico.android_native.feature.movies.domain.repository.SortOrderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

internal class FakeSortOrderRepository(initial: SortOrder = SortOrder.POPULAR) : SortOrderRepository {

    private val state = MutableStateFlow(initial)

    override val sortOrder: Flow<SortOrder> = state

    override suspend fun setSortOrder(sortOrder: SortOrder) {
        state.value = sortOrder
    }
}
