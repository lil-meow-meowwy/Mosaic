package com.Lumiam.mosaic.ui.item

import com.Lumiam.mosaic.domain.ItemStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ItemFormTest {
    private val platform = ExtraField("platform", 0, ExtraKind.TEXT)
    private val hours = ExtraField("hoursPlayed", 0, ExtraKind.DECIMAL)
    private val specs = listOf(platform, hours)

    private fun fields(title: String = "Hades", extras: Map<String, String> = emptyMap()) =
        ItemFormFields(title = title, extras = extras)

    // ---- validateForm ----

    @Test
    fun blankTitle_isAnError_evenWithOnlyWhitespace() {
        assertTrue(validateForm(fields(title = ""), specs).titleBlank)
        assertTrue(validateForm(fields(title = "   "), specs).titleBlank)
        assertFalse(validateForm(fields(title = "Hades"), specs).hasErrors)
    }

    @Test
    fun hours_isOptional() {
        assertFalse(validateForm(fields(extras = mapOf("hoursPlayed" to "")), specs).hasErrors)
        assertFalse(validateForm(fields(extras = mapOf("hoursPlayed" to "  ")), specs).hasErrors)
        assertFalse(validateForm(fields(), specs).hasErrors)
    }

    @Test
    fun hours_acceptsWholeAndDecimalNumbers_withDotOrComma() {
        listOf("0", "12", "12.5", "12,5", "0.25", "999999", "7.05").forEach { value ->
            val errors = validateForm(fields(extras = mapOf("hoursPlayed" to value)), specs)
            assertFalse("'$value' should be valid", errors.hasErrors)
        }
    }

    @Test
    fun hours_rejectsEverythingElse() {
        listOf("abc", "-1", "1e3", "1.234", "1,2,3", "12.", ".5", "1 000", "9999999").forEach { value ->
            val errors = validateForm(fields(extras = mapOf("hoursPlayed" to value)), specs)
            assertEquals("'$value' should be invalid", setOf("hoursPlayed"), errors.invalidExtraKeys)
        }
    }

    @Test
    fun textFields_areNeverInvalid() {
        assertFalse(validateForm(fields(extras = mapOf("platform" to "!!! anything 123")), specs).hasErrors)
    }

    // ---- decimals ----

    @Test
    fun normalizeDecimal_unifiesSeparator_andTrimsZeros() {
        assertEquals("12.5", normalizeDecimal("12,50"))
        assertEquals("7", normalizeDecimal("7"))
        assertEquals("100", normalizeDecimal("100"))
        assertEquals("0", normalizeDecimal("0.0"))
        assertNull(normalizeDecimal("abc"))
    }

    // ---- buildExtras ----

    @Test
    fun buildExtras_dropsBlankValues_andNormalizesDecimals() {
        val result = buildExtras(
            input = mapOf("platform" to "  PC ", "hoursPlayed" to "12,50"),
            specs = specs,
        )
        assertEquals(mapOf("platform" to "PC", "hoursPlayed" to "12.5"), result)

        assertEquals(emptyMap<String, String>(), buildExtras(mapOf("platform" to " ", "hoursPlayed" to ""), specs))
    }

    @Test
    fun buildExtras_clearingAField_removesItFromExistingExtras() {
        val result = buildExtras(
            input = mapOf("platform" to "", "hoursPlayed" to "3"),
            specs = specs,
            existing = mapOf("platform" to "PC", "hoursPlayed" to "1"),
        )
        assertEquals(mapOf("hoursPlayed" to "3"), result)
    }

    @Test
    fun buildExtras_keepsKeysTheFormDoesNotKnow() {
        val result = buildExtras(
            input = mapOf("platform" to "PS5"),
            specs = specs,
            existing = mapOf("steamTags" to "rogue-like", "platform" to "PC"),
        )
        assertEquals(mapOf("steamTags" to "rogue-like", "platform" to "PS5"), result)
    }

    @Test
    fun buildExtras_withNoSpecs_leavesExistingUntouched() {
        val existing = mapOf("author" to "Le Guin")
        assertEquals(existing, buildExtras(mapOf("author" to "ignored"), emptyList(), existing))
    }

    // ---- rating ----

    @Test
    fun formatRating_showsHalfStars() {
        assertNull(formatRating(null))
        assertEquals("0", formatRating(0))
        assertEquals("0.5", formatRating(1))
        assertEquals("4", formatRating(8))
        assertEquals("4.5", formatRating(9))
        assertEquals("5", formatRating(10))
    }

    // ---- extra fields per tab type ----

    @Test
    fun onlyGamesHaveExtraFields_forNow() {
        val keys = com.Lumiam.mosaic.domain.TabType.entries.associateWith { extraFieldsFor(it).map { f -> f.key } }
        assertEquals(listOf("platform", "hoursPlayed"), keys[com.Lumiam.mosaic.domain.TabType.GAMES])
        assertTrue(keys.filterKeys { it != com.Lumiam.mosaic.domain.TabType.GAMES }.values.all { it.isEmpty() })
    }

    @Test
    fun everyStatus_hasALabel() {
        ItemStatus.entries.forEach { statusLabelRes(it) }
    }
}
