package com.Lumiam.mosaic.ui.tab

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.Lumiam.mosaic.R
import com.Lumiam.mosaic.domain.Tab
import com.Lumiam.mosaic.domain.TabType
import com.Lumiam.mosaic.ui.home.tabIcon

/**
 * Placeholder for one tab's content. Always shows the empty state for now; the item list replaces
 * it in `feature/items-games` and the other item branches.
 */
@Composable
fun TabScreen(tab: Tab, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(32.dp).testTag(TabScreenTags.screen(tab.id)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        Icon(
            imageVector = tabIcon(tab.iconKey),
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(emptyMessage(tab.type)),
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = stringResource(R.string.empty_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@StringRes
internal fun emptyMessage(type: TabType): Int = when (type) {
    TabType.GAMES -> R.string.empty_games
    TabType.MOVIES_SERIES -> R.string.empty_movies_series
    TabType.BOOKS -> R.string.empty_books
    TabType.RECIPES -> R.string.empty_recipes
    TabType.CUSTOM -> R.string.empty_generic
}

object TabScreenTags {
    fun screen(tabId: String) = "tab-screen-$tabId"
}
