package com.Lumiam.mosaic.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.Lumiam.mosaic.domain.Folder

@Entity(
    tableName = "folders",
    foreignKeys = [
        ForeignKey(
            entity = TabEntity::class,
            parentColumns = ["id"],
            childColumns = ["tabId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("tabId")],
)
data class FolderEntity(
    @PrimaryKey val id: String,
    val tabId: String,
    val name: String,
    val sortOrder: Int,
)

fun FolderEntity.toDomain() = Folder(id, tabId, name, sortOrder)
fun Folder.toEntity() = FolderEntity(id, tabId, name, sortOrder)
