package com.Lumiam.mosaic.ui.item.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Lumiam.mosaic.R
import com.Lumiam.mosaic.domain.ExtraKeys
import com.Lumiam.mosaic.domain.Item
import com.Lumiam.mosaic.domain.ItemStatus
import com.Lumiam.mosaic.domain.Tab
import com.Lumiam.mosaic.ui.AppViewModelProvider
import com.Lumiam.mosaic.ui.home.tabIcon
import com.Lumiam.mosaic.ui.item.formatRating
import com.Lumiam.mosaic.ui.item.statusLabelRes
import com.Lumiam.mosaic.ui.tab.TabScreen

/** The items of one tab, newest-updated first. */
@Composable
fun ItemListScreen(
    tab: Tab,
    onOpenItem: (itemId: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ItemListViewModel = viewModel(
        key = "items-${tab.id}",
        factory = AppViewModelProvider.itemList(tab.id),
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ItemListContent(
        tab = tab,
        state = state,
        onOpenItem = onOpenItem,
        onSetStatus = viewModel::setStatus,
        onDelete = viewModel::delete,
        modifier = modifier,
    )
}

@Composable
fun ItemListContent(
    tab: Tab,
    state: ItemListUiState,
    onOpenItem: (itemId: String) -> Unit,
    onSetStatus: (itemId: String, status: ItemStatus) -> Unit,
    onDelete: (itemId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    when {
        state is ItemListUiState.Loading ->
            Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }

        state is ItemListUiState.Ready && state.items.isEmpty() -> TabScreen(tab = tab, modifier = modifier)

        state is ItemListUiState.Ready -> LazyColumn(
            modifier = modifier.fillMaxSize().testTag(ItemListTags.LIST),
            // Extra bottom padding so the add button never covers the last card.
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(state.items, key = { it.id }) { item ->
                ItemCard(
                    item = item,
                    tab = tab,
                    onClick = { onOpenItem(item.id) },
                    onSetStatus = { status -> onSetStatus(item.id, status) },
                    onDelete = { onDelete(item.id) },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ItemCard(
    item: Item,
    tab: Tab,
    onClick: () -> Unit,
    onSetStatus: (ItemStatus) -> Unit,
    onDelete: () -> Unit,
) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth().testTag(ItemListTags.card(item.id))) {
        Row(
            modifier = Modifier.padding(start = 12.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Cover images arrive with the metadata branch; until then a tab-icon placeholder.
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.size(56.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = tabIcon(tab.iconKey),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = itemSummary(item),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            ItemMenu(item = item, onSetStatus = onSetStatus, onDelete = onDelete)
        }
    }
}

/** "Finished · ★ 4.5 · PC · 12.5 h" - only the parts the item has. */
@Composable
private fun itemSummary(item: Item): String {
    val parts = buildList {
        add(stringResource(statusLabelRes(item.status)))
        formatRating(item.rating)?.let { add("★ $it") }
        item.extras[ExtraKeys.PLATFORM]?.takeIf { it.isNotBlank() }?.let { add(it) }
        item.extras[ExtraKeys.HOURS_PLAYED]?.takeIf { it.isNotBlank() }
            ?.let { add(stringResource(R.string.hours_format, it)) }
    }
    return parts.joinToString(" · ")
}

@Composable
private fun ItemMenu(item: Item, onSetStatus: (ItemStatus) -> Unit, onDelete: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }, modifier = Modifier.testTag(ItemListTags.menu(item.id))) {
            Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.item_menu_more))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            ItemStatus.entries.filter { it != item.status }.forEach { status ->
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.item_menu_mark_as, stringResource(statusLabelRes(status)))) },
                    onClick = {
                        expanded = false
                        onSetStatus(status)
                    },
                    modifier = Modifier.testTag(ItemListTags.menuStatus(status)),
                )
            }
            HorizontalDivider()
            DropdownMenuItem(
                text = { Text(stringResource(R.string.action_delete)) },
                onClick = {
                    expanded = false
                    onDelete()
                },
                modifier = Modifier.testTag(ItemListTags.MENU_DELETE),
            )
        }
    }
}

object ItemListTags {
    const val LIST = "item-list"
    const val MENU_DELETE = "item-menu-delete"
    fun card(itemId: String) = "item-card-$itemId"
    fun menu(itemId: String) = "item-menu-$itemId"
    fun menuStatus(status: ItemStatus) = "item-menu-status-${status.name}"
}
