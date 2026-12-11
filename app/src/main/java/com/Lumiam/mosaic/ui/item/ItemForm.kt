package com.Lumiam.mosaic.ui.item

import androidx.annotation.StringRes
import com.Lumiam.mosaic.R
import com.Lumiam.mosaic.domain.ExtraKeys
import com.Lumiam.mosaic.domain.Item
import com.Lumiam.mosaic.domain.ItemStatus
import com.Lumiam.mosaic.domain.TabType
import java.math.BigDecimal

// ---- type-specific fields ----

enum class ExtraKind { TEXT, DECIMAL }

/** A type-specific field stored in `Item.extras[key]`. */
data class ExtraField(val key: String, @param:StringRes val label: Int, val kind: ExtraKind)

/** The extra fields each kind of tab offers. Later item branches add their own here. */
fun extraFieldsFor(type: TabType): List<ExtraField> = when (type) {
    TabType.GAMES -> listOf(
        ExtraField(ExtraKeys.PLATFORM, R.string.field_platform, ExtraKind.TEXT),
        ExtraField(ExtraKeys.HOURS_PLAYED, R.string.field_hours_played, ExtraKind.DECIMAL),
    )
    else -> emptyList()
}

// ---- form state and validation ----

data class ItemFormFields(
    val title: String = "",
    val status: ItemStatus = ItemStatus.PLANNED,
    val rating: Int? = null,
    val notes: String = "",
    /** Raw text per extra-field key, exactly as typed. */
    val extras: Map<String, String> = emptyMap(),
)

fun Item.toFormFields() = ItemFormFields(title, status, rating, notes, extras)

data class FormErrors(val titleBlank: Boolean, val invalidExtraKeys: Set<String>) {
    val hasErrors: Boolean get() = titleBlank || invalidExtraKeys.isNotEmpty()
}

fun validateForm(fields: ItemFormFields, specs: List<ExtraField>): FormErrors {
    val invalid = specs
        .filter { it.kind == ExtraKind.DECIMAL }
        .filter { spec ->
            val raw = fields.extras[spec.key].orEmpty().trim()
            raw.isNotEmpty() && parseDecimal(raw) == null
        }
        .map { it.key }
        .toSet()
    return FormErrors(titleBlank = fields.title.isBlank(), invalidExtraKeys = invalid)
}

/**
 * The extras to save: values typed for [specs] (blank = removed, decimals normalised to a dot),
 * plus any other keys the item already had (e.g. from an import) left untouched.
 */
fun buildExtras(
    input: Map<String, String>,
    specs: List<ExtraField>,
    existing: Map<String, String> = emptyMap(),
): Map<String, String> {
    val specKeys = specs.map { it.key }.toSet()
    val untouched = existing.filterKeys { it !in specKeys }
    val typed = specs.mapNotNull { spec ->
        val raw = input[spec.key].orEmpty().trim()
        if (raw.isEmpty()) {
            null
        } else {
            spec.key to if (spec.kind == ExtraKind.DECIMAL) normalizeDecimal(raw) ?: raw else raw
        }
    }.toMap()
    return untouched + typed
}

private val DECIMAL_PATTERN = Regex("""\d{1,6}([.,]\d{1,2})?""")

/** Accepts "12", "12.5" and "12,5" (up to 6 digits and 2 decimals); anything else is null. */
fun parseDecimal(raw: String): BigDecimal? {
    val text = raw.trim()
    return if (DECIMAL_PATTERN.matches(text)) BigDecimal(text.replace(',', '.')) else null
}

/** "12,50" -> "12.5", "7" -> "7". Null if [raw] is not a valid number. */
fun normalizeDecimal(raw: String): String? = parseDecimal(raw)?.stripTrailingZeros()?.toPlainString()

// ---- display helpers ----

@StringRes
fun statusLabelRes(status: ItemStatus): Int = when (status) {
    ItemStatus.PLANNED -> R.string.status_planned
    ItemStatus.IN_PROGRESS -> R.string.status_in_progress
    ItemStatus.FINISHED -> R.string.status_finished
    ItemStatus.DROPPED -> R.string.status_dropped
}

/** Rating 0..10 as stars in half steps: 9 -> "4.5", 10 -> "5", null -> null. */
fun formatRating(rating: Int?): String? = rating?.let { if (it % 2 == 0) "${it / 2}" else "${it / 2}.5" }
