package lost.and.found.nav

import kotlinx.serialization.Serializable

// The destinations of the app. A route carries only the item's id, never the whole item.

@Serializable
data object ItemsListRoute

@Serializable
data object NewItemRoute

@Serializable
data class ItemDetailsRoute(val id: String)

@Serializable
data class EditItemRoute(val id: String)
