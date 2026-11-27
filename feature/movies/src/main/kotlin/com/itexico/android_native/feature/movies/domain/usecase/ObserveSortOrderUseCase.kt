package com.itexico.android_native.feature.movies.domain.usecase

import com.itexico.android_native.feature.movies.domain.model.SortOrder
import com.itexico.android_native.feature.movies.domain.repository.SortOrderRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

/** Emits the persisted sort order and every later change. */
internal class ObserveSortOrderUseCase @Inject constructor(
    private val repository: SortOrderRepository,
) {
    operator fun invoke(): Flow<SortOrder> = repository.sortOrder
}
