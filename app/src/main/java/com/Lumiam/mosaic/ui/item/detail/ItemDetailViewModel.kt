package com.Lumiam.mosaic.ui.item.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Lumiam.mosaic.domain.Item
import com.Lumiam.mosaic.domain.ItemStatus
import com.Lumiam.mosaic.domain.TabType
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ItemDetailUiState {
    data object Loading : ItemDetailUiState

    /** The item does not exist (any more). */
    data object NotFound : ItemDetailUiState

    data class Found(val item: Item, val tabType: TabType) : ItemDetailUiState
}

class ItemDetailViewModel(
    private val itemId: String,
    item: Flow<Item?>,
    private val tabTypeOf: suspend (tabId: String) -> TabType,
    private val onSetStatus: suspend (itemId: String, status: ItemStatus) -> Unit,
    private val onDelete: suspend (itemId: String) -> Unit,
) : ViewModel() {

    private val deleting = MutableStateFlow(false)

    val uiState: StateFlow<ItemDetailUiState> = combine(item, deleting) { current, isDeleting ->
        when {
            current != null -> ItemDetailUiState.Found(current, tabTypeOf(current.tabId))
            // Between the delete finishing and the screen closing, don't flash "not found".
            isDeleting -> ItemDetailUiState.Loading
            else -> ItemDetailUiState.NotFound
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ItemDetailUiState.Loading)

    private val deletedEvents = Channel<Unit>(Channel.BUFFERED)

    /** Emits once the item has been deleted, so the screen can close. */
    val deleted: Flow<Unit> = deletedEvents.receiveAsFlow()

    fun setStatus(status: ItemStatus) {
        viewModelScope.launch { onSetStatus(itemId, status) }
    }

    fun delete() {
        if (deleting.value) return
        deleting.value = true
        viewModelScope.launch {
            onDelete(itemId)
            deletedEvents.send(Unit)
        }
    }
}
