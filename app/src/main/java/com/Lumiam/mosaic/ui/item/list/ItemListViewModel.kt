package com.Lumiam.mosaic.ui.item.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Lumiam.mosaic.domain.Item
import com.Lumiam.mosaic.domain.ItemStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ItemListUiState {
    data object Loading : ItemListUiState

    /** [items] may be empty: that is the empty state. */
    data class Ready(val items: List<Item>) : ItemListUiState
}

class ItemListViewModel(
    items: Flow<List<Item>>,
    private val onSetStatus: suspend (itemId: String, status: ItemStatus) -> Unit,
    private val onDelete: suspend (itemId: String) -> Unit,
) : ViewModel() {

    val uiState: StateFlow<ItemListUiState> = items
        .map<List<Item>, ItemListUiState> { ItemListUiState.Ready(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ItemListUiState.Loading)

    fun setStatus(itemId: String, status: ItemStatus) {
        viewModelScope.launch { onSetStatus(itemId, status) }
    }

    fun delete(itemId: String) {
        viewModelScope.launch { onDelete(itemId) }
    }
}
