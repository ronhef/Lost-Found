package lost.and.found.item

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import lost.and.found.data.ItemRepository

// The "brain" of the new item form.
class NewItemViewModel(
    private val repository: ItemRepository,
    private val saved: SavedStateHandle
) : ViewModel() {

    // The form lives in SavedStateHandle: it survives rotation and a killed app (slide 24).
    val uiState: StateFlow<ItemFormUiState> = saved.getStateFlow(FORM, ItemFormUiState())

    fun onEvent(event: ItemFormEvent) {
        // After a save the form is closing: nothing changes any more.
        if (uiState.value.savedId != null) return
        if (event == ItemFormEvent.Save) save() else saved[FORM] = uiState.value.after(event)
    }

    private fun save() {
        val item = uiState.value.item
        if (!item.isComplete()) {
            saved[FORM] = uiState.value.copy(showRequired = true)
            return
        }
        viewModelScope.launch {
            saved[FORM] = if (repository.add(item)) {
                uiState.value.copy(savedId = item.id)
            } else {
                uiState.value.copy(takenId = item.id)
            }
        }
    }

    private companion object {
        const val FORM = "form"
    }
}
