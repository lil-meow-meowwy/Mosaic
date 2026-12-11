package com.Lumiam.mosaic.ui

import com.Lumiam.mosaic.domain.Tab
import com.Lumiam.mosaic.domain.TabType
import com.Lumiam.mosaic.ui.home.buildTabBarModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class TabBarModelTest {
    private fun tabs(count: Int) =
        List(count) { Tab("t$it", "Tab $it", TabType.CUSTOM, "tab", it, false) }

    @Test
    fun upToFiveTabs_areAllVisible_withNoOverflow() {
        (0..5).forEach { count ->
            val model = buildTabBarModel(tabs(count))
            assertEquals(count, model.visible.size)
            assertEquals(0, model.overflow.size)
        }
    }

    @Test
    fun moreThanFiveTabs_keepFourVisible_andRestInOverflow() {
        val model = buildTabBarModel(tabs(7))
        assertEquals(listOf("t0", "t1", "t2", "t3"), model.visible.map { it.id })
        assertEquals(listOf("t4", "t5", "t6"), model.overflow.map { it.id })
    }

    @Test
    fun orderIsPreserved_acrossVisibleAndOverflow() {
        val all = tabs(6)
        val model = buildTabBarModel(all)
        assertEquals(all, model.visible + model.overflow)
    }

    @Test
    fun maxItemsBelowTwo_isRejected() {
        assertThrows(IllegalArgumentException::class.java) { buildTabBarModel(tabs(3), maxItems = 1) }
    }
}
