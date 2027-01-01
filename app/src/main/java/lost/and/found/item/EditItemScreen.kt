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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import java.time.LocalDate
import java.time.LocalTime
import lost.and.found.R
import lost.and.found.ui.preview.ThemePreviews
import lost.and.found.ui.theme.LostFoundTheme
import lost.and.found.ui.theme.Sizes
import lost.and.found.ui.theme.spacing

// The edit form. It only shows the state and reports what the user did.
// onSavedClose gets the item's id after the edit.
@OptIn(ExperimentalMaterial3Api::class) // TopAppBar is still marked experimental.
@Composable
fun EditItemScreen(
    uiState: EditItemUiState,
    onEvent: (ItemFormEvent) -> Unit,
    onCancel: () -> Unit,
    onSavedClose: (String) -> Unit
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
            when (uiState) {
                EditItemUiState.NotFound -> Text(
                    text = stringResource(R.string.item_not_found),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(MaterialTheme.spacing.l)
                )

                is EditItemUiState.Form -> EditItemForm(uiState.form, onEvent, onCancel)
            }
        }
    }

    val savedId = (uiState as? EditItemUiState.Form)?.form?.savedId
    if (savedId != null) {
        SavedDialog(onClose = { onSavedClose(savedId) })
    }
}

// The fields and the three buttons.
@Composable
private fun EditItemForm(
    form: ItemFormUiState,
    onEvent: (ItemFormEvent) -> Unit,
    onCancel: () -> Unit
) {
    // SpaceBetween puts the buttons at the bottom. On a short screen everything scrolls.
    Column(
        modifier = Modifier
            .widthIn(max = Sizes.contentMaxWidth)
            .fillMaxHeight()
            .verticalScroll(rememberScrollState())
            .padding(MaterialTheme.spacing.l),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        ItemFields(form, onEvent)
        Column(
            modifier = Modifier.padding(top = MaterialTheme.spacing.s),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s)
        ) {
            // On a short screen the field with the error may be scrolled out of sight.
            if (form.hasErrors) {
                Text(
                    text = stringResource(R.string.error_not_saved),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            // Delete has its own line: three buttons in one line break words at font size 200%.
            OutlinedButton(
                onClick = { onEvent(ItemFormEvent.Delete) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.delete))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s)) {
                OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.cancel))
                }
                Button(onClick = { onEvent(ItemFormEvent.Save) }, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.save))
                }
            }
        }
    }
}

@ThemePreviews
@Composable
private fun EditItemPreview() {
    val form = ItemFormUiState(
        title = "Black backpack", id = "LF-1024", phone = "050", location = "Library",
        date = LocalDate.of(2026, 3, 5), time = LocalTime.of(10, 15)
    )
    LostFoundTheme {
        EditItemScreen(EditItemUiState.Form(form), onEvent = {}, onCancel = {}, onSavedClose = {})
    }
}

@ThemePreviews
@Composable
private fun EditItemNotFoundPreview() {
    LostFoundTheme {
        EditItemScreen(EditItemUiState.NotFound, onEvent = {}, onCancel = {}, onSavedClose = {})
    }
}
