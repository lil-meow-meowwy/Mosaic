package com.Lumiam.mosaic.ui.item.edit

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.rememberSliderState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Lumiam.mosaic.R
import com.Lumiam.mosaic.domain.ItemStatus
import com.Lumiam.mosaic.ui.AppViewModelProvider
import com.Lumiam.mosaic.ui.item.ExtraKind
import com.Lumiam.mosaic.ui.item.extraFieldsFor
import com.Lumiam.mosaic.ui.item.formatRating
import com.Lumiam.mosaic.ui.item.statusLabelRes
import com.Lumiam.mosaic.ui.item.validateForm
import kotlin.math.roundToInt

@Composable
fun ItemEditScreen(
    tabId: String,
    itemId: String?,
    onBack: () -> Unit,
    onSaved: (itemId: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ItemEditViewModel = viewModel(factory = AppViewModelProvider.itemEdit(tabId, itemId)),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnSaved by rememberUpdatedState(onSaved)
    LaunchedEffect(viewModel) { viewModel.saved.collect { currentOnSaved(it) } }

    ItemEditContent(
        state = state,
        onBack = onBack,
        onTitleChange = viewModel::onTitleChange,
        onStatusChange = viewModel::onStatusChange,
        onRatingChange = viewModel::onRatingChange,
        onNotesChange = viewModel::onNotesChange,
        onExtraChange = viewModel::onExtraChange,
        onSave = viewModel::save,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemEditContent(
    state: ItemFormUiState,
    onBack: () -> Unit,
    onTitleChange: (String) -> Unit,
    onStatusChange: (ItemStatus) -> Unit,
    onRatingChange: (Int?) -> Unit,
    onNotesChange: (String) -> Unit,
    onExtraChange: (key: String, value: String) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(if (state.isEditing) R.string.form_title_edit else R.string.form_title_add))
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag(EditTags.BACK)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
            )
        },
    ) { innerPadding ->
        when {
            state.isLoading -> Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            state.notFound -> Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.form_not_found), modifier = Modifier.testTag(EditTags.NOT_FOUND))
            }

            else -> FormBody(
                state = state,
                onTitleChange = onTitleChange,
                onStatusChange = onStatusChange,
                onRatingChange = onRatingChange,
                onNotesChange = onNotesChange,
                onExtraChange = onExtraChange,
                onSave = onSave,
                modifier = Modifier.padding(innerPadding),
            )
        }
    }
}

@Composable
private fun FormBody(
    state: ItemFormUiState,
    onTitleChange: (String) -> Unit,
    onStatusChange: (ItemStatus) -> Unit,
    onRatingChange: (Int?) -> Unit,
    onNotesChange: (String) -> Unit,
    onExtraChange: (String, String) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val fields = state.fields
    val specs = extraFieldsFor(state.tabType)
    val errors = validateForm(fields, specs)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        OutlinedTextField(
            value = fields.title,
            onValueChange = onTitleChange,
            label = { Text(stringResource(R.string.form_field_title)) },
            singleLine = true,
            isError = state.showErrors && errors.titleBlank,
            supportingText = {
                if (state.showErrors && errors.titleBlank) Text(stringResource(R.string.form_error_title))
            },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth().testTag(EditTags.TITLE),
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.form_field_status), style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ItemStatus.entries.forEach { status ->
                    FilterChip(
                        selected = status == fields.status,
                        onClick = { onStatusChange(status) },
                        label = { Text(stringResource(statusLabelRes(status))) },
                        modifier = Modifier.testTag(EditTags.status(status)),
                    )
                }
            }
        }

        RatingField(rating = fields.rating, onRatingChange = onRatingChange)

        specs.forEach { spec ->
            val invalid = state.showErrors && spec.key in errors.invalidExtraKeys
            OutlinedTextField(
                value = fields.extras[spec.key].orEmpty(),
                onValueChange = { onExtraChange(spec.key, it) },
                label = { Text(stringResource(spec.label)) },
                singleLine = true,
                isError = invalid,
                supportingText = { if (invalid) Text(stringResource(R.string.form_error_number)) },
                keyboardOptions = KeyboardOptions(
                    keyboardType = if (spec.kind == ExtraKind.DECIMAL) KeyboardType.Decimal else KeyboardType.Text,
                    imeAction = ImeAction.Next,
                ),
                modifier = Modifier.fillMaxWidth().testTag(EditTags.extra(spec.key)),
            )
        }

        OutlinedTextField(
            value = fields.notes,
            onValueChange = onNotesChange,
            label = { Text(stringResource(R.string.form_field_notes)) },
            minLines = 3,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.fillMaxWidth().testTag(EditTags.NOTES),
        )

        if (state.saveFailed) {
            Text(
                text = stringResource(R.string.form_save_failed),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.testTag(EditTags.SAVE_FAILED),
            )
        }

        Button(
            onClick = onSave,
            enabled = !state.isSaving,
            modifier = Modifier.fillMaxWidth().testTag(EditTags.SAVE),
        ) {
            Text(stringResource(R.string.action_save))
        }
        Spacer(Modifier.padding(bottom = 8.dp))
    }
}

/** 0-5 stars in half steps (stored as 0..10). Null = not rated. */
@Composable
private fun RatingField(rating: Int?, onRatingChange: (Int?) -> Unit) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.form_field_rating),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = formatRating(rating)?.let { stringResource(R.string.form_rating_value, it) }
                    ?: stringResource(R.string.form_rating_none),
                modifier = Modifier.testTag(EditTags.RATING_VALUE),
            )
            if (rating != null) {
                TextButton(onClick = { onRatingChange(null) }, modifier = Modifier.testTag(EditTags.RATING_CLEAR)) {
                    Text(stringResource(R.string.action_clear))
                }
            }
        }
        val sliderState = rememberSliderState(value = (rating ?: 0).toFloat(), steps = 9, trackRange = 0f..10f)
        // The form state is the source of truth: keep the slider in step when it changes (e.g. Clear).
        sliderState.value = (rating ?: 0).toFloat()
        Slider(
            state = sliderState,
            onValueChange = { onRatingChange(it.roundToInt()) },
            modifier = Modifier.testTag(EditTags.RATING_SLIDER),
        )
    }
}

object EditTags {
    const val BACK = "edit-back"
    const val TITLE = "field-title"
    const val NOTES = "field-notes"
    const val SAVE = "edit-save"
    const val SAVE_FAILED = "edit-save-failed"
    const val NOT_FOUND = "edit-not-found"
    const val RATING_SLIDER = "rating-slider"
    const val RATING_VALUE = "rating-value"
    const val RATING_CLEAR = "rating-clear"
    fun status(status: ItemStatus) = "status-${status.name}"
    fun extra(key: String) = "field-$key"
}
