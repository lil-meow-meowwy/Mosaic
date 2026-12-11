package com.Lumiam.mosaic.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.Lumiam.mosaic.data.local.MosaicDatabase
import com.Lumiam.mosaic.data.seed.DefaultData
import com.Lumiam.mosaic.data.seed.SeedCallback
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SeedingTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val dbName = "seeding-test.db"

    private fun open() = Room.databaseBuilder(context, MosaicDatabase::class.java, dbName)
        .addCallback(SeedCallback)
        .build()

    @Before
    fun setUp() {
        context.deleteDatabase(dbName)
    }

    @After
    fun tearDown() {
        context.deleteDatabase(dbName)
    }

    @Test
    fun freshDatabase_hasDefaultTabsAndFolders() = runTest {
        val db = open()
        val tabs = db.tabDao().observeAll().first()
        assertEquals(DefaultData.tabs.map { it.id }, tabs.map { it.id })
        assertTrue(tabs.all { it.isBuiltIn })
        DefaultData.tabs.forEach { spec ->
            val folders = db.folderDao().observeByTab(spec.id).first()
            assertEquals(spec.folders, folders.map { it.name })
        }
        db.close()
    }

    @Test
    fun reopening_doesNotReseed_andDeletedTabsStayDeleted() = runTest {
        open().apply {
            tabDao().deleteById("builtin-recipes")
            close()
        }
        val db = open()
        assertNull(db.tabDao().getById("builtin-recipes"))
        assertEquals(DefaultData.tabs.size - 1, db.tabDao().count())
        db.close()
    }
}
