package com.Lumiam.mosaic.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.Lumiam.mosaic.data.local.MosaicDatabase
import com.Lumiam.mosaic.data.repository.FolderRepository
import com.Lumiam.mosaic.data.repository.ItemDeletions
import com.Lumiam.mosaic.data.repository.ItemRepository
import com.Lumiam.mosaic.data.repository.TabRepository
import com.Lumiam.mosaic.domain.ItemStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ItemDeletionsTest {
    private lateinit var db: MosaicDatabase
    private lateinit var tabs: TabRepository
    private lateinit var folders: FolderRepository
    private lateinit var items: ItemRepository
    private lateinit var deletions: ItemDeletions

    private val games = "builtin-games"

    @Before
    fun setUp() {
        db = inMemoryDatabase(seeded = true)
        tabs = TabRepository(db.tabDao())
        folders = FolderRepository(db.folderDao())
        items = ItemRepository(db.itemDao(), db.folderDao(), now = { 5_000L })
        deletions = ItemDeletions(items)
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun delete_removesTheItem_andEmitsItOnce() = runTest {
        val item = items.add(games, "Hades")

        deletions.delete(item.id)

        assertNull(items.getItem(item.id))
        assertEquals(item, deletions.deleted.first())
    }

    @Test
    fun delete_ofUnknownId_emitsNothing() = runTest {
        deletions.delete("does-not-exist")
        assertNull(withTimeoutOrNull(100) { deletions.deleted.first() })
    }

    @Test
    fun undo_restoresTheSameItem_withFoldersExtrasAndTimestamps() = runTest {
        val favourites = folders.observeFolders(games).first().first { it.name == "Favourites" }
        val item = items.add(
            tabId = games, title = "Hades", status = ItemStatus.FINISHED, rating = 9,
            notes = "Great", extras = mapOf("platform" to "PC", "hoursPlayed" to "42"),
            folderIds = setOf(favourites.id),
        )
        deletions.delete(item.id)

        assertTrue(deletions.undo(deletions.deleted.first()))

        assertEquals(item, items.getItem(item.id))
    }

    @Test
    fun undo_skipsFoldersThatWereDeletedInTheMeantime() = runTest {
        val backlog = folders.createFolder(games, "Backlog")
        val favourites = folders.observeFolders(games).first().first { it.name == "Favourites" }
        val item = items.add(games, "Hades", folderIds = setOf(backlog.id, favourites.id))
        deletions.delete(item.id)
        folders.deleteFolder(backlog.id)

        assertTrue(deletions.undo(deletions.deleted.first()))

        assertEquals(setOf(favourites.id), items.getItem(item.id)!!.folderIds)
    }

    @Test
    fun undo_twice_secondTimeReturnsFalse_andKeepsOneCopy() = runTest {
        val item = items.add(games, "Hades")
        deletions.delete(item.id)
        val deleted = deletions.deleted.first()

        assertTrue(deletions.undo(deleted))
        assertFalse(deletions.undo(deleted))
        assertEquals(1, db.itemDao().countByTab(games))
    }

    @Test
    fun undo_afterItsTabWasDeleted_returnsFalse() = runTest {
        val custom = tabs.createCustomTab("Podcasts")
        val item = items.add(custom.id, "Episode 1")
        deletions.delete(item.id)
        tabs.deleteTab(custom.id)

        assertFalse(deletions.undo(deletions.deleted.first()))
        assertNull(items.getItem(item.id))
    }
}
