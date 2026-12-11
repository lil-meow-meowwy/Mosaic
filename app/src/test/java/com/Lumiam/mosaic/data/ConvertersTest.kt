package com.Lumiam.mosaic.data

import com.Lumiam.mosaic.data.local.Converters
import org.junit.Assert.assertEquals
import org.junit.Test

class ConvertersTest {
    private val converters = Converters()

    @Test
    fun extras_roundTrip() {
        val extras = mapOf("platform" to "Steam", "note" to "He said \"hi\"\nnew line", "unicode" to "Привіт")
        assertEquals(extras, converters.jsonToExtras(converters.extrasToJson(extras)))
    }

    @Test
    fun emptyExtras_roundTrip() {
        assertEquals("{}", converters.extrasToJson(emptyMap()))
        assertEquals(emptyMap<String, String>(), converters.jsonToExtras("{}"))
    }
}
