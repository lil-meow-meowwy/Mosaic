package com.Lumiam.mosaic.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.Lumiam.mosaic.data.local.MosaicDatabase
import com.Lumiam.mosaic.data.seed.SeedCallback

/** Builds an in-memory database. Pass [seeded] = true to include the default tabs and folders. */
fun inMemoryDatabase(seeded: Boolean = false): MosaicDatabase {
    val context = ApplicationProvider.getApplicationContext<Context>()
    return Room.inMemoryDatabaseBuilder(context, MosaicDatabase::class.java)
        .apply { if (seeded) addCallback(SeedCallback) }
        .build()
}
