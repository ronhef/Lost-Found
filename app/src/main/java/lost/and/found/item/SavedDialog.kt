package lost.and.found.item

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import lost.and.found.R
import lost.and.found.ui.preview.ThemePreviews
import lost.and.found.ui.theme.LostFoundTheme

// Tells the user that the save succeeded. Every way of closing it leaves the form.
@Composable
fun SavedDialog(onClose: () -> Unit) {
    // Only the drawing needs it, so it stays in the composable (lecture 7, slide 28).
    // The dialog goes away at once, and does not wait for the form to finish fading out.
    var open by rememberSaveable { mutableStateOf(true) }
    if (!open) return
    val close = {
        open = false
        onClose()
    }
    AlertDialog(
        onDismissRequest = close, // Back, or a tap outside the dialog.
        text = { Text(stringResource(R.string.saved_message)) },
        confirmButton = {
            TextButton(onClick = close) {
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
