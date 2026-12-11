package com.Lumiam.mosaic.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.Lumiam.mosaic.domain.Item
import com.Lumiam.mosaic.domain.ItemStatus

/**
 * Deleting a tab deletes its items. Folder membership lives in [ItemFolderCrossRef].
 * The unique index on (tabId, externalSource, externalId) stops duplicate imports; SQLite
 * treats NULLs as distinct, so manual items are unaffected.
 */
@Entity(
    tableName = "items",
    foreignKeys = [
        ForeignKey(
            entity = TabEntity::class,
            parentColumns = ["id"],
            childColumns = ["tabId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index("tabId"),
        Index(value = ["tabId", "externalSource", "externalId"], unique = true),
    ],
)
data class ItemEntity(
    @PrimaryKey val id: String,
    val tabId: String,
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

fun ItemEntity.toDomain(folderIds: Set<String>) = Item(
    id, tabId, folderIds, title, status, rating, notes, coverUri, extras,
    externalSource, externalId, createdAt, updatedAt,
)

fun Item.toEntity() = ItemEntity(
    id, tabId, title, status, rating, notes, coverUri, extras,
    externalSource, externalId, createdAt, updatedAt,
)
