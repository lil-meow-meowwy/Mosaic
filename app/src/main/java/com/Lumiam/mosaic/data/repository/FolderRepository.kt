package com.Lumiam.mosaic.data.repository

import com.Lumiam.mosaic.data.local.dao.FolderDao
import com.Lumiam.mosaic.data.local.entity.toDomain
import com.Lumiam.mosaic.data.local.entity.toEntity
import com.Lumiam.mosaic.domain.Folder
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FolderRepository(
    private val folderDao: FolderDao,
    private val newId: () -> String = { UUID.randomUUID().toString() },
) {
    fun observeFolders(tabId: String): Flow<List<Folder>> =
        folderDao.observeByTab(tabId).map { list -> list.map { it.toDomain() } }

    suspend fun createFolder(tabId: String, name: String): Folder {
        require(name.isNotBlank()) { "Folder name must not be blank" }
        val folder = Folder(
            id = newId(),
            tabId = tabId,
            name = name.trim(),
            sortOrder = folderDao.maxSortOrder(tabId) + 1,
        )
        folderDao.upsert(folder.toEntity())
        return folder
    }

    suspend fun renameFolder(id: String, name: String) {
        require(name.isNotBlank()) { "Folder name must not be blank" }
        val folder = folderDao.getById(id) ?: return
        folderDao.upsert(folder.copy(name = name.trim()))
    }

    /** Items in the folder are kept; only their membership in this folder is removed. */
    suspend fun deleteFolder(id: String) = folderDao.deleteById(id)
}
