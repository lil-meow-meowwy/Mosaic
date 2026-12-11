package com.Lumiam.mosaic.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.Lumiam.mosaic.domain.Tab
import com.Lumiam.mosaic.domain.TabType

@Entity(tableName = "tabs")
data class TabEntity(
    @PrimaryKey val id: String,
    val name: String,
    val type: TabType,
    val iconKey: String,
    val sortOrder: Int,
    val isBuiltIn: Boolean,
)

fun TabEntity.toDomain() = Tab(id, name, type, iconKey, sortOrder, isBuiltIn)
fun Tab.toEntity() = TabEntity(id, name, type, iconKey, sortOrder, isBuiltIn)
