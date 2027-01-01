package lost.and.found.item

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType

// The one design of every input field: an outlined box, an icon at the start,
// the name as the label, and the error below it.
@Composable
fun InputField(
    label: String,
    @DrawableRes icon: Int,
    value: String,
    onValueChange: (String) -> Unit,
    error: String?, // null when there is no error.
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    readOnly: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        // The label already says the name, so a screen reader skips the icon.
        leadingIcon = { Icon(painter = painterResource(icon), contentDescription = null) },
        isError = error != null,
        supportingText = { if (error != null) Text(error) },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        readOnly = readOnly,
        singleLine = true,
        modifier = modifier.fillMaxWidth()
    )
}

// The same field for a value that is picked and not typed. A tap anywhere on it calls onClick.
@Composable
fun PickerField(
    label: String,
    @DrawableRes icon: Int,
    value: String,
    error: String?,
    onClick: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    // What a screen reader says: the name, then the value and the error if there are any.
    val description = listOfNotNull(label, value.ifEmpty { null }, error).joinToString()
    Box {
        InputField(
            label = label,
            icon = icon,
            value = value,
            onValueChange = {},
            error = error,
            readOnly = true,
            modifier = Modifier.focusProperties { canFocus = false }
        )
        // A text field keeps the taps for itself, so an empty box above it takes them.
        // The box also hides the field from a screen reader, so it has its own description.
        Box(
            modifier = Modifier
                .matchParentSize()
                .semantics { contentDescription = description }
                .clickable(role = Role.Button) {
                    // Closes the keyboard of the field that was typed in before.
                    focusManager.clearFocus()
                    onClick()
                }
        )
    }
}
