package lost.and.found.item

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import java.time.LocalDate
import java.time.LocalTime
import lost.and.found.R
import lost.and.found.model.Item
import lost.and.found.ui.preview.ThemePreviews
import lost.and.found.ui.theme.LostFoundTheme
import lost.and.found.ui.theme.Sizes
import lost.and.found.ui.theme.spacing

// The items list screen. It only shows the state and reports what the user did.
@OptIn(ExperimentalMaterial3Api::class) // TopAppBar is still marked experimental.
@Composable
fun ItemsListScreen(
    uiState: ItemsListUiState,
    onEvent: (ItemsListEvent) -> Unit,
    onItemClick: (Item) -> Unit,
    onAddClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.items_list)) },
                actions = {
                    IconButton(onClick = onAddClick) {
                        Icon(
                            painter = painterResource(R.drawable.ic_add),
                            contentDescription = stringResource(R.string.new_item)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        // innerPadding keeps the content below the title bar.
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            if (uiState.items.isEmpty()) {
                Text(
                    text = stringResource(R.string.no_items),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(MaterialTheme.spacing.l)
                )
            } else {
                LazyColumn(
                    // On a tablet the list stays in the middle and does not fill the width.
                    modifier = Modifier.align(Alignment.TopCenter).widthIn(max = Sizes.contentMaxWidth),
                    contentPadding = PaddingValues(
                        horizontal = MaterialTheme.spacing.l,
                        vertical = MaterialTheme.spacing.s
                    ),
                    verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s)
                ) {
                    items(uiState.items, key = { it.id }) { item ->
                        ItemRow(
                            item = item,
                            onClick = { onItemClick(item) },
                            onReturnedChange = { returned ->
                                onEvent(ItemsListEvent.ReturnedChanged(item.id, returned))
                            }
                        )
                    }
                }
            }
        }
    }
}

@ThemePreviews
@Composable
private fun ItemsListPreview() {
    val items = listOf(
        Item(
            title = "Black backpack", id = "LF-1024", phone = "050", location = "Library",
            date = LocalDate.of(2026, 3, 5), time = LocalTime.of(10, 15)
        ),
        Item(
            title = "Student card", id = "LF-1025", phone = "050", location = "Gym", returned = true,
            date = LocalDate.of(2026, 3, 5), time = LocalTime.of(10, 15)
        )
    )
    LostFoundTheme {
        ItemsListScreen(ItemsListUiState(items), onEvent = {}, onItemClick = {}, onAddClick = {})
    }
}

@ThemePreviews
@Composable
private fun EmptyItemsListPreview() {
    LostFoundTheme {
        ItemsListScreen(ItemsListUiState(), onEvent = {}, onItemClick = {}, onAddClick = {})
    }
}
