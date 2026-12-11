package com.Lumiam.mosaic.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.Lumiam.mosaic.data.local.entity.FolderEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FolderDao {
    @Query("SELECT * FROM folders WHERE tabId = :tabId ORDER BY sortOrder, name")
    fun observeByTab(tabId: String): Flow<List<FolderEntity>>

    @Query("SELECT * FROM folders WHERE id = :id")
    suspend fun getById(id: String): FolderEntity?

    @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM folders WHERE tabId = :tabId")
    suspend fun maxSortOrder(tabId: String): Int

    @Upsert
    suspend fun upsert(folder: FolderEntity)

    @Query("DELETE FROM folders WHERE id = :id")
    suspend fun deleteById(id: String)
}
