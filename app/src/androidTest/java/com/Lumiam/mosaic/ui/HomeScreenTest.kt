package com.Lumiam.mosaic.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.Lumiam.mosaic.domain.Tab
import com.Lumiam.mosaic.domain.TabType
import com.Lumiam.mosaic.ui.home.HomeContent
import com.Lumiam.mosaic.ui.home.HomeTags
import com.Lumiam.mosaic.ui.home.HomeUiState
import com.Lumiam.mosaic.ui.home.TabBarTags
import com.Lumiam.mosaic.ui.tab.TabScreenTags
import com.Lumiam.mosaic.ui.theme.MosaicTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {
    @get:Rule
    val rule = createComposeRule()

    private val builtIns = listOf(
        Tab("games", "Games", TabType.GAMES, "games", 0, true),
        Tab("movies", "Movies & Series", TabType.MOVIES_SERIES, "movies", 1, true),
        Tab("books", "Books", TabType.BOOKS, "books", 2, true),
        Tab("recipes", "Recipes", TabType.RECIPES, "recipes", 3, true),
    )

    private fun many(count: Int) = List(count) { Tab("t$it", "Tab $it", TabType.CUSTOM, "tab", it, false) }

    @Test
    fun firstTab_isSelectedByDefault() {
        rule.setContent { MosaicTheme { HomeContent(HomeUiState.Ready(builtIns), onOpenSettings = {}) } }

        rule.onNodeWithTag(HomeTags.TITLE).assertTextEquals("Games")
        rule.onNodeWithTag(TabScreenTags.screen("games")).assertIsDisplayed()
        rule.onNodeWithTag(TabBarTags.tab("games")).assertIsSelected()
    }

    @Test
    fun clickingATab_switchesScreenAndTitle() {
        rule.setContent { MosaicTheme { HomeContent(HomeUiState.Ready(builtIns), onOpenSettings = {}) } }

        rule.onNodeWithTag(TabBarTags.tab("books")).performClick()

        rule.onNodeWithTag(HomeTags.TITLE).assertTextEquals("Books")
        rule.onNodeWithTag(TabScreenTags.screen("books")).assertIsDisplayed()
        rule.onNodeWithTag(TabScreenTags.screen("games")).assertDoesNotExist()
    }

    @Test
    fun selection_survivesRecreation() {
        val restoration = StateRestorationTester(rule)
        restoration.setContent { MosaicTheme { HomeContent(HomeUiState.Ready(builtIns), onOpenSettings = {}) } }

        rule.onNodeWithTag(TabBarTags.tab("recipes")).performClick()
        restoration.emulateSavedInstanceStateRestore()

        rule.onNodeWithTag(HomeTags.TITLE).assertTextEquals("Recipes")
    }

    @Test
    fun selectedTabRemoved_fallsBackToFirstTab() {
        var state by mutableStateOf<HomeUiState>(HomeUiState.Ready(builtIns))
        rule.setContent { MosaicTheme { HomeContent(state, onOpenSettings = {}) } }

        rule.onNodeWithTag(TabBarTags.tab("books")).performClick()
        state = HomeUiState.Ready(builtIns.filterNot { it.id == "books" })
        rule.waitForIdle()

        rule.onNodeWithTag(HomeTags.TITLE).assertTextEquals("Games")
    }

    @Test
    fun loading_showsNoTabBar() {
        rule.setContent { MosaicTheme { HomeContent(HomeUiState.Loading, onOpenSettings = {}) } }

        rule.onNodeWithTag(TabBarTags.tab("games")).assertDoesNotExist()
        rule.onNodeWithTag(HomeTags.NO_TABS).assertDoesNotExist()
    }

    @Test
    fun noTabs_showsMessage_andSettingsStillWorks() {
        var opened = false
        rule.setContent { MosaicTheme { HomeContent(HomeUiState.NoTabs, onOpenSettings = { opened = true }) } }

        rule.onNodeWithTag(HomeTags.NO_TABS).assertIsDisplayed()
        rule.onNodeWithTag(HomeTags.SETTINGS).performClick()
        assertTrue("Settings callback should fire", opened)
    }

    @Test
    fun manyTabs_extraOnesLiveBehindMore() {
        rule.setContent { MosaicTheme { HomeContent(HomeUiState.Ready(many(7)), onOpenSettings = {}) } }

        rule.onNodeWithTag(TabBarTags.tab("t3")).assertIsDisplayed()
        rule.onNodeWithTag(TabBarTags.tab("t4")).assertDoesNotExist()
        rule.onNodeWithTag(TabBarTags.MORE).assertIsDisplayed()

        rule.onNodeWithTag(TabBarTags.MORE).performClick()
        rule.onNodeWithTag(TabBarTags.tab("t6")).performClick()

        rule.onNodeWithTag(HomeTags.TITLE).assertTextEquals("Tab 6")
        rule.onNodeWithTag(TabBarTags.MORE).assertIsSelected()
    }
}
