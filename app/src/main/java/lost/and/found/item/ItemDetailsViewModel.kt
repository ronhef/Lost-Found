package lost.and.found.item

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import lost.and.found.data.ItemRepository
import lost.and.found.model.Item

// What the details screen draws. It is one of two cases, never both (lecture 7, slide 21).
sealed interface ItemDetailsUiState {
    data object NotFound : ItemDetailsUiState
    data class Content(val item: Item) : ItemDetailsUiState
}

// The details are read only, so there is nothing to send in: no events and no onEvent.
class ItemDetailsViewModel(private val id: String, repository: ItemRepository) : ViewModel() {

    val uiState: StateFlow<ItemDetailsUiState> = repository.items
        .map { items -> stateOf(items) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = stateOf(repository.items.value)
        )

    // Looks for the item with this screen's id in the list.
    private fun stateOf(items: List<Item>): ItemDetailsUiState {
        val item = items.find { it.id == id }
        return if (item == null) ItemDetailsUiState.NotFound else ItemDetailsUiState.Content(item)
    }
}
