package lost.and.found.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import lost.and.found.model.Item

// Keeps the items in memory. They are gone when the app closes.
class InMemoryItemRepository : ItemRepository {
    private val _items = MutableStateFlow<List<Item>>(emptyList())
    override val items = _items.asStateFlow()

    override suspend fun find(id: String) = _items.value.find { it.id == id }

    override suspend fun add(item: Item): Boolean {
        if (isTaken(item.id)) return false
        _items.update { list -> list + item }
        return true
    }

    override suspend fun update(originalId: String, updated: Item): Boolean {
        if (!isTaken(originalId)) return false
        if (updated.id != originalId && isTaken(updated.id)) return false
        _items.update { list -> list.map { if (it.id == originalId) updated else it } }
        return true
    }

    override suspend fun delete(id: String) {
        _items.update { list -> list.filter { it.id != id } }
    }

    private fun isTaken(id: String) = _items.value.any { it.id == id }
}
