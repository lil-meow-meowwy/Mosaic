package com.Lumiam.mosaic.ui.item

import com.Lumiam.mosaic.domain.Item
import com.Lumiam.mosaic.domain.ItemStatus
import com.Lumiam.mosaic.domain.TabType
import com.Lumiam.mosaic.ui.item.detail.ItemDetailUiState
import com.Lumiam.mosaic.ui.item.detail.ItemDetailViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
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
class ItemDetailViewModelTest {

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private val hades = Item(
        id = "i1", tabId = "games", folderIds = emptySet(), title = "Hades", status = ItemStatus.PLANNED,
        rating = null, notes = "", coverUri = null, extras = emptyMap(),
        externalSource = null, externalId = null, createdAt = 1, updatedAt = 1,
    )

    private fun viewModel(
        source: MutableStateFlow<Item?>,
        onSetStatus: suspend (String, ItemStatus) -> Unit = { _, _ -> },
        onDelete: suspend (String) -> Unit = { source.value = null },
    ) = ItemDetailViewModel(
        itemId = "i1",
        item = source,
        tabTypeOf = { TabType.GAMES },
        onSetStatus = onSetStatus,
        onDelete = onDelete,
    )

    @Test
    fun foundItem_comesWithItsTabType() = runTest {
        val vm = viewModel(MutableStateFlow(hades))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        assertEquals(ItemDetailUiState.Found(hades, TabType.GAMES), vm.uiState.value)
    }

    @Test
    fun missingItem_isNotFound() = runTest {
        val vm = viewModel(MutableStateFlow(null))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        assertEquals(ItemDetailUiState.NotFound, vm.uiState.value)
    }

    @Test
    fun setStatus_isForwarded() = runTest {
        val calls = mutableListOf<Pair<String, ItemStatus>>()
        val vm = viewModel(MutableStateFlow(hades), onSetStatus = { id, s -> calls += id to s })
        vm.setStatus(ItemStatus.FINISHED)
        assertEquals(listOf("i1" to ItemStatus.FINISHED), calls)
    }

    @Test
    fun delete_emitsDeleted_andNeverShowsNotFound() = runTest {
        val source = MutableStateFlow<Item?>(hades)
        val vm = viewModel(source)
        val states = mutableListOf<ItemDetailUiState>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect { states += it } }

        vm.delete()

        vm.deleted.first()
        assertEquals(false, states.contains(ItemDetailUiState.NotFound))
        assertEquals(ItemDetailUiState.Loading, vm.uiState.value)
    }
}
