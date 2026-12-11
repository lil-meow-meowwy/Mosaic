package com.Lumiam.mosaic.ui.item

import android.content.Context
import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.Lumiam.mosaic.R
import com.Lumiam.mosaic.data.inMemoryDatabase
import com.Lumiam.mosaic.data.local.MosaicDatabase
import com.Lumiam.mosaic.data.repository.ItemDeletions
import com.Lumiam.mosaic.data.repository.ItemRepository
import com.Lumiam.mosaic.data.repository.TabRepository
import com.Lumiam.mosaic.domain.ExtraKeys
import com.Lumiam.mosaic.domain.Item
import com.Lumiam.mosaic.domain.ItemStatus
import com.Lumiam.mosaic.domain.Tab
import com.Lumiam.mosaic.ui.item.detail.DetailTags
import com.Lumiam.mosaic.ui.item.detail.ItemDetailScreen
import com.Lumiam.mosaic.ui.item.detail.ItemDetailViewModel
import com.Lumiam.mosaic.ui.item.edit.EditTags
import com.Lumiam.mosaic.ui.item.edit.ItemEditScreen
import com.Lumiam.mosaic.ui.item.edit.ItemEditViewModel
import com.Lumiam.mosaic.ui.item.list.ItemListScreen
import com.Lumiam.mosaic.ui.item.list.ItemListTags
import com.Lumiam.mosaic.ui.item.list.ItemListViewModel
import com.Lumiam.mosaic.ui.theme.MosaicTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * End-to-end UI tests for the game screens, running the real ViewModels against an in-memory,
 * seeded database.
 */
@RunWith(AndroidJUnit4::class)
class ItemScreensTest {
    @get:Rule
    val rule = createComposeRule()

    private lateinit var db: MosaicDatabase
    private lateinit var tabs: TabRepository
    private lateinit var items: ItemRepository
    private lateinit var deletions: ItemDeletions
    private lateinit var games: Tab

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Before
    fun setUp() {
        db = inMemoryDatabase(seeded = true)
        tabs = TabRepository(db.tabDao())
        items = ItemRepository(db.itemDao(), db.folderDao())
        deletions = ItemDeletions(items)
        games = runBlocking { tabs.getTab("builtin-games")!! }
    }

    @After
    fun tearDown() = db.close()

    // ---- helpers ----

    private fun waitForTag(tag: String) =
        rule.waitUntil(5_000) { rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty() }

    private fun waitUntilGone(tag: String) =
        rule.waitUntil(5_000) { rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isEmpty() }

    private fun listViewModel() = ItemListViewModel(
        items = items.observeItems(games.id),
        onSetStatus = { id, status -> items.setStatus(id, status) },
        onDelete = { id -> deletions.delete(id) },
    )

    private fun editViewModel(itemId: String? = null) =
        ItemEditViewModel(tabId = games.id, itemId = itemId, tabs = tabs, items = items)

    private fun detailViewModel(itemId: String) = ItemDetailViewModel(
        itemId = itemId,
        item = items.observeItem(itemId),
        tabTypeOf = { games.type },
        onSetStatus = { id, status -> items.setStatus(id, status) },
        onDelete = { id -> deletions.delete(id) },
    )

    private fun allGames(): List<Item> = runBlocking { items.observeItems(games.id).first() }

    // ---- add ----

    @Test
    fun add_savesTheItemWithAllFields_andReportsItsId() {
        var savedId: String? = null
        rule.setContent {
            MosaicTheme {
                ItemEditScreen(
                    tabId = games.id, itemId = null, onBack = {}, onSaved = { savedId = it },
                    viewModel = remember { editViewModel() },
                )
            }
        }
        waitForTag(EditTags.TITLE)

        rule.onNodeWithTag(EditTags.TITLE).performTextInput("Hades")
        rule.onNodeWithTag(EditTags.status(ItemStatus.FINISHED)).performClick()
        rule.onNodeWithTag(EditTags.extra(ExtraKeys.PLATFORM)).performTextInput("PC")
        rule.onNodeWithTag(EditTags.extra(ExtraKeys.HOURS_PLAYED)).performTextInput("12,50")
        rule.onNodeWithTag(EditTags.NOTES).performTextInput("Great run")
        rule.onNodeWithTag(EditTags.SAVE).performClick()

        rule.waitUntil(5_000) { savedId != null }
        val item = allGames().single()
        assertEquals(savedId, item.id)
        assertEquals("Hades", item.title)
        assertEquals(ItemStatus.FINISHED, item.status)
        assertEquals("Great run", item.notes)
        assertEquals(mapOf("platform" to "PC", "hoursPlayed" to "12.5"), item.extras)
    }

