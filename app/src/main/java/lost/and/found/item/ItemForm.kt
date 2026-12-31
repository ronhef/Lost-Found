package lost.and.found.item

import java.io.Serializable
import java.time.LocalDate
import java.time.LocalTime
import lost.and.found.model.Item

// What the two forms share: their state and what the user can do in them.

// Everything a form draws. SavedStateHandle keeps it, so it is Serializable.
data class ItemFormUiState(
    val title: String = "",
    val id: String = "",
    val phone: String = "",
    val location: String = "",
    val returned: Boolean = false,
    // null until the user picks one.
    val date: LocalDate? = null,
    val time: LocalTime? = null,
    // True after a tap on Save with an empty field.
    val showRequired: Boolean = false,
    // The id that was refused. The error disappears when the user types another id.
    val takenId: String? = null,
    // The id that was saved. While it is set, the success dialog is open.
    val savedId: String? = null,
    // True after a delete, so the app can leave the screen.
    val deleted: Boolean = false
) : Serializable {
    // The item as it is in the form right now, or null while a required field is empty.
    val item: Item?
        get() {
            if (date == null || time == null) return null
            val item = Item(title, id, phone, location, returned, date, time).trimmed()
            return if (item.isComplete()) item else null
        }
    val idTaken: Boolean get() = id.trim() == takenId
    val hasErrors: Boolean get() = idTaken || (showRequired && item == null)
}

sealed interface ItemFormEvent {
    data class TitleChanged(val title: String) : ItemFormEvent
    data class IdChanged(val id: String) : ItemFormEvent
    data class PhoneChanged(val phone: String) : ItemFormEvent
    data class LocationChanged(val location: String) : ItemFormEvent
    data class ReturnedChanged(val returned: Boolean) : ItemFormEvent
    data class DateChanged(val date: LocalDate) : ItemFormEvent
    data class TimeChanged(val time: LocalTime) : ItemFormEvent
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
    is ItemFormEvent.DateChanged -> copy(date = event.date)
    is ItemFormEvent.TimeChanged -> copy(time = event.time)
    ItemFormEvent.Save, ItemFormEvent.Delete -> this
}
