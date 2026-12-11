package com.Lumiam.mosaic.data.seed

import com.Lumiam.mosaic.domain.TabType

/**
 * The built-in tabs and their starter folders. Ids are fixed so that exports/imports and tests
 * can refer to them.
 */
object DefaultData {

    data class TabSpec(
        val id: String,
        val name: String,
        val type: TabType,
        val iconKey: String,
        val folders: List<String>,
    )

    data class FolderSpec(val id: String, val tabId: String, val name: String, val sortOrder: Int)

    val tabs: List<TabSpec> = listOf(
        TabSpec("builtin-games", "Games", TabType.GAMES, "games",
            listOf("To play", "In progress", "Finished", "Favourites")),
        TabSpec("builtin-movies", "Movies & Series", TabType.MOVIES_SERIES, "movies",
            listOf("To watch", "In progress", "Finished", "Favourites")),
        TabSpec("builtin-books", "Books", TabType.BOOKS, "books",
            listOf("To read", "In progress", "Finished", "Favourites")),
        TabSpec("builtin-recipes", "Recipes", TabType.RECIPES, "recipes",
            listOf("To cook", "Cooked", "Favourites")),
    )

    val folders: List<FolderSpec> = tabs.flatMap { tab ->
        tab.folders.mapIndexed { index, name ->
            FolderSpec(id = "${tab.id}-folder-$index", tabId = tab.id, name = name, sortOrder = index)
        }
    }
}
