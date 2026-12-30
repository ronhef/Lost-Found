package lost.and.found.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import lost.and.found.model.Item

// Keeps the items in memory. They are gone when the app closes.
class InMemoryItemRepository : ItemRepository {
    private val _items = MutableStateFlow<List<Item>>(emptyList())
    override val items = _items.asStateFlow()

    override fun find(id: String): Item? = _items.value.find { it.id == id }

    override fun add(item: Item): Boolean {
        if (find(item.id) != null) return false
        _items.update { list -> list + item }
        return true
    }

    override fun update(originalId: String, updated: Item): Boolean {
        if (find(originalId) == null) return false
        if (updated.id != originalId && find(updated.id) != null) return false
        _items.update { list -> list.map { if (it.id == originalId) updated else it } }
        return true
    }

    override fun delete(id: String) {
        _items.update { list -> list.filter { it.id != id } }
    }
}
