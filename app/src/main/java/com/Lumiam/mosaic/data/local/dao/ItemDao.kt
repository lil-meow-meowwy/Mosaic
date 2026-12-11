package com.Lumiam.mosaic.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.Lumiam.mosaic.data.local.entity.ItemEntity
import com.Lumiam.mosaic.data.local.entity.ItemFolderCrossRef
import com.Lumiam.mosaic.data.local.entity.ItemWithFolders
import kotlinx.coroutines.flow.Flow

@Dao
abstract class ItemDao {

    // ---- reads (each item comes with the folders it is in) ----

    @Transaction
    @Query("SELECT * FROM items WHERE tabId = :tabId ORDER BY updatedAt DESC")
    abstract fun observeByTab(tabId: String): Flow<List<ItemWithFolders>>

    @Transaction
    @Query(
        "SELECT items.* FROM items " +
            "INNER JOIN item_folders ON items.id = item_folders.itemId " +
            "WHERE item_folders.folderId = :folderId ORDER BY items.updatedAt DESC",
    )
    abstract fun observeByFolder(folderId: String): Flow<List<ItemWithFolders>>

    @Transaction
    @Query("SELECT * FROM items WHERE id = :id")
    abstract fun observeById(id: String): Flow<ItemWithFolders?>

    @Transaction
    @Query("SELECT * FROM items WHERE id = :id")
    abstract suspend fun getById(id: String): ItemWithFolders?

    @Transaction
    @Query(
        "SELECT * FROM items WHERE tabId = :tabId AND externalSource = :source AND externalId = :externalId",
    )
    abstract suspend fun findByExternal(tabId: String, source: String, externalId: String): ItemWithFolders?

    @Query("SELECT COUNT(*) FROM items WHERE tabId = :tabId")
    abstract suspend fun countByTab(tabId: String): Int

    @Query("SELECT COUNT(*) FROM item_folders WHERE folderId = :folderId")
    abstract suspend fun countInFolder(folderId: String): Int

    // ---- writes ----
    // Plain insert/update (not @Upsert): Room's upsert falls back to UPDATE on *any* unique
    // violation, which would silently swallow a duplicate import.

    /** Throws SQLiteConstraintException on a duplicate id or duplicate (tab, externalSource, externalId). */
    @Insert
    abstract suspend fun insert(item: ItemEntity)

    /** Returns the number of rows updated (0 when the item does not exist). */
    @Update
    abstract suspend fun update(item: ItemEntity): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertFolderLinks(links: List<ItemFolderCrossRef>)

    @Query("DELETE FROM item_folders WHERE itemId = :itemId")
    abstract suspend fun clearFolderLinks(itemId: String)

    @Query("DELETE FROM item_folders WHERE itemId = :itemId AND folderId = :folderId")
    abstract suspend fun removeFolderLink(itemId: String, folderId: String)

    @Query("DELETE FROM items WHERE id = :id")
    abstract suspend fun deleteById(id: String)

    @Transaction
    open suspend fun insertWithFolders(item: ItemEntity, folderIds: Set<String>) {
        insert(item)
        insertFolderLinks(folderIds.map { ItemFolderCrossRef(item.id, it) })
    }

    /** Updates the item and replaces its folder membership. Returns rows updated (0 = no such item). */
    @Transaction
    open suspend fun updateWithFolders(item: ItemEntity, folderIds: Set<String>): Int {
        val updated = update(item)
        if (updated == 1) setFolders(item.id, folderIds)
        return updated
    }

    @Transaction
    open suspend fun setFolders(itemId: String, folderIds: Set<String>) {
        clearFolderLinks(itemId)
        insertFolderLinks(folderIds.map { ItemFolderCrossRef(itemId, it) })
    }
}
