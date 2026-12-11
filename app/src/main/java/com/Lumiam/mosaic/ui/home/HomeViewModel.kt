package com.Lumiam.mosaic.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Lumiam.mosaic.domain.Item
import com.Lumiam.mosaic.domain.Tab
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface HomeUiState {
    /** The database has not delivered the tab list yet. */
    data object Loading : HomeUiState

    /** The user has no tabs (all deleted). */
    data object NoTabs : HomeUiState

    data class Ready(val tabs: List<Tab>) : HomeUiState
}

class HomeViewModel(
    tabs: Flow<List<Tab>>,
    /** Items deleted anywhere in the app; each one is offered for undo via a snackbar. */
    val deletedItems: Flow<Item> = emptyFlow(),
    private val restoreItem: suspend (Item) -> Unit = {},
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = tabs
        .map { list -> if (list.isEmpty()) HomeUiState.NoTabs else HomeUiState.Ready(list) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState.Loading)

    fun undoDelete(item: Item) {
        viewModelScope.launch { restoreItem(item) }
    }
}

/** Which tabs get their own bar item and which are tucked behind "More". */
data class TabBarModel(val visible: List<Tab>, val overflow: List<Tab>)

/**
 * A Material navigation bar fits [maxItems] items. With more tabs than that, the last slot becomes
 * a "More" item, so only `maxItems - 1` tabs stay visible.
 */
fun buildTabBarModel(tabs: List<Tab>, maxItems: Int = 5): TabBarModel {
    require(maxItems >= 2) { "maxItems must leave room for a More item" }
    return if (tabs.size <= maxItems) {
        TabBarModel(visible = tabs, overflow = emptyList())
    } else {
        TabBarModel(visible = tabs.take(maxItems - 1), overflow = tabs.drop(maxItems - 1))
    }
}
