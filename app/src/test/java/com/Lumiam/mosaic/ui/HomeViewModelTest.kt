package com.Lumiam.mosaic.ui

import com.Lumiam.mosaic.domain.Tab
import com.Lumiam.mosaic.domain.TabType
import com.Lumiam.mosaic.ui.home.HomeUiState
import com.Lumiam.mosaic.ui.home.HomeViewModel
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
class HomeViewModelTest {

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private val games = Tab("games", "Games", TabType.GAMES, "games", 0, true)
    private val books = Tab("books", "Books", TabType.BOOKS, "books", 1, true)

    @Test
    fun startsLoading_thenShowsTabs_thenReactsToChanges() = runTest {
        val source = MutableSharedFlow<List<Tab>>()
        val viewModel = HomeViewModel(source)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        assertEquals(HomeUiState.Loading, viewModel.uiState.value)

        source.emit(listOf(games, books))
        assertEquals(HomeUiState.Ready(listOf(games, books)), viewModel.uiState.value)

        source.emit(listOf(books))
        assertEquals(HomeUiState.Ready(listOf(books)), viewModel.uiState.value)
    }

    @Test
    fun emptyTabList_isNoTabs_notLoading() = runTest {
        val source = MutableSharedFlow<List<Tab>>()
        val viewModel = HomeViewModel(source)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        source.emit(emptyList())
        assertEquals(HomeUiState.NoTabs, viewModel.uiState.value)
    }
}
