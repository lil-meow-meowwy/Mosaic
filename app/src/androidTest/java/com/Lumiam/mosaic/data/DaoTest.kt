package com.Lumiam.mosaic.data

import android.database.sqlite.SQLiteConstraintException
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.Lumiam.mosaic.data.local.MosaicDatabase
import com.Lumiam.mosaic.data.local.entity.FolderEntity
import com.Lumiam.mosaic.data.local.entity.ItemEntity
import com.Lumiam.mosaic.data.local.entity.TabEntity
import com.Lumiam.mosaic.domain.ItemStatus
import com.Lumiam.mosaic.domain.TabType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DaoTest {
    private lateinit var db: MosaicDatabase

    private val tab = TabEntity("t1", "Games", TabType.GAMES, "games", 0, true)
    private val toPlay = FolderEntity("f1", "t1", "To play", 0)
    private val favourites = FolderEntity("f2", "t1", "Favourites", 1)

    @Before
    fun setUp() {
        db = inMemoryDatabase()
    }

    @After
    fun tearDown() = db.close()

    private suspend fun givenTabWithFolders() {
        db.tabDao().upsert(tab)
        db.folderDao().upsert(toPlay)
        db.folderDao().upsert(favourites)
    }

    private fun item(id: String, externalId: String? = null, updatedAt: Long = 1L) =
        ItemEntity(
            id = id, tabId = "t1", title = "Item $id", status = ItemStatus.PLANNED,
            rating = null, notes = "", coverUri = null, extras = emptyMap(),
            externalSource = externalId?.let { "steam" }, externalId = externalId,
            createdAt = 1L, updatedAt = updatedAt,
        )

    @Test
    fun item_roundTrip_includingExtras() = runTest {
        db.tabDao().upsert(tab)
        val original = item("i1").copy(
            extras = mapOf("platform" to "PC", "hours" to "12"),
            rating = 8,
            status = ItemStatus.FINISHED,
        )
        db.itemDao().insert(original)
        assertEquals(original, db.itemDao().getById("i1")?.item)
    }

    @Test
    fun observeByTab_ordersByUpdatedAtDescending() = runTest {
        db.tabDao().upsert(tab)
        db.itemDao().insert(item("old", updatedAt = 1))
        db.itemDao().insert(item("new", updatedAt = 5))
        assertEquals(listOf("new", "old"), db.itemDao().observeByTab("t1").first().map { it.item.id })
    }

    @Test
    fun item_canBeInSeveralFolders_andAppearsInEach() = runTest {
        givenTabWithFolders()
        db.itemDao().insertWithFolders(item("i1"), setOf("f1", "f2"))
        db.itemDao().insertWithFolders(item("i2"), setOf("f1"))

        assertEquals(setOf("f1", "f2"), db.itemDao().getById("i1")!!.folders.map { it.id }.toSet())
        assertEquals(setOf("i1", "i2"), db.itemDao().observeByFolder("f1").first().map { it.item.id }.toSet())
        assertEquals(listOf("i1"), db.itemDao().observeByFolder("f2").first().map { it.item.id })
        assertEquals(2, db.itemDao().countInFolder("f1"))
    }

    @Test
    fun setFolders_replacesMembership() = runTest {
        givenTabWithFolders()
        db.itemDao().insertWithFolders(item("i1"), setOf("f1"))
        db.itemDao().setFolders("i1", setOf("f2"))
        assertEquals(listOf("f2"), db.itemDao().getById("i1")!!.folders.map { it.id })
        db.itemDao().setFolders("i1", emptySet())
        assertEquals(emptyList<String>(), db.itemDao().getById("i1")!!.folders.map { it.id })
    }

    @Test
    fun deletingTab_cascadesToFoldersItemsAndLinks() = runTest {
        givenTabWithFolders()
        db.itemDao().insertWithFolders(item("i1"), setOf("f1", "f2"))
        db.tabDao().deleteById("t1")
        assertNull(db.folderDao().getById("f1"))
        assertNull(db.itemDao().getById("i1"))
        assertEquals(0, db.itemDao().countInFolder("f1"))
    }

    @Test
    fun deletingFolder_keepsItems_andOtherMemberships() = runTest {
        givenTabWithFolders()
        db.itemDao().insertWithFolders(item("i1"), setOf("f1", "f2"))
        db.folderDao().deleteById("f1")
        val loaded = db.itemDao().getById("i1")
        assertNotNull(loaded)
        assertEquals(listOf("f2"), loaded!!.folders.map { it.id })
    }

    @Test
    fun deletingItem_removesItsLinksButNotTheFolders() = runTest {
        givenTabWithFolders()
        db.itemDao().insertWithFolders(item("i1"), setOf("f1"))
        db.itemDao().deleteById("i1")
        assertEquals(0, db.itemDao().countInFolder("f1"))
        assertNotNull(db.folderDao().getById("f1"))
    }

    @Test
    fun duplicateExternalId_inSameTab_isRejected() = runTest {
        db.tabDao().upsert(tab)
        db.itemDao().insert(item("i1", externalId = "730"))
        var failure: Throwable? = null
        try {
            db.itemDao().insert(item("i2", externalId = "730"))
        } catch (e: SQLiteConstraintException) {
            failure = e
        }
        assertNotNull("duplicate import must fail loudly", failure)
    }

    @Test
    fun manualItems_withNullExternalId_neverConflict() = runTest {
        db.tabDao().upsert(tab)
        db.itemDao().insert(item("i1"))
        db.itemDao().insert(item("i2"))
        assertEquals(2, db.itemDao().countByTab("t1"))
    }

    @Test
    fun findByExternal_findsImportedItem() = runTest {
        db.tabDao().upsert(tab)
        db.itemDao().insert(item("i1", externalId = "730"))
        assertEquals("i1", db.itemDao().findByExternal("t1", "steam", "730")?.item?.id)
        assertNull(db.itemDao().findByExternal("t1", "steam", "999"))
    }
}
