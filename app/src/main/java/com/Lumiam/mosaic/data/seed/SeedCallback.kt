package com.Lumiam.mosaic.data.seed

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Inserts [DefaultData] when the database file is created. Room calls `onCreate` exactly once
 * per database file, inside the creating transaction, so the defaults are seeded exactly once
 * and are never resurrected after the user deletes them.
 *
 * Uses plain SQL because the DAOs cannot be used from inside the callback. Column names must
 * match the entities; `SeedingTest` guards that.
 */
object SeedCallback : RoomDatabase.Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) {
        DefaultData.tabs.forEachIndexed { index, tab ->
            db.execSQL(
                "INSERT OR IGNORE INTO tabs (id, name, type, iconKey, sortOrder, isBuiltIn) " +
                    "VALUES (?, ?, ?, ?, ?, 1)",
                arrayOf<Any?>(tab.id, tab.name, tab.type.name, tab.iconKey, index),
            )
        }
        DefaultData.folders.forEach { folder ->
            db.execSQL(
                "INSERT OR IGNORE INTO folders (id, tabId, name, sortOrder) VALUES (?, ?, ?, ?)",
                arrayOf<Any?>(folder.id, folder.tabId, folder.name, folder.sortOrder),
            )
        }
    }
}
