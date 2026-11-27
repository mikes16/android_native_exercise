package com.itexico.android_native.feature.movies.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.itexico.android_native.feature.movies.data.local.DataStoreSortOrderRepository
import com.itexico.android_native.feature.movies.domain.model.SortOrder
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.rules.TemporaryFolder

class DataStoreSortOrderRepositoryTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun `defaults to popular when nothing was saved`() = runTest {
        val repository = createRepository()

        assertEquals(SortOrder.POPULAR, repository.sortOrder.first())
    }

    @Test
    fun `persists the selected order`() = runTest {
        val repository = createRepository()

        repository.setSortOrder(SortOrder.TOP_RATED)

        assertEquals(SortOrder.TOP_RATED, repository.sortOrder.first())
    }

    private fun TestScope.createRepository() = DataStoreSortOrderRepository(
        PreferenceDataStoreFactory.create(scope = backgroundScope) {
            temporaryFolder.newFile("test.preferences_pb")
        },
    )
}
