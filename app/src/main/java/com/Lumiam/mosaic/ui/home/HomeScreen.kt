package com.Lumiam.mosaic.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Lumiam.mosaic.R
import com.Lumiam.mosaic.domain.Tab
import com.Lumiam.mosaic.domain.TabType
import com.Lumiam.mosaic.ui.AppViewModelProvider
import com.Lumiam.mosaic.ui.tab.TabScreen
import com.Lumiam.mosaic.ui.theme.MosaicTheme

@Composable
fun HomeScreen(
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HomeContent(state = state, onOpenSettings = onOpenSettings, modifier = modifier)
}

/**
 * The tab shell: top bar, tab bar, and the selected tab's screen.
 *
 * Selection is remembered across rotation and process death (`rememberSaveable`) and falls back to
 * the first tab if the selected one disappears. Each tab keeps its own saved UI state while another
 * tab is showing ([rememberSaveableStateHolder]). Back from any tab returns to the first tab, then
 * exits.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeContent(
    state: HomeUiState,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTabId by rememberSaveable { mutableStateOf<String?>(null) }
    val stateHolder = rememberSaveableStateHolder()

    val tabs = (state as? HomeUiState.Ready)?.tabs.orEmpty()
    val firstTab = tabs.firstOrNull()
    val selected = tabs.firstOrNull { it.id == selectedTabId } ?: firstTab

    BackHandler(enabled = selected != null && firstTab != null && selected.id != firstTab.id) {
        selectedTabId = firstTab?.id
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = selected?.name ?: stringResource(R.string.app_name),
                        modifier = Modifier.testTag(HomeTags.TITLE),
                    )
                },
                actions = {
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag(HomeTags.SETTINGS),
                    ) {
                        Icon(Icons.Filled.Settings, contentDescription = stringResource(R.string.action_settings))
                    }
                },
            )
        },
        bottomBar = {
            if (tabs.isNotEmpty()) {
                MosaicTabBar(tabs = tabs, selectedTabId = selected?.id, onSelect = { selectedTabId = it })
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when {
                state is HomeUiState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                selected == null -> NoTabsMessage(Modifier.align(Alignment.Center))
                else -> stateHolder.SaveableStateProvider(selected.id) { TabScreen(tab = selected) }
            }
        }
    }
}

@Composable
private fun NoTabsMessage(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.no_tabs_title),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.testTag(HomeTags.NO_TABS),
        )
        Text(
            text = stringResource(R.string.no_tabs_body),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
    }
}

object HomeTags {
    const val TITLE = "home-title"
    const val SETTINGS = "home-settings"
    const val NO_TABS = "home-no-tabs"
}

@Preview(showBackground = true)
@Composable
private fun HomeContentPreview() {
    val tabs = listOf(
        Tab("1", "Games", TabType.GAMES, "games", 0, true),
        Tab("2", "Movies & Series", TabType.MOVIES_SERIES, "movies", 1, true),
        Tab("3", "Books", TabType.BOOKS, "books", 2, true),
        Tab("4", "Recipes", TabType.RECIPES, "recipes", 3, true),
    )
    MosaicTheme { HomeContent(state = HomeUiState.Ready(tabs), onOpenSettings = {}) }
}
