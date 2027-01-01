package lost.and.found.item

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import lost.and.found.data.ItemRepository
import lost.and.found.model.Item

// What the edit screen draws: the form, or "not found".
sealed interface EditItemUiState {
    data object NotFound : EditItemUiState
    data class Form(val form: ItemFormUiState) : EditItemUiState
}

// The "brain" of the edit form. originalId is the id before the edit, because the edit may change it.
class EditItemViewModel(
    private val originalId: String,
    private val repository: ItemRepository,
    private val saved: SavedStateHandle
) : ViewModel() {

    // The item as it was when the screen opened.
    private val original: Item? = repository.items.value.find { it.id == originalId }

    // Starts with the item's values. If the app was killed, what was typed comes back instead.
    private val form: StateFlow<ItemFormUiState> = saved.getStateFlow(FORM, formOf(original))

    // A killed app loses its items, so a form that comes back may have no item any more.
    private val notFound = original == null && form.value.savedId == null

    val uiState: StateFlow<EditItemUiState> = form
        .map { form -> stateOf(form) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = stateOf(form.value)
        )

    fun onEvent(event: ItemFormEvent) {
        // After a save or a delete the form is closing: nothing changes any more.
        if (form.value.savedId != null || form.value.deleted) return
        when (event) {
            ItemFormEvent.Save -> save()
            ItemFormEvent.Delete -> delete()
            else -> saved[FORM] = form.value.after(event)
        }
    }

    private fun save() {
        val updated = form.value.item
        if (updated == null) {
            saved[FORM] = form.value.copy(showRequired = true)
            return
        }
        viewModelScope.launch {
            saved[FORM] = if (repository.update(originalId, updated)) {
                form.value.copy(savedId = updated.id)
            } else {
                form.value.copy(takenId = updated.id)
            }
        }
    }

    private fun delete() {
        viewModelScope.launch {
            repository.delete(originalId)
            saved[FORM] = form.value.copy(deleted = true)
        }
    }

    private fun stateOf(form: ItemFormUiState): EditItemUiState =
        if (notFound) EditItemUiState.NotFound else EditItemUiState.Form(form)

    private fun formOf(item: Item?): ItemFormUiState =
        if (item == null) {
            ItemFormUiState()
        } else {
            ItemFormUiState(
                title = item.title,
                id = item.id,
                phone = item.phone,
                location = item.location,
                returned = item.returned,
                date = item.date,
                time = item.time
            )
        }

    private companion object {
        const val FORM = "form"
    }
}
