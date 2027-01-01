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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import lost.and.found.R
import lost.and.found.ui.preview.ThemePreviews
import lost.and.found.ui.theme.LostFoundTheme
import lost.and.found.ui.theme.Sizes
import lost.and.found.ui.theme.spacing

// The new item form. It only shows the state and reports what the user did.
@OptIn(ExperimentalMaterial3Api::class) // TopAppBar is still marked experimental.
@Composable
fun NewItemScreen(
    form: ItemFormUiState,
    onEvent: (ItemFormEvent) -> Unit,
    onCancel: () -> Unit,
    onSavedClose: () -> Unit
) {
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
                    title = form.title, onTitleChange = { onEvent(ItemFormEvent.TitleChanged(it)) },
                    id = form.id, onIdChange = { onEvent(ItemFormEvent.IdChanged(it)) },
                    phone = form.phone, onPhoneChange = { onEvent(ItemFormEvent.PhoneChanged(it)) },
                    location = form.location,
                    onLocationChange = { onEvent(ItemFormEvent.LocationChanged(it)) },
                    returned = form.returned,
                    onReturnedChange = { onEvent(ItemFormEvent.ReturnedChanged(it)) },
                    showRequired = form.showRequired,
                    idTaken = form.idTaken
                )
                Column(modifier = Modifier.padding(top = MaterialTheme.spacing.s)) {
                    // On a short screen the field with the error may be scrolled out of sight.
                    if (form.hasErrors) {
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
                        Button(
                            onClick = { onEvent(ItemFormEvent.Save) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(stringResource(R.string.save))
                        }
                    }
                }
            }
        }
    }

    if (form.savedId != null) {
        SavedDialog(onClose = onSavedClose)
    }
}

@ThemePreviews
@Composable
private fun NewItemPreview() {
    LostFoundTheme {
        NewItemScreen(ItemFormUiState(), onEvent = {}, onCancel = {}, onSavedClose = {})
    }
}
