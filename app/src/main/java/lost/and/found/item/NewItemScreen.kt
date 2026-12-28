package lost.and.found.item

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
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

// The new item form. onSave returns false when another item already uses the id.
@OptIn(ExperimentalMaterial3Api::class) // TopAppBar is still marked experimental.
@Composable
fun NewItemScreen(
    onSave: (Item) -> Boolean,
    onCancel: () -> Unit
) {
    // rememberSaveable: what the user typed survives rotation.
    var title by rememberSaveable { mutableStateOf("") }
    var id by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var location by rememberSaveable { mutableStateOf("") }
    var returned by rememberSaveable { mutableStateOf(false) }
    var showRequired by rememberSaveable { mutableStateOf(false) }
    // The id that was refused. The error disappears when the user types another id.
    var takenId by rememberSaveable { mutableStateOf<String?>(null) }

    // The item as it is typed right now.
    val item = Item(
        title = title,
        id = id,
        phone = phone,
        location = location,
        returned = returned
    ).trimmed()
    val idTaken = item.id == takenId
    val hasErrors = idTaken || (showRequired && !item.isComplete())

    fun save() {
        if (!item.isComplete()) {
            showRequired = true
        } else if (!onSave(item)) {
            takenId = item.id
        }
    }

    Scaffold(
        modifier = Modifier.imePadding(), // The keyboard does not hide the form.
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.new_item)) },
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
            // On a tablet the form stays in the middle and does not fill the width.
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
                Column(modifier = Modifier.padding(top = MaterialTheme.spacing.s)) {
                    // On a short screen the field with the error may be scrolled out of sight.
                    if (hasErrors) {
                        Text(
                            text = stringResource(R.string.error_not_saved),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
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
    }
}

@ThemePreviews
@Composable
private fun NewItemPreview() {
    LostFoundTheme {
        NewItemScreen(onSave = { true }, onCancel = {})
    }
}
