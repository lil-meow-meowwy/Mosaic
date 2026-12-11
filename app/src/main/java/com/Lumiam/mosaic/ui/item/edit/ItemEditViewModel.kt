package com.Lumiam.mosaic.ui.item.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Lumiam.mosaic.data.repository.ItemRepository
import com.Lumiam.mosaic.data.repository.TabRepository
import com.Lumiam.mosaic.domain.Item
import com.Lumiam.mosaic.domain.ItemStatus
import com.Lumiam.mosaic.domain.TabType
import com.Lumiam.mosaic.ui.item.ItemFormFields
import com.Lumiam.mosaic.ui.item.buildExtras
import com.Lumiam.mosaic.ui.item.extraFieldsFor
import com.Lumiam.mosaic.ui.item.toFormFields
import com.Lumiam.mosaic.ui.item.validateForm
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ItemFormUiState(
    val isLoading: Boolean = true,
    /** True when the tab, or the item being edited, does not exist (any more). */
    val notFound: Boolean = false,
    val isEditing: Boolean = false,
    val tabType: TabType = TabType.CUSTOM,
    val fields: ItemFormFields = ItemFormFields(),
    /** Errors are only shown after the first save attempt. */
    val showErrors: Boolean = false,
    val isSaving: Boolean = false,
    val saveFailed: Boolean = false,
)

/** Add (itemId = null) or edit an item. Emits the saved item's id on [saved]. */
class ItemEditViewModel(
    private val tabId: String,
    private val itemId: String?,
    private val tabs: TabRepository,
    private val items: ItemRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ItemFormUiState(isEditing = itemId != null))
    val uiState: StateFlow<ItemFormUiState> = _uiState.asStateFlow()

    private val savedEvents = Channel<String>(Channel.BUFFERED)
    val saved: Flow<String> = savedEvents.receiveAsFlow()

    private var original: Item? = null

    init {
        viewModelScope.launch { load() }
    }

    private suspend fun load() {
        val tab = tabs.getTab(tabId)
        val existing = itemId?.let { items.getItem(it) }
        if (tab == null || (itemId != null && existing == null)) {
            _uiState.update { it.copy(isLoading = false, notFound = true) }
            return
        }
        original = existing
        _uiState.update {
            it.copy(isLoading = false, tabType = tab.type, fields = existing?.toFormFields() ?: it.fields)
        }
    }

    fun onTitleChange(title: String) = updateFields { copy(title = title) }
    fun onStatusChange(status: ItemStatus) = updateFields { copy(status = status) }
    fun onRatingChange(rating: Int?) = updateFields { copy(rating = rating) }
    fun onNotesChange(notes: String) = updateFields { copy(notes = notes) }
    fun onExtraChange(key: String, value: String) = updateFields { copy(extras = extras + (key to value)) }

    private fun updateFields(change: ItemFormFields.() -> ItemFormFields) {
        _uiState.update { it.copy(fields = it.fields.change(), saveFailed = false) }
    }

    fun save() {
        val state = _uiState.value
        if (state.isLoading || state.notFound || state.isSaving) return

        val specs = extraFieldsFor(state.tabType)
        if (validateForm(state.fields, specs).hasErrors) {
            _uiState.update { it.copy(showErrors = true) }
            return
        }

        _uiState.update { it.copy(isSaving = true, saveFailed = false) }
        viewModelScope.launch {
            try {
                val fields = state.fields
                val extras = buildExtras(fields.extras, specs, original?.extras.orEmpty())
                val current = original
                val saved = if (current == null) {
                    items.add(
                        tabId = tabId,
                        title = fields.title,
                        status = fields.status,
                        rating = fields.rating,
                        notes = fields.notes,
                        extras = extras,
                    )
                } else {
                    items.update(
                        current.copy(
                            title = fields.title,
                            status = fields.status,
                            rating = fields.rating,
                            notes = fields.notes,
                            extras = extras,
                        ),
                    )
                }
                savedEvents.send(saved.id)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.update { it.copy(isSaving = false, saveFailed = true) }
            }
        }
    }
}
