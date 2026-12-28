package lost.and.found.item

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import lost.and.found.R
import lost.and.found.model.Item
import lost.and.found.ui.preview.ThemePreviews
import lost.and.found.ui.theme.LostFoundTheme
import lost.and.found.ui.theme.Sizes
import lost.and.found.ui.theme.spacing

// The edit form. item is null when the id is not found.
// onSave returns false when another item already uses the id.
@OptIn(ExperimentalMaterial3Api::class) // TopAppBar is still marked experimental.
@Composable
fun EditItemScreen(
    item: Item?,
    onSave: (Item) -> Boolean,
    onDelete: () -> Unit,
    onCancel: () -> Unit
) {
    Scaffold(
        modifier = Modifier.imePadding(), // The keyboard does not hide the form.
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.edit_item)) },
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            if (item == null) {
                Text(
                    text = stringResource(R.string.item_not_found),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(MaterialTheme.spacing.l)
                )
            } else {
                EditItemForm(item, onSave, onDelete, onCancel)
            }
        }
    }
}

// The fields and the three buttons. It starts with the values of the item.
@Composable
private fun EditItemForm(
    item: Item,
    onSave: (Item) -> Boolean,
    onDelete: () -> Unit,
    onCancel: () -> Unit
) {
    // rememberSaveable: what the user typed survives rotation.
    var title by rememberSaveable { mutableStateOf(item.title) }
    var id by rememberSaveable { mutableStateOf(item.id) }
    var phone by rememberSaveable { mutableStateOf(item.phone) }
    var location by rememberSaveable { mutableStateOf(item.location) }
    var returned by rememberSaveable { mutableStateOf(item.returned) }
    var showRequired by rememberSaveable { mutableStateOf(false) }
    // The id that was refused. The error disappears when the user types another id.
    var takenId by rememberSaveable { mutableStateOf<String?>(null) }

    // The item as it is typed right now.
    val updated = Item(
        title = title,
        id = id,
        phone = phone,
        location = location,
        returned = returned
    ).trimmed()
    val idTaken = updated.id == takenId
    val hasErrors = idTaken || (showRequired && !updated.isComplete())

    fun save() {
        if (!updated.isComplete()) {
            showRequired = true
        } else if (!onSave(updated)) {
            takenId = updated.id
        }
    }

    // SpaceBetween puts the buttons at the bottom. On a short screen everything scrolls.
    Column(
        modifier = Modifier
            .widthIn(max = Sizes.contentMaxWidth)
            .fillMaxHeight()
            .verticalScroll(rememberScrollState())
            .padding(MaterialTheme.spacing.l),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        ItemFields(
            title = title, onTitleChange = { title = it },
            id = id, onIdChange = { id = it },
            phone = phone, onPhoneChange = { phone = it },
            location = location, onLocationChange = { location = it },
            returned = returned, onReturnedChange = { returned = it },
            showRequired = showRequired,
            idTaken = idTaken
        )
        Column(
            modifier = Modifier.padding(top = MaterialTheme.spacing.s),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s)
        ) {
            // On a short screen the field with the error may be scrolled out of sight.
            if (hasErrors) {
                Text(
                    text = stringResource(R.string.error_not_saved),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            // Delete has its own line: three buttons in one line break words at font size 200%.
            OutlinedButton(onClick = onDelete, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.delete))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s)) {
                OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.cancel))
                }
                Button(onClick = { save() }, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.save))
                }
            }
        }
    }
}

@ThemePreviews
@Composable
private fun EditItemPreview() {
    val item = Item(title = "Black backpack", id = "LF-1024", phone = "050", location = "Library")
    LostFoundTheme {
        EditItemScreen(item, onSave = { true }, onDelete = {}, onCancel = {})
    }
}

@ThemePreviews
@Composable
private fun EditItemNotFoundPreview() {
    LostFoundTheme {
        EditItemScreen(null, onSave = { true }, onDelete = {}, onCancel = {})
    }
}
