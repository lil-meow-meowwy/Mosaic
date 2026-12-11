package com.Lumiam.mosaic.data.repository

import com.Lumiam.mosaic.data.local.dao.TabDao
import com.Lumiam.mosaic.data.local.entity.toDomain
import com.Lumiam.mosaic.data.local.entity.toEntity
import com.Lumiam.mosaic.domain.Tab
import com.Lumiam.mosaic.domain.TabType
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TabRepository(
    private val tabDao: TabDao,
    private val newId: () -> String = { UUID.randomUUID().toString() },
) {
    fun observeTabs(): Flow<List<Tab>> = tabDao.observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun getTab(id: String): Tab? = tabDao.getById(id)?.toDomain()

    /** Adds a user-created tab at the end. Its folders and fields come with `feature/custom-tabs`. */
    suspend fun createCustomTab(name: String, iconKey: String = "tab"): Tab {
        require(name.isNotBlank()) { "Tab name must not be blank" }
        val tab = Tab(
            id = newId(),
            name = name.trim(),
            type = TabType.CUSTOM,
            iconKey = iconKey,
            sortOrder = tabDao.maxSortOrder() + 1,
            isBuiltIn = false,
        )
        tabDao.upsert(tab.toEntity())
        return tab
    }

    suspend fun renameTab(id: String, name: String) {
        require(name.isNotBlank()) { "Tab name must not be blank" }
        val tab = tabDao.getById(id) ?: return
        tabDao.upsert(tab.copy(name = name.trim()))
    }

    /** Deletes the tab together with its folders and items (foreign-key cascade). */
    suspend fun deleteTab(id: String) = tabDao.deleteById(id)
}