    @Test
    fun add_withBlankTitle_showsError_andSavesNothing() {
        var saved = false
        rule.setContent {
            MosaicTheme {
                ItemEditScreen(
                    tabId = games.id, itemId = null, onBack = {}, onSaved = { saved = true },
                    viewModel = remember { editViewModel() },
                )
            }
        }
        waitForTag(EditTags.SAVE)

        rule.onNodeWithTag(EditTags.SAVE).performClick()

        rule.onNodeWithText(context.getString(R.string.form_error_title)).assertIsDisplayed()
        assertTrue(allGames().isEmpty())
        assertEquals(false, saved)
    }

    @Test
    fun add_withInvalidHours_showsError_andSavesNothing() {
        rule.setContent {
            MosaicTheme {
                ItemEditScreen(
                    tabId = games.id, itemId = null, onBack = {}, onSaved = {},
                    viewModel = remember { editViewModel() },
                )
            }
        }
        waitForTag(EditTags.TITLE)

        rule.onNodeWithTag(EditTags.TITLE).performTextInput("Hades")
        rule.onNodeWithTag(EditTags.extra(ExtraKeys.HOURS_PLAYED)).performTextInput("lots")
        rule.onNodeWithTag(EditTags.SAVE).performClick()

        rule.onNodeWithText(context.getString(R.string.form_error_number)).assertIsDisplayed()
        assertTrue(allGames().isEmpty())
    }

    // ---- edit ----

    @Test
    fun edit_prefillsTheForm_andSavesChanges_keepingUnknownExtras() {
        val original = runBlocking {
            items.add(
                tabId = games.id, title = "Hades", rating = 8,
                extras = mapOf("platform" to "PC", "steamTags" to "rogue-like"),
            )
        }
        var savedId: String? = null
        rule.setContent {
            MosaicTheme {
                ItemEditScreen(
                    tabId = games.id, itemId = original.id, onBack = {}, onSaved = { savedId = it },
                    viewModel = remember { editViewModel(original.id) },
                )
            }
        }
        waitForTag(EditTags.TITLE)
        rule.waitUntil(5_000) { runCatching { rule.onNodeWithTag(EditTags.TITLE).assertTextContains("Hades") }.isSuccess }

        rule.onNodeWithTag(EditTags.TITLE).performTextReplacement("Hades II")
        rule.onNodeWithTag(EditTags.extra(ExtraKeys.HOURS_PLAYED)).performTextInput("3")
        rule.onNodeWithTag(EditTags.SAVE).performClick()

        rule.waitUntil(5_000) { savedId != null }
        val updated = allGames().single()
        assertEquals(original.id, updated.id)
        assertEquals("Hades II", updated.title)
        assertEquals(8, updated.rating)
        assertEquals(mapOf("platform" to "PC", "steamTags" to "rogue-like", "hoursPlayed" to "3"), updated.extras)
        assertEquals(original.createdAt, updated.createdAt)
    }

    @Test
    fun edit_ofAMissingItem_showsNotFound() {
        rule.setContent {
            MosaicTheme {
                ItemEditScreen(
                    tabId = games.id, itemId = "gone", onBack = {}, onSaved = {},
                    viewModel = remember { editViewModel("gone") },
                )
            }
        }
        waitForTag(EditTags.NOT_FOUND)
    }

    // ---- list: status shortcut and delete ----

    @Test
    fun list_showsItems_andOpensOneOnClick() {
        val item = runBlocking { items.add(games.id, "Hades", rating = 9, extras = mapOf("platform" to "PC")) }
        var opened: String? = null
        rule.setContent {
            MosaicTheme { ItemListScreen(tab = games, onOpenItem = { opened = it }, viewModel = remember { listViewModel() }) }
        }
        waitForTag(ItemListTags.card(item.id))
        rule.onNodeWithText("Hades").assertIsDisplayed()

        rule.onNodeWithTag(ItemListTags.card(item.id)).performClick()

        assertEquals(item.id, opened)
    }

