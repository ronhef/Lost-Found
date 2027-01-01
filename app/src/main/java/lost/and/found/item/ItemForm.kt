package lost.and.found.item

import java.io.Serializable
import lost.and.found.model.Item

// What the two forms share: their state and what the user can do in them.

// Everything a form draws. SavedStateHandle keeps it, so it is Serializable.
data class ItemFormUiState(
    val title: String = "",
    val id: String = "",
    val phone: String = "",
    val location: String = "",
    val returned: Boolean = false,
    // True after a tap on Save with an empty field.
    val showRequired: Boolean = false,
    // The id that was refused. The error disappears when the user types another id.
    val takenId: String? = null,
    // The id that was saved. While it is set, the success dialog is open.
    val savedId: String? = null,
    // True after a delete, so the app can leave the screen.
    val deleted: Boolean = false
) : Serializable {
    // The item as it is typed right now.
    val item: Item get() = Item(title, id, phone, location, returned).trimmed()
    val idTaken: Boolean get() = item.id == takenId
    val hasErrors: Boolean get() = idTaken || (showRequired && !item.isComplete())
}

sealed interface ItemFormEvent {
    data class TitleChanged(val title: String) : ItemFormEvent
    data class IdChanged(val id: String) : ItemFormEvent
    data class PhoneChanged(val phone: String) : ItemFormEvent
    data class LocationChanged(val location: String) : ItemFormEvent
    data class ReturnedChanged(val returned: Boolean) : ItemFormEvent
    data object Save : ItemFormEvent
    data object Delete : ItemFormEvent // Only the edit form has this button.
}

// The form after the user changed a field. Save and Delete change no field.
fun ItemFormUiState.after(event: ItemFormEvent): ItemFormUiState = when (event) {
    is ItemFormEvent.TitleChanged -> copy(title = event.title)
    is ItemFormEvent.IdChanged -> copy(id = event.id)
    is ItemFormEvent.PhoneChanged -> copy(phone = event.phone)
    is ItemFormEvent.LocationChanged -> copy(location = event.location)
    is ItemFormEvent.ReturnedChanged -> copy(returned = event.returned)
    ItemFormEvent.Save, ItemFormEvent.Delete -> this
}
