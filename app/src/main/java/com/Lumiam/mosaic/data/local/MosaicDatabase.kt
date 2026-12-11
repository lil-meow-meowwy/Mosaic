package com.Lumiam.mosaic.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.Lumiam.mosaic.data.local.dao.FolderDao
import com.Lumiam.mosaic.data.local.dao.ItemDao
import com.Lumiam.mosaic.data.local.dao.TabDao
import com.Lumiam.mosaic.data.local.entity.FolderEntity
import com.Lumiam.mosaic.data.local.entity.ItemFolderCrossRef
import com.Lumiam.mosaic.data.local.entity.ItemEntity
import com.Lumiam.mosaic.data.local.entity.TabEntity
import com.Lumiam.mosaic.data.seed.SeedCallback

/**
 * Migration strategy: the schema JSON for every version is exported to `app/schemas/` and
 * committed. Whenever [version] is bumped, add a `Migration` (or an `@AutoMigration`) and a
 * `MigrationTestHelper` test. Never use `fallbackToDestructiveMigration()` - this is user data.
 */
@Database(
    entities = [
        TabEntity::class,
        FolderEntity::class,
        ItemEntity::class,
        ItemFolderCrossRef::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class MosaicDatabase : RoomDatabase() {
    abstract fun tabDao(): TabDao
    abstract fun folderDao(): FolderDao
    abstract fun itemDao(): ItemDao

    companion object {
        const val NAME = "mosaic.db"

        fun build(context: Context): MosaicDatabase =
            Room.databaseBuilder(context.applicationContext, MosaicDatabase::class.java, NAME)
                .addCallback(SeedCallback)
                .build()
    }
}
