package lost.and.found.item

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import lost.and.found.R
import lost.and.found.ui.preview.ThemePreviews
import lost.and.found.ui.theme.LostFoundTheme

// Tells the user that the save succeeded. Every way of closing it leaves the form.
@Composable
fun SavedDialog(onClose: () -> Unit) {
    AlertDialog(
        onDismissRequest = onClose, // Back, or a tap outside the dialog.
        text = { Text(stringResource(R.string.saved_message)) },
        confirmButton = {
            TextButton(onClick = onClose) {
                Text(stringResource(R.string.ok))
            }
        }
    )
}

@ThemePreviews
@Composable
private fun SavedDialogPreview() {
    LostFoundTheme {
        SavedDialog(onClose = {})
    }
}
