package com.Lumiam.mosaic.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

/** Many-to-many link: an item can be in several folders, a folder holds many items. */
@Entity(
    tableName = "item_folders",
    primaryKeys = ["itemId", "folderId"],
    foreignKeys = [
        ForeignKey(
            entity = ItemEntity::class,
            parentColumns = ["id"],
            childColumns = ["itemId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = FolderEntity::class,
            parentColumns = ["id"],
            childColumns = ["folderId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("folderId")],
)
data class ItemFolderCrossRef(
    val itemId: String,
    val folderId: String,
)
