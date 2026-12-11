package com.Lumiam.mosaic.ui.item

import com.Lumiam.mosaic.domain.Item
import com.Lumiam.mosaic.domain.ItemStatus
import com.Lumiam.mosaic.ui.item.list.ItemListUiState
import com.Lumiam.mosaic.ui.item.list.ItemListViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ItemListViewModelTest {

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun item(id: String) = Item(
        id = id, tabId = "games", folderIds = emptySet(), title = "Item $id", status = ItemStatus.PLANNED,
        rating = null, notes = "", coverUri = null, extras = emptyMap(),
        externalSource = null, externalId = null, createdAt = 1, updatedAt = 1,
    )

    @Test
    fun startsLoading_thenReady_includingEmpty() = runTest {
        val source = MutableSharedFlow<List<Item>>()
        val viewModel = ItemListViewModel(source, { _, _ -> }, { })
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        assertEquals(ItemListUiState.Loading, viewModel.uiState.value)

        source.emit(emptyList())
        assertEquals(ItemListUiState.Ready(emptyList()), viewModel.uiState.value)

        source.emit(listOf(item("a"), item("b")))
        assertEquals(ItemListUiState.Ready(listOf(item("a"), item("b"))), viewModel.uiState.value)
    }

    @Test
    fun setStatus_andDelete_areForwarded() = runTest {
        val statusChanges = mutableListOf<Pair<String, ItemStatus>>()
        val deleted = mutableListOf<String>()
        val viewModel = ItemListViewModel(
            items = MutableSharedFlow(),
            onSetStatus = { id, status -> statusChanges += id to status },
            onDelete = { id -> deleted += id },
        )

        viewModel.setStatus("a", ItemStatus.FINISHED)
        viewModel.delete("b")

        assertEquals(listOf("a" to ItemStatus.FINISHED), statusChanges)
        assertEquals(listOf("b"), deleted)
    }
}
