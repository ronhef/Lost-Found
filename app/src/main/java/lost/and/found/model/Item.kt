package lost.and.found.model

// One lost or found item. To change it, make a copy.
data class Item(
    val title: String,
    val id: String,
    val phone: String,
    val location: String,
    val returned: Boolean = false
) {
    // Removes spaces at the ends, so "LF-1" and "LF-1 " are the same id.
    fun trimmed(): Item = copy(
        title = title.trim(),
        id = id.trim(),
        phone = phone.trim(),
        location = location.trim()
    )

    // True when no text field is empty or only spaces.
    fun isComplete(): Boolean = listOf(title, id, phone, location).all { it.isNotBlank() }
}
