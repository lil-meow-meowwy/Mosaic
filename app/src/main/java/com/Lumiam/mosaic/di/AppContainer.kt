package com.Lumiam.mosaic.di

import android.content.Context
import com.Lumiam.mosaic.data.local.MosaicDatabase
import com.Lumiam.mosaic.data.repository.FolderRepository
import com.Lumiam.mosaic.data.repository.ItemDeletions
import com.Lumiam.mosaic.data.repository.ItemRepository
import com.Lumiam.mosaic.data.repository.TabRepository

/** Holds app-wide singletons.*/
class AppContainer(private val context: Context) {

    val database: MosaicDatabase by lazy { MosaicDatabase.build(context) }

    val tabRepository: TabRepository by lazy { TabRepository(database.tabDao()) }
    val folderRepository: FolderRepository by lazy { FolderRepository(database.folderDao()) }
    val itemRepository: ItemRepository by lazy { ItemRepository(database.itemDao(), database.folderDao()) }
    val itemDeletions: ItemDeletions by lazy { ItemDeletions(itemRepository) }
}
