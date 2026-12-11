package com.Lumiam.mosaic.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.Lumiam.mosaic.R
import com.Lumiam.mosaic.domain.Tab

/** Bottom bar driven by the tab list; extra tabs go behind a "More" sheet (see [buildTabBarModel]). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MosaicTabBar(
    tabs: List<Tab>,
    selectedTabId: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val model = remember(tabs) { buildTabBarModel(tabs) }
    var showMore by rememberSaveable { mutableStateOf(false) }

    NavigationBar(modifier = modifier) {
        model.visible.forEach { tab ->
            NavigationBarItem(
                selected = tab.id == selectedTabId,
                onClick = { onSelect(tab.id) },
                icon = { Icon(tabIcon(tab.iconKey), contentDescription = null) },
                label = { Text(tab.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag(TabBarTags.tab(tab.id)),
            )
        }
        if (model.overflow.isNotEmpty()) {
            NavigationBarItem(
                selected = model.overflow.any { it.id == selectedTabId },
                onClick = { showMore = true },
                icon = { Icon(Icons.Filled.MoreHoriz, contentDescription = null) },
                label = { Text(stringResource(R.string.tabs_more), maxLines = 1) },
                modifier = Modifier.testTag(TabBarTags.MORE),
            )
        }
    }

    if (showMore && model.overflow.isNotEmpty()) {
        ModalBottomSheet(onDismissRequest = { showMore = false }) {
            Text(
                text = stringResource(R.string.tabs_more_sheet_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
            model.overflow.forEach { tab ->
                ListItem(
                    headlineContent = { Text(tab.name) },
                    leadingContent = { Icon(tabIcon(tab.iconKey), contentDescription = null) },
                    modifier = Modifier
                        .testTag(TabBarTags.tab(tab.id))
                        .clickable {
                            showMore = false
                            onSelect(tab.id)
                        },
                )
            }
            Spacer(Modifier.navigationBarsPadding().padding(bottom = 16.dp))
        }
    }
}

object TabBarTags {
    const val MORE = "tab-more"
    fun tab(tabId: String) = "tab-$tabId"
}
