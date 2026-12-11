package com.Lumiam.mosaic.data

import com.Lumiam.mosaic.data.seed.DefaultData
import com.Lumiam.mosaic.domain.TabType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DefaultDataTest {
    @Test
    fun fourBuiltInTabs_inOrder() {
        assertEquals(
            listOf(TabType.GAMES, TabType.MOVIES_SERIES, TabType.BOOKS, TabType.RECIPES),
            DefaultData.tabs.map { it.type },
        )
    }

    @Test
    fun ids_areUnique() {
        assertEquals(DefaultData.tabs.size, DefaultData.tabs.map { it.id }.toSet().size)
        assertEquals(DefaultData.folders.size, DefaultData.folders.map { it.id }.toSet().size)
    }

    @Test
    fun everyFolder_belongsToAKnownTab_andIsSequential() {
        val tabIds = DefaultData.tabs.map { it.id }.toSet()
        assertTrue(DefaultData.folders.all { it.tabId in tabIds })
        DefaultData.folders.groupBy { it.tabId }.values.forEach { folders ->
            assertEquals(folders.indices.toList(), folders.map { it.sortOrder })
        }
    }
}
