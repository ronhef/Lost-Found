package lost.and.found.model

// One lost or found item. To change it, make a copy.
data class Item(
    val title: String,
    val id: String,
    val phone: String,
    val location: String,
    val returned: Boolean = false
)
