package lost.and.found.item

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import java.time.LocalDate
import java.time.LocalTime
import lost.and.found.R
import lost.and.found.model.Item
import lost.and.found.ui.preview.ThemePreviews
import lost.and.found.ui.theme.LostFoundTheme
import lost.and.found.ui.theme.Sizes
import lost.and.found.ui.theme.spacing

// The details of one item, read only.
@OptIn(ExperimentalMaterial3Api::class) // TopAppBar is still marked experimental.
@Composable
fun ItemDetailsScreen(
    uiState: ItemDetailsUiState,
    onBack: () -> Unit,
    onEdit: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.item_details)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                actions = {
                    // There is nothing to edit when the item is not found.
                    if (uiState is ItemDetailsUiState.Content) {
                        TextButton(onClick = onEdit) {
                            Text(stringResource(R.string.edit))
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            when (uiState) {
                ItemDetailsUiState.NotFound -> Text(
                    text = stringResource(R.string.item_not_found),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(MaterialTheme.spacing.l)
                )

                // On a short screen the fields scroll.
                is ItemDetailsUiState.Content -> Column(
                    modifier = Modifier
                        .widthIn(max = Sizes.contentMaxWidth)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(MaterialTheme.spacing.l),
                    verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.m)
                ) {
                    val item = uiState.item
                    // The picture is decoration, so a screen reader skips it.
                    Icon(
                        painter = painterResource(R.drawable.item_picture),
                        contentDescription = null,
                        modifier = Modifier.size(Sizes.formPicture)
                    )
                    DetailField(stringResource(R.string.title), item.title)
                    DetailField(stringResource(R.string.id), item.id)
                    DetailField(stringResource(R.string.phone), item.phone)
                    DetailField(stringResource(R.string.location), item.location)
                    ReturnedField(item.returned)
                    DetailField(stringResource(R.string.date), item.date.toText())
                    DetailField(stringResource(R.string.time), item.time.toText())
                }
            }
        }
    }
}

// One field: its name, and its value below it.
@Composable
private fun DetailField(label: String, value: String) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelMedium)
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
    }
}

// The checkbox only shows the value: it cannot be changed here.
@Composable
private fun ReturnedField(returned: Boolean) {
    Row(
        // A screen reader reads the word and the checkbox together.
        modifier = Modifier.toggleable(
            value = returned,
            enabled = false,
            role = Role.Checkbox,
            onValueChange = {}
        ),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.m),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = returned, onCheckedChange = null)
        Text(text = stringResource(R.string.returned), style = MaterialTheme.typography.bodyLarge)
    }
}

@ThemePreviews
@Composable
private fun ItemDetailsPreview() {
    val item = Item(
        title = "Black backpack", id = "LF-1024", phone = "050", location = "Library",
        date = LocalDate.of(2026, 3, 5), time = LocalTime.of(10, 15)
    )
    LostFoundTheme {
        ItemDetailsScreen(ItemDetailsUiState.Content(item), onBack = {}, onEdit = {})
    }
}

@ThemePreviews
@Composable
private fun ItemNotFoundPreview() {
    LostFoundTheme {
        ItemDetailsScreen(ItemDetailsUiState.NotFound, onBack = {}, onEdit = {})
    }
}
