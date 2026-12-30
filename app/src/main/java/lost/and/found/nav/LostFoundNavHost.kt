package lost.and.found.nav

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
// launchSingleTop: a double tap opens a screen once.
// popBackStack names the screen to go back to, so a double tap on Back does not go too far.
@Composable
fun LostFoundNavHost() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = ItemsListRoute) {
        composable<ItemsListRoute> {
            ItemsListScreen(
                items = Model.items,
                onItemClick = { item ->
                    navController.navigate(ItemDetailsRoute(item.id)) { launchSingleTop = true }
                },
                onReturnedChange = { item, returned ->
                    Model.update(item.id, item.copy(returned = returned))
                },
                onAddClick = {
                    navController.navigate(NewItemRoute) { launchSingleTop = true }
                }
            )
        }

        composable<NewItemRoute> {
            NewItemScreen(
                onSave = { item ->
                    val added = Model.add(item)
                    if (added) navController.popBackStack<ItemsListRoute>(inclusive = false)
                    added
                },
                onCancel = { navController.popBackStack<ItemsListRoute>(inclusive = false) }
            )
        }

        composable<ItemDetailsRoute> { entry ->
            val id = entry.toRoute<ItemDetailsRoute>().id
            ItemDetailsScreen(
                item = Model.find(id),
                onBack = { navController.popBackStack<ItemsListRoute>(inclusive = false) },
                onEdit = {
                    navController.navigate(EditItemRoute(id)) { launchSingleTop = true }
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
                    val saved = Model.update(originalId, updated)
                    if (saved) {
                        // The id may be new, so the old details screen is replaced by a new one.
                        navController.navigate(ItemDetailsRoute(updated.id)) {
                            popUpTo<ItemsListRoute>()
                        }
                    }
                    saved
                },
                onDelete = {
                    Model.delete(originalId)
                    navController.popBackStack<ItemsListRoute>(inclusive = false)
                },
                onCancel = { navController.popBackStack<ItemDetailsRoute>(inclusive = false) }
            )
        }
    }
}
