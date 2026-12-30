package lost.and.found.nav

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavBackStackEntry
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import lost.and.found.item.EditItemScreen
import lost.and.found.item.ItemDetailsScreen
import lost.and.found.item.ItemsListScreen
import lost.and.found.item.NewItemScreen
import lost.and.found.model.Model

// Every screen is a destination here. Only this file navigates: a screen just reports what happened.
@Composable
fun LostFoundNavHost() {
    val navController = rememberNavController()

    // A screen that is fading out still gets taps. Only the screen on top of the back stack may act,
    // so a second tap does nothing.
    fun NavBackStackEntry.isOnTop() = navController.currentBackStackEntry?.id == id

    NavHost(navController = navController, startDestination = ItemsListRoute) {
        composable<ItemsListRoute> { entry ->
            ItemsListScreen(
                items = Model.items,
                onItemClick = { item ->
                    if (entry.isOnTop()) navController.navigate(ItemDetailsRoute(item.id))
                },
                onReturnedChange = { item, returned ->
                    Model.update(item.id, item.copy(returned = returned))
                },
                onAddClick = {
                    if (entry.isOnTop()) navController.navigate(NewItemRoute)
                }
            )
        }

        composable<NewItemRoute> { entry ->
            NewItemScreen(
                onSave = { item ->
                    if (entry.isOnTop()) {
                        val added = Model.add(item)
                        if (added) navController.popBackStack()
                        added
                    } else {
                        true // The form is already closing: save nothing, show no error.
                    }
                },
                onCancel = { if (entry.isOnTop()) navController.popBackStack() }
            )
        }

        composable<ItemDetailsRoute> { entry ->
            val id = entry.toRoute<ItemDetailsRoute>().id
            ItemDetailsScreen(
                item = Model.find(id),
                onBack = { if (entry.isOnTop()) navController.popBackStack() },
                onEdit = {
                    if (entry.isOnTop()) navController.navigate(EditItemRoute(id))
                }
            )
        }

        composable<EditItemRoute> { entry ->
            // The id before the edit. Save and Delete find the item by it.
            val originalId = entry.toRoute<EditItemRoute>().id
            // Read once: after a save or a delete the screen must not change on the way out.
            val item = remember { Model.find(originalId) }
            EditItemScreen(
                item = item,
                onSave = { updated ->
                    if (entry.isOnTop()) {
                        val saved = Model.update(originalId, updated)
                        if (saved) {
                            // The id may be new, so the old details screen is replaced by a new one.
                            navController.navigate(ItemDetailsRoute(updated.id)) {
                                popUpTo<ItemsListRoute>()
                            }
                        }
                        saved
                    } else {
                        true // The form is already closing: save nothing, show no error.
                    }
                },
                onDelete = {
                    if (entry.isOnTop()) {
                        Model.delete(originalId)
                        // Closes the edit screen and the details of the deleted item.
                        navController.popBackStack<ItemsListRoute>(inclusive = false)
                    }
                },
                onCancel = { if (entry.isOnTop()) navController.popBackStack() }
            )
        }
    }
}