    @Test
    fun list_menu_changesStatus() {
        val item = runBlocking { items.add(games.id, "Hades") }
        rule.setContent {
            MosaicTheme { ItemListScreen(tab = games, onOpenItem = {}, viewModel = remember { listViewModel() }) }
        }
        waitForTag(ItemListTags.menu(item.id))

        rule.onNodeWithTag(ItemListTags.menu(item.id)).performClick()
        rule.onNodeWithTag(ItemListTags.menuStatus(ItemStatus.FINISHED)).performClick()

        rule.waitUntil(5_000) { runBlocking { items.getItem(item.id)?.status } == ItemStatus.FINISHED }
    }

    @Test
    fun list_menu_deletes_andOffersUndoViaDeletions() {
        val item = runBlocking { items.add(games.id, "Hades", rating = 9) }
        rule.setContent {
            MosaicTheme { ItemListScreen(tab = games, onOpenItem = {}, viewModel = remember { listViewModel() }) }
        }
        waitForTag(ItemListTags.menu(item.id))

        rule.onNodeWithTag(ItemListTags.menu(item.id)).performClick()
        rule.onNodeWithTag(ItemListTags.MENU_DELETE).performClick()

        waitUntilGone(ItemListTags.card(item.id))
        assertNull(runBlocking { items.getItem(item.id) })

        val deleted = runBlocking { deletions.deleted.first() }
        assertEquals(item, deleted)
        assertTrue(runBlocking { deletions.undo(deleted) })
        waitForTag(ItemListTags.card(item.id))
    }

    @Test
    fun emptyList_showsTheEmptyState() {
        rule.setContent {
            MosaicTheme { ItemListScreen(tab = games, onOpenItem = {}, viewModel = remember { listViewModel() }) }
        }
        rule.waitUntil(5_000) {
            rule.onAllNodesWithTag("tab-screen-${games.id}").fetchSemanticsNodes().isNotEmpty()
        }
    }

    // ---- detail ----

    @Test
    fun detail_showsFields_changesStatus_andDeletes() {
        val item = runBlocking {
            items.add(
                tabId = games.id, title = "Hades", rating = 9, notes = "Great",
                extras = mapOf("platform" to "PC", "hoursPlayed" to "42"),
            )
        }
        var closed = false
        rule.setContent {
            MosaicTheme {
                ItemDetailScreen(
                    itemId = item.id, onBack = {}, onEdit = {}, onDeleted = { closed = true },
                    viewModel = remember { detailViewModel(item.id) },
                )
            }
        }
        waitForTag(DetailTags.TITLE)
        rule.onNodeWithTag(DetailTags.TITLE).assertTextContains("Hades")
        rule.onNodeWithTag(DetailTags.NOTES).assertTextContains("Great", substring = true)
        rule.onNodeWithTag(DetailTags.extra(ExtraKeys.PLATFORM)).assertTextContains("PC", substring = true)
        rule.onNodeWithTag(DetailTags.extra(ExtraKeys.HOURS_PLAYED)).assertTextContains("42 h", substring = true)

        rule.onNodeWithTag(DetailTags.status(ItemStatus.IN_PROGRESS)).performClick()
        rule.waitUntil(5_000) { runBlocking { items.getItem(item.id)?.status } == ItemStatus.IN_PROGRESS }

        rule.onNodeWithTag(DetailTags.DELETE).performClick()
        rule.waitUntil(5_000) { closed }
        assertNull(runBlocking { items.getItem(item.id) })
        assertEquals(item.id, runBlocking { deletions.deleted.first() }.id)
    }

    @Test
    fun detail_edit_passesTheTabId() {
        val item = runBlocking { items.add(games.id, "Hades") }
        var editedTab: String? = null
        rule.setContent {
            MosaicTheme {
                ItemDetailScreen(
                    itemId = item.id, onBack = {}, onEdit = { editedTab = it }, onDeleted = {},
                    viewModel = remember { detailViewModel(item.id) },
                )
            }
        }
        waitForTag(DetailTags.EDIT)

        rule.onNodeWithTag(DetailTags.EDIT).performClick()

        assertEquals(games.id, editedTab)
    }
}
