package com.Lumiam.mosaic.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.Lumiam.mosaic.data.local.MosaicDatabase
import com.Lumiam.mosaic.data.repository.FolderRepository
import com.Lumiam.mosaic.data.repository.ItemRepository
import com.Lumiam.mosaic.data.repository.TabRepository
import com.Lumiam.mosaic.domain.ItemStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RepositoryTest {
    private lateinit var db: MosaicDatabase
    private lateinit var tabs: TabRepository
    private lateinit var folders: FolderRepository
    private lateinit var items: ItemRepository
    private var clock = 1_000L

    private val games = "builtin-games"
    private val books = "builtin-books"

    @Before
    fun setUp() {
        db = inMemoryDatabase(seeded = true)
        tabs = TabRepository(db.tabDao())
        folders = FolderRepository(db.folderDao())
        items = ItemRepository(db.itemDao(), db.folderDao(), now = { clock })
    }

    @After
    fun tearDown() = db.close()

    private suspend fun gameFolder(name: String) =
        folders.observeFolders(games).first().first { it.name == name }

    private suspend fun expectIllegalArgument(block: suspend () -> Unit) {
        try {
            block()
            fail("Expected IllegalArgumentException")
        } catch (_: IllegalArgumentException) {
            // expected
        }
    }

    @Test
    fun customTab_isAppendedAfterBuiltIns() = runTest {
        val created = tabs.createCustomTab("  Podcasts ")
        val all = tabs.observeTabs().first()
        assertEquals("Podcasts", created.name)
        assertEquals(created.id, all.last().id)
        assertEquals(4, created.sortOrder)
    }

    @Test
    fun addItem_thenUpdate_bumpsUpdatedAt() = runTest {
        val added = items.add(games, "  Hades  ", rating = 9)
        assertEquals("Hades", added.title)
        assertEquals(1_000L, added.createdAt)

        clock = 2_000L
        val updated = items.update(added.copy(status = ItemStatus.FINISHED))
        assertEquals(2_000L, updated.updatedAt)
        assertEquals(1_000L, updated.createdAt)
        assertEquals(ItemStatus.FINISHED, items.getItem(added.id)!!.status)
    }

    @Test
    fun blankTitle_andBadRating_areRejected() = runTest {
        expectIllegalArgument { items.add(games, "  ") }
        expectIllegalArgument { items.add(games, "X", rating = 11) }
    }

    @Test
    fun externalSource_mustComeWithExternalId() = runTest {
        expectIllegalArgument { items.add(games, "Hades", externalSource = "steam") }
    }

    @Test
    fun item_canBeAddedToSeveralFolders_andShowsUpInEachFolderList() = runTest {
        val toPlay = gameFolder("To play")
        val favourites = gameFolder("Favourites")
        val item = items.add(games, "Hades", folderIds = setOf(toPlay.id, favourites.id))

        assertEquals(setOf(toPlay.id, favourites.id), items.getItem(item.id)!!.folderIds)
        assertEquals(listOf(item.id), items.observeItems(games, toPlay.id).first().map { it.id })
        assertEquals(listOf(item.id), items.observeItems(games, favourites.id).first().map { it.id })
        assertEquals(listOf(item.id), items.observeItems(games).first().map { it.id })
    }

    @Test
    fun addToFolder_andRemoveFromFolder_changeOnlyThatMembership() = runTest {
        val toPlay = gameFolder("To play")
        val finished = gameFolder("Finished")
        val item = items.add(games, "Hades", folderIds = setOf(toPlay.id))

        items.addToFolder(item.id, finished.id)
        assertEquals(setOf(toPlay.id, finished.id), items.getItem(item.id)!!.folderIds)

        items.removeFromFolder(item.id, toPlay.id)
        assertEquals(setOf(finished.id), items.getItem(item.id)!!.folderIds)
    }

    @Test
    fun update_replacesFolderMembership() = runTest {
        val toPlay = gameFolder("To play")
        val finished = gameFolder("Finished")
        val item = items.add(games, "Hades", folderIds = setOf(toPlay.id))
        items.update(item.copy(folderIds = setOf(finished.id)))
        assertEquals(setOf(finished.id), items.getItem(item.id)!!.folderIds)
    }

    @Test
    fun folderFromAnotherTab_isRejected() = runTest {
        val bookFolder = folders.createFolder(books, "Sci-fi")
        expectIllegalArgument { items.add(games, "Hades", folderIds = setOf(bookFolder.id)) }

        val item = items.add(games, "Hades")
        expectIllegalArgument { items.addToFolder(item.id, bookFolder.id) }
        expectIllegalArgument { items.setFolders(item.id, setOf(bookFolder.id)) }
    }

    @Test
    fun deleteFolder_keepsItems() = runTest {
        val backlog = folders.createFolder(games, "Backlog")
        val favourites = gameFolder("Favourites")
        val item = items.add(games, "Hades", folderIds = setOf(backlog.id, favourites.id))
        folders.deleteFolder(backlog.id)
        assertEquals(setOf(favourites.id), items.getItem(item.id)!!.folderIds)
    }

    @Test
    fun deleteTab_removesItsItems() = runTest {
        val custom = tabs.createCustomTab("Podcasts")
        val item = items.add(custom.id, "Some episode")
        tabs.deleteTab(custom.id)
        assertNull(items.getItem(item.id))
    }
}
