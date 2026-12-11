package com.Lumiam.mosaic.data.repository

import com.Lumiam.mosaic.domain.Item
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

/**
 * Deleting with undo. Any screen can delete through here; whoever shows the "Deleted - Undo"
 * snackbar (the home screen) collects [deleted]. Events wait in a channel until collected, so a
 * delete made on the detail screen is not lost while the home screen is off-screen.
 */
class ItemDeletions(private val items: ItemRepository) {
    private val events = Channel<Item>(Channel.UNLIMITED)

    /** Each deleted item exactly once, in order. */
    val deleted: Flow<Item> = events.receiveAsFlow()

    suspend fun delete(id: String) {
        val item = items.getItem(id) ?: return
        items.delete(id)
        events.send(item)
    }

    /** Returns false if the item could not be restored. */
    suspend fun undo(item: Item): Boolean = items.restore(item)
}
