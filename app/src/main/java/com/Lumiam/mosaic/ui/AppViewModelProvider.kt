package com.Lumiam.mosaic.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.Lumiam.mosaic.MosaicApplication
import com.Lumiam.mosaic.di.AppContainer
import com.Lumiam.mosaic.domain.ItemStatus
import com.Lumiam.mosaic.domain.TabType
import com.Lumiam.mosaic.ui.home.HomeViewModel
import com.Lumiam.mosaic.ui.item.detail.ItemDetailViewModel
import com.Lumiam.mosaic.ui.item.edit.ItemEditViewModel
import com.Lumiam.mosaic.ui.item.list.ItemListViewModel

/** Builds ViewModels from the manual [AppContainer]. */
object AppViewModelProvider {

    val Factory = viewModelFactory {
        initializer {
            val container = container()
            HomeViewModel(
                tabs = container.tabRepository.observeTabs(),
                deletedItems = container.itemDeletions.deleted,
                restoreItem = { item -> container.itemDeletions.undo(item) },
            )
        }
    }

    fun itemList(tabId: String) = viewModelFactory {
        initializer {
            val container = container()
            ItemListViewModel(
                items = container.itemRepository.observeItems(tabId),
                onSetStatus = { id, status -> container.itemRepository.setStatus(id, status) },
                onDelete = { id -> container.itemDeletions.delete(id) },
            )
        }
    }

    fun itemDetail(itemId: String) = viewModelFactory {
        initializer {
            val container = container()
            ItemDetailViewModel(
                itemId = itemId,
                item = container.itemRepository.observeItem(itemId),
                tabTypeOf = { tabId -> container.tabRepository.getTab(tabId)?.type ?: TabType.CUSTOM },
                onSetStatus = { id, status: ItemStatus -> container.itemRepository.setStatus(id, status) },
                onDelete = { id -> container.itemDeletions.delete(id) },
            )
        }
    }

    fun itemEdit(tabId: String, itemId: String?) = viewModelFactory {
        initializer {
            val container = container()
            ItemEditViewModel(
                tabId = tabId,
                itemId = itemId,
                tabs = container.tabRepository,
                items = container.itemRepository,
            )
        }
    }
}

private fun CreationExtras.container(): AppContainer =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MosaicApplication).container
