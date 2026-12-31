package lost.and.found.item

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import java.time.LocalDate
import lost.and.found.R
import lost.and.found.ui.preview.ThemePreviews
import lost.and.found.ui.theme.LostFoundTheme
import lost.and.found.ui.theme.Sizes
import lost.and.found.ui.theme.spacing

// The picture and the fields of both forms. It holds no values: they come from the ViewModel.
@Composable
fun ItemFields(
    form: ItemFormUiState,
    onEvent: (ItemFormEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    // The error of an empty field. It appears only after a failed save.
    val required = stringResource(R.string.error_required)
    fun errorIfEmpty(empty: Boolean) = if (form.showRequired && empty) required else null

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
        InputField(
            label = stringResource(R.string.title),
            icon = R.drawable.ic_title,
            value = form.title,
            onValueChange = { onEvent(ItemFormEvent.TitleChanged(it)) },
            error = errorIfEmpty(form.title.isBlank())
        )
        InputField(
            label = stringResource(R.string.id),
            icon = R.drawable.ic_id,
            value = form.id,
            onValueChange = { onEvent(ItemFormEvent.IdChanged(it)) },
            error = if (form.idTaken) {
                stringResource(R.string.error_id_taken)
            } else {
                errorIfEmpty(form.id.isBlank())
            }
        )
        InputField(
            label = stringResource(R.string.phone),
            icon = R.drawable.ic_phone,
            value = form.phone,
            onValueChange = { onEvent(ItemFormEvent.PhoneChanged(it)) },
            error = errorIfEmpty(form.phone.isBlank()),
            keyboardType = KeyboardType.Phone
        )
        InputField(
            label = stringResource(R.string.location),
            icon = R.drawable.ic_location,
            value = form.location,
            onValueChange = { onEvent(ItemFormEvent.LocationChanged(it)) },
            error = errorIfEmpty(form.location.isBlank())
        )
        // The whole row is one checkbox, so a tap on the word works too.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = form.returned,
                    role = Role.Checkbox,
                    onValueChange = { onEvent(ItemFormEvent.ReturnedChanged(it)) }
                )
                .padding(vertical = MaterialTheme.spacing.m),
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.m),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = form.returned, onCheckedChange = null) // null: the row handles the tap.
            Text(stringResource(R.string.returned))
        }
        DateField(
            date = form.date,
            error = errorIfEmpty(form.date == null),
            onDateChange = { onEvent(ItemFormEvent.DateChanged(it)) }
        )
        TimeField(
            time = form.time,
            error = errorIfEmpty(form.time == null),
            onTimeChange = { onEvent(ItemFormEvent.TimeChanged(it)) }
        )
    }
}

@ThemePreviews
@Composable
private fun ItemFieldsErrorsPreview() {
    val form = ItemFormUiState(
        title = "Black backpack",
        id = "LF-1024",
        location = "Library",
        returned = true,
        date = LocalDate.of(2026, 3, 5),
        showRequired = true,
        takenId = "LF-1024"
    )
    LostFoundTheme {
        Surface {
            ItemFields(form, onEvent = {})
        }
    }
}
