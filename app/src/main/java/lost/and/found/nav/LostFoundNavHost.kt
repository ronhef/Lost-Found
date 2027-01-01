package lost.and.found.nav

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import lost.and.found.data.ItemRepository
import lost.and.found.item.EditItemScreen
import lost.and.found.item.EditItemUiState
import lost.and.found.item.EditItemViewModel
import lost.and.found.item.ItemDetailsScreen
import lost.and.found.item.ItemDetailsViewModel
import lost.and.found.item.ItemsListScreen
import lost.and.found.item.ItemsListViewModel
import lost.and.found.item.NewItemScreen
import lost.and.found.item.NewItemViewModel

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
            val viewModel = viewModel { NewItemViewModel(repository, createSavedStateHandle()) }
            val form by viewModel.uiState.collectAsStateWithLifecycle()
            NewItemScreen(
                form = form,
                // A form that is closing must not save.
                onEvent = { event -> if (entry.isOnTop()) viewModel.onEvent(event) },
                // After a save only the dialog leaves the form, so a quick Cancel cannot skip it.
                onCancel = {
                    val savedId = viewModel.uiState.value.savedId
                    if (entry.isOnTop() && savedId == null) navController.popBackStack()
                },
                onSavedClose = { if (entry.isOnTop()) navController.popBackStack() }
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
            val viewModel = viewModel {
                EditItemViewModel(originalId, repository, createSavedStateHandle())
            }
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            // Leave because the state says the item is gone, not right after the tap.
            val deleted = (uiState as? EditItemUiState.Form)?.form?.deleted == true
            LaunchedEffect(deleted) {
                // Closes the edit screen and the details of the deleted item.
                if (deleted) navController.popBackStack<ItemsListRoute>(inclusive = false)
            }

            EditItemScreen(
                uiState = uiState,
                // A screen that is closing must not save or delete.
                onEvent = { event -> if (entry.isOnTop()) viewModel.onEvent(event) },
                // After a save only the dialog leaves the form.
                onCancel = {
                    val savedId = (viewModel.uiState.value as? EditItemUiState.Form)?.form?.savedId
                    if (entry.isOnTop() && savedId == null) navController.popBackStack()
                },
                onSavedClose = { savedId ->
                    if (entry.isOnTop()) {
                        // The id may be new, so the old details screen is replaced by a new one.
                        navController.navigate(ItemDetailsRoute(savedId)) {
                            popUpTo<ItemsListRoute>()
                        }
                    }
                }
            )
        }
    }
}
