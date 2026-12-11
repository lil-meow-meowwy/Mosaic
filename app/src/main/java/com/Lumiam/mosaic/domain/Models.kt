package com.Lumiam.mosaic.domain

enum class TabType { GAMES, MOVIES_SERIES, BOOKS, RECIPES, CUSTOM }

enum class ItemStatus { PLANNED, IN_PROGRESS, FINISHED, DROPPED }

data class Tab(
    val id: String,
    val name: String,
    val type: TabType,
    val iconKey: String,
    val sortOrder: Int,
    val isBuiltIn: Boolean,
)

data class Folder(
    val id: String,
    val tabId: String,
    val name: String,
    val sortOrder: Int,
)

/**
 * One tracked thing.
 *
 * Common fields are real columns. Anything type-specific (platform, author, pages, cook time,
 * custom tab fields) lives in [extras] as string key/value pairs.
 *
 * An item can be in any number of folders of its own tab ([folderIds]; empty = no folder).
 *
 * [rating] is 0..10 (so 5 stars in half-star steps), or null when unrated.
 * [externalSource] + [externalId] identify where an item was imported from (e.g. "steam" + appid),
 * so re-importing never creates duplicates.
 */
data class Item(
    val id: String,
    val tabId: String,
    val folderIds: Set<String>,
    val title: String,
    val status: ItemStatus,
    val rating: Int?,
    val notes: String,
    val coverUri: String?,
    val extras: Map<String, String>,
    val externalSource: String?,
    val externalId: String?,
    val createdAt: Long,
    val updatedAt: Long,
)
