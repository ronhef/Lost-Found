package lost.and.found.data

import kotlinx.coroutines.flow.StateFlow
import lost.and.found.model.Item

// The one owner of the items. The rest of the app sees only this promise, not who keeps it.
// The changes are suspend functions, because with a database they will take time (slide 34).
interface ItemRepository {
    // Read only. It sends the list now, and again after every change.
    val items: StateFlow<List<Item>>

    suspend fun find(id: String): Item?

    // Returns false if the id is already taken.
    suspend fun add(item: Item): Boolean

    // originalId is the id before the edit, because the edit may change it.
    // Returns false if the item is not found, or the new id belongs to another item.
    suspend fun update(originalId: String, updated: Item): Boolean

    suspend fun delete(id: String)
}
