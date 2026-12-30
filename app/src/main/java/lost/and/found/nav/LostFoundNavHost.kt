package lost.and.found.nav

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import lost.and.found.data.ItemRepository
import lost.and.found.item.EditItemScreen
import lost.and.found.item.ItemDetailsScreen
import lost.and.found.item.ItemDetailsViewModel
import lost.and.found.item.ItemsListScreen
import lost.and.found.item.ItemsListViewModel
import lost.and.found.item.NewItemScreen

// Every screen is a destination here. Only this file navigates: a screen just reports what happened.
@Composable
fun LostFoundNavHost(repository: ItemRepository) {
    val navController = rememberNavController()

    // A screen that is fading out still gets taps. Only the screen on top of the back stack may act,
    // so a second tap does nothing.
    fun NavBackStackEntry.isOnTop() = navController.currentBackStackEntry?.id == id

    NavHost(navController = navController, startDestination = ItemsListRoute) {
        composable<ItemsListRoute> { entry ->
            // Created once for this destination, so it survives rotation.
            val viewModel = viewModel { ItemsListViewModel(repository) }
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            ItemsListScreen(
                uiState = uiState,
                onEvent = viewModel::onEvent,
                onItemClick = { item ->
                    if (entry.isOnTop()) navController.navigate(ItemDetailsRoute(item.id))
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
                        val added = repository.add(item)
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
            val viewModel = viewModel { ItemDetailsViewModel(id, repository) }
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            ItemDetailsScreen(
                uiState = uiState,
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
            val item = remember { repository.find(originalId) }
            EditItemScreen(
                item = item,
                onSave = { updated ->
                    if (entry.isOnTop()) {
                        val saved = repository.update(originalId, updated)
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
                        repository.delete(originalId)
                        // Closes the edit screen and the details of the deleted item.
                        navController.popBackStack<ItemsListRoute>(inclusive = false)
                    }
                },
                onCancel = { if (entry.isOnTop()) navController.popBackStack() }
            )
        }
    }
}
