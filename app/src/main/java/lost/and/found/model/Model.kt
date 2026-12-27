package lost.and.found.model

import androidx.compose.runtime.mutableStateListOf

// The in-memory model that all the screens share. It is gone when the app closes.
object Model {
    private val _items = mutableStateListOf<Item>()

    // Read only from outside. Compose redraws when the list changes.
    val items: List<Item> get() = _items

    fun find(id: String): Item? = _items.find { it.id == id }

    // Returns false if the id is already taken.
    fun add(item: Item): Boolean {
        if (find(item.id) != null) return false
        _items.add(item)
        return true
    }

    // originalId is the id before the edit, because the edit may change it.
    // Returns false if the item is not found, or the new id belongs to another item.
    fun update(originalId: String, updated: Item): Boolean {
        val index = _items.indexOfFirst { it.id == originalId }
        if (index == -1) return false
        if (updated.id != originalId && find(updated.id) != null) return false
        _items[index] = updated
        return true
    }

    fun delete(id: String) {
        _items.removeAll { it.id == id }
    }
}
