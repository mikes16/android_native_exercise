package com.itexico.android_native.feature.movies.domain.usecase

import com.itexico.android_native.feature.movies.domain.model.SortOrder
import com.itexico.android_native.feature.movies.domain.repository.SortOrderRepository
import javax.inject.Inject

/** Persists the sort order chosen by the user. */
internal class UpdateSortOrderUseCase @Inject constructor(
    private val repository: SortOrderRepository,
) {
    suspend operator fun invoke(sortOrder: SortOrder) = repository.setSortOrder(sortOrder)
}
