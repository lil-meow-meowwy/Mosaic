package com.Lumiam.mosaic.ui.item.detail

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Lumiam.mosaic.R
import com.Lumiam.mosaic.domain.ExtraKeys
import com.Lumiam.mosaic.domain.Item
import com.Lumiam.mosaic.domain.ItemStatus
import com.Lumiam.mosaic.domain.TabType
import com.Lumiam.mosaic.ui.AppViewModelProvider
import com.Lumiam.mosaic.ui.item.extraFieldsFor
import com.Lumiam.mosaic.ui.item.formatRating
import com.Lumiam.mosaic.ui.item.statusLabelRes
import java.text.DateFormat
import java.util.Date

@Composable
fun ItemDetailScreen(
    itemId: String,
    onBack: () -> Unit,
    onEdit: (tabId: String) -> Unit,
    onDeleted: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ItemDetailViewModel = viewModel(factory = AppViewModelProvider.itemDetail(itemId)),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnDeleted by rememberUpdatedState(onDeleted)
    LaunchedEffect(viewModel) { viewModel.deleted.collect { currentOnDeleted() } }

    ItemDetailContent(
        state = state,
        onBack = onBack,
        onEdit = { item -> onEdit(item.tabId) },
        onDelete = viewModel::delete,
        onSetStatus = viewModel::setStatus,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDetailContent(
    state: ItemDetailUiState,
    onBack: () -> Unit,
    onEdit: (Item) -> Unit,
    onDelete: () -> Unit,
    onSetStatus: (ItemStatus) -> Unit,
    modifier: Modifier = Modifier,
) {
    val found = state as? ItemDetailUiState.Found
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.detail_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag(DetailTags.BACK)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
                actions = {
                    if (found != null) {
                        IconButton(onClick = { onEdit(found.item) }, modifier = Modifier.testTag(DetailTags.EDIT)) {
                            Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.action_edit))
                        }
                        IconButton(onClick = onDelete, modifier = Modifier.testTag(DetailTags.DELETE)) {
                            Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.action_delete))
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        when (state) {
            ItemDetailUiState.Loading -> Box(Modifier.fillMaxSize().padding(innerPadding), Alignment.Center) {
                CircularProgressIndicator()
            }

            ItemDetailUiState.NotFound -> Box(Modifier.fillMaxSize().padding(innerPadding), Alignment.Center) {
                Text(stringResource(R.string.form_not_found), modifier = Modifier.testTag(DetailTags.NOT_FOUND))
            }

            is ItemDetailUiState.Found -> DetailBody(
                item = state.item,
                tabType = state.tabType,
                onSetStatus = onSetStatus,
                modifier = Modifier.padding(innerPadding),
            )
        }
    }
}

@Composable
private fun DetailBody(
    item: Item,
    tabType: TabType,
    onSetStatus: (ItemStatus) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dateFormat = remember { DateFormat.getDateInstance(DateFormat.MEDIUM) }

    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = item.title,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.testTag(DetailTags.TITLE),
        )

        // Status shortcut: tap a chip to change it right here.
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ItemStatus.entries.forEach { status ->
                FilterChip(
                    selected = status == item.status,
                    onClick = { onSetStatus(status) },
                    label = { Text(stringResource(statusLabelRes(status))) },
                    modifier = Modifier.testTag(DetailTags.status(status)),
                )
            }
        }

        formatRating(item.rating)?.let { stars ->
            LabeledValue(
                label = stringResource(R.string.form_field_rating),
                value = "★ ${stringResource(R.string.form_rating_value, stars)}",
                modifier = Modifier.testTag(DetailTags.RATING),
            )
        }

        extraFieldsFor(tabType).forEach { spec ->
            val value = item.extras[spec.key]?.takeIf { it.isNotBlank() } ?: return@forEach
            LabeledValue(
                label = stringResource(spec.label),
                value = if (spec.key == ExtraKeys.HOURS_PLAYED) stringResource(R.string.hours_format, value) else value,
                modifier = Modifier.testTag(DetailTags.extra(spec.key)),
            )
        }

        LabeledValue(
            label = stringResource(R.string.form_field_notes),
            value = item.notes.ifBlank { stringResource(R.string.detail_no_notes) },
            modifier = Modifier.testTag(DetailTags.NOTES),
        )

        Column {
            Text(
                text = stringResource(R.string.detail_added, dateFormat.format(Date(item.createdAt))),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = stringResource(R.string.detail_updated, dateFormat.format(Date(item.updatedAt))),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun LabeledValue(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}

object DetailTags {
    const val BACK = "detail-back"
    const val EDIT = "detail-edit"
    const val DELETE = "detail-delete"
    const val TITLE = "detail-title"
    const val NOTES = "detail-notes"
    const val RATING = "detail-rating"
    const val NOT_FOUND = "detail-not-found"
    fun status(status: ItemStatus) = "detail-status-${status.name}"
    fun extra(key: String) = "detail-extra-$key"
}
