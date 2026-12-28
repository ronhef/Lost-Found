package lost.and.found.item

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import lost.and.found.R
import lost.and.found.ui.preview.ThemePreviews
import lost.and.found.ui.theme.LostFoundTheme
import lost.and.found.ui.theme.Sizes
import lost.and.found.ui.theme.spacing

// The picture and the fields of an item. It holds no state: the screen owns the values.
@Composable
fun ItemFields(
    title: String,
    onTitleChange: (String) -> Unit,
    id: String,
    onIdChange: (String) -> Unit,
    phone: String,
    onPhoneChange: (String) -> Unit,
    location: String,
    onLocationChange: (String) -> Unit,
    returned: Boolean,
    onReturnedChange: (Boolean) -> Unit,
    showRequired: Boolean, // Mark the empty fields. True after a failed save.
    idTaken: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s)
    ) {
        // The picture is decoration, so a screen reader skips it.
        Icon(
            painter = painterResource(R.drawable.item_picture),
            contentDescription = null,
            modifier = Modifier.size(Sizes.formPicture)
        )
        ItemTextField(stringResource(R.string.title), title, onTitleChange, showRequired)
        ItemTextField(stringResource(R.string.id), id, onIdChange, showRequired, idTaken = idTaken)
        ItemTextField(
            label = stringResource(R.string.phone),
            value = phone,
            onValueChange = onPhoneChange,
            showRequired = showRequired,
            keyboardType = KeyboardType.Phone
        )
        ItemTextField(stringResource(R.string.location), location, onLocationChange, showRequired)
        // The whole row is one checkbox, so a tap on the word works too.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(value = returned, role = Role.Checkbox, onValueChange = onReturnedChange)
                .padding(vertical = MaterialTheme.spacing.m),
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.m),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = returned, onCheckedChange = null) // null: the row handles the tap.
            Text(stringResource(R.string.returned))
        }
    }
}

// One text field, with its error below it.
@Composable
private fun ItemTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    showRequired: Boolean,
    idTaken: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    val error = when {
        showRequired && value.isBlank() -> stringResource(R.string.error_required)
        idTaken -> stringResource(R.string.error_id_taken)
        else -> null
    }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        isError = error != null,
        supportingText = { if (error != null) Text(error) },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}

@ThemePreviews
@Composable
private fun ItemFieldsErrorsPreview() {
    LostFoundTheme {
        Surface {
            ItemFields(
                title = "Black backpack", onTitleChange = {},
                id = "LF-1024", onIdChange = {},
                phone = "", onPhoneChange = {},
                location = "Library", onLocationChange = {},
                returned = true, onReturnedChange = {},
                showRequired = true,
                idTaken = true
            )
        }
    }
}
