package com.Lumiam.mosaic.data.repository

import android.database.sqlite.SQLiteConstraintException
import com.Lumiam.mosaic.data.local.dao.FolderDao
import com.Lumiam.mosaic.data.local.dao.ItemDao
import com.Lumiam.mosaic.data.local.entity.ItemFolderCrossRef
import com.Lumiam.mosaic.data.local.entity.toDomain
import com.Lumiam.mosaic.data.local.entity.toEntity
import com.Lumiam.mosaic.domain.Item
import com.Lumiam.mosaic.domain.ItemStatus
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ItemRepository(
    private val itemDao: ItemDao,
    private val folderDao: FolderDao,
    private val now: () -> Long = System::currentTimeMillis,
    private val newId: () -> String = { UUID.randomUUID().toString() },
) {
    /** Items of a tab, newest-updated first. Pass [folderId] to restrict to one folder. */
    fun observeItems(tabId: String, folderId: String? = null): Flow<List<Item>> {
        val source = if (folderId == null) itemDao.observeByTab(tabId) else itemDao.observeByFolder(folderId)
        return source.map { list -> list.map { it.toDomain() } }
    }

    fun observeItem(id: String): Flow<Item?> = itemDao.observeById(id).map { it?.toDomain() }

    suspend fun getItem(id: String): Item? = itemDao.getById(id)?.toDomain()

    suspend fun findByExternal(tabId: String, source: String, externalId: String): Item? =
        itemDao.findByExternal(tabId, source, externalId)?.toDomain()

    suspend fun add(
        tabId: String,
        title: String,
        status: ItemStatus = ItemStatus.PLANNED,
        folderIds: Set<String> = emptySet(),
        rating: Int? = null,
        notes: String = "",
        coverUri: String? = null,
        extras: Map<String, String> = emptyMap(),
        externalSource: String? = null,
        externalId: String? = null,
    ): Item {
        val timestamp = now()
        val item = Item(
            id = newId(),
            tabId = tabId,
            folderIds = folderIds,
            title = title.trim(),
            status = status,
            rating = rating,
            notes = notes,
            coverUri = coverUri,
            extras = extras,
            externalSource = externalSource,
            externalId = externalId,
            createdAt = timestamp,
            updatedAt = timestamp,
        )
        validate(item)
        itemDao.insertWithFolders(item.toEntity(), item.folderIds)
        return item
    }

    /** Saves changes (including folder membership) to an existing item and bumps `updatedAt`. */
    suspend fun update(item: Item): Item {
        val saved = item.copy(title = item.title.trim(), updatedAt = now())
        validate(saved)
        check(itemDao.updateWithFolders(saved.toEntity(), saved.folderIds) == 1) {
            "Item ${item.id} does not exist"
        }
        return saved
    }

    /** Replaces the set of folders the item is in. Does not change `updatedAt`. */
    suspend fun setFolders(itemId: String, folderIds: Set<String>) {
        val item = getItem(itemId) ?: return
        validateFolders(item.tabId, folderIds)
        itemDao.setFolders(itemId, folderIds)
    }

    suspend fun addToFolder(itemId: String, folderId: String) {
        val item = getItem(itemId) ?: return
        validateFolders(item.tabId, setOf(folderId))
        itemDao.insertFolderLinks(listOf(ItemFolderCrossRef(itemId, folderId)))
    }

    suspend fun removeFromFolder(itemId: String, folderId: String) =
        itemDao.removeFolderLink(itemId, folderId)

    /** Changes only the status (and bumps `updatedAt`). */
    suspend fun setStatus(id: String, status: ItemStatus) {
        val item = getItem(id) ?: return
        update(item.copy(status = status))
    }

    suspend fun delete(id: String) = itemDao.deleteById(id)

    /**
     * Puts back an item that was deleted (undo): same id, timestamps and extras. Folder links are
     * restored only for folders that still exist in the item's tab. Returns false when it cannot be
     * restored (its tab is gone, or an item with that id already exists).
     */
    suspend fun restore(item: Item): Boolean {
        val folderIds = item.folderIds.filter { folderDao.getById(it)?.tabId == item.tabId }.toSet()
        return try {
            itemDao.insertWithFolders(item.toEntity(), folderIds)
            true
        } catch (_: SQLiteConstraintException) {
            false
        }
    }

    private suspend fun validate(item: Item) {
        require(item.title.isNotBlank()) { "Title must not be blank" }
        require(item.rating == null || item.rating in 0..10) { "Rating must be 0..10" }
        require((item.externalSource == null) == (item.externalId == null)) {
            "externalSource and externalId must be set together"
        }
        validateFolders(item.tabId, item.folderIds)
    }

    private suspend fun validateFolders(tabId: String, folderIds: Set<String>) {
        folderIds.forEach { folderId ->
            val folder = folderDao.getById(folderId)
            require(folder != null && folder.tabId == tabId) {
                "Folder $folderId does not belong to tab $tabId"
            }
        }
    }
}
