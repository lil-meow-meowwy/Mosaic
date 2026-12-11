package com.Lumiam.mosaic.data.local.entity

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.Lumiam.mosaic.domain.Item

data class ItemWithFolders(
    @Embedded val item: ItemEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(value = ItemFolderCrossRef::class, parentColumn = "itemId", entityColumn = "folderId"),
    )
    val folders: List<FolderEntity>,
)

fun ItemWithFolders.toDomain(): Item = item.toDomain(folders.mapTo(HashSet()) { it.id })
