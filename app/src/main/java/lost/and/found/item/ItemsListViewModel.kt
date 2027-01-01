package lost.and.found.item

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import lost.and.found.data.ItemRepository
import lost.and.found.model.Item

// Everything the list screen draws.
data class ItemsListUiState(val items: List<Item> = emptyList())

// What the user can do here that changes data. Moving between screens is the NavHost's job.
sealed interface ItemsListEvent {
    data class ReturnedChanged(val id: String, val returned: Boolean) : ItemsListEvent
}

// The "brain" of the list screen. It survives rotation.
class ItemsListViewModel(private val repository: ItemRepository) : ViewModel() {

    // Every time the repository's list changes, a new state is built from it.
    val uiState: StateFlow<ItemsListUiState> = repository.items
        .map { items -> ItemsListUiState(items) }
        .stateIn(
            scope = viewModelScope,
            // Stops 5 seconds after the screen stops reading. A rotation takes less.
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ItemsListUiState(repository.items.value)
        )

    // The only way in.
    fun onEvent(event: ItemsListEvent) {
        when (event) {
            is ItemsListEvent.ReturnedChanged -> viewModelScope.launch {
                // Change the item as the repository has it now, not as the screen last saw it.
                val item = repository.find(event.id) ?: return@launch
                repository.update(event.id, item.copy(returned = event.returned))
            }
        }
    }
}
