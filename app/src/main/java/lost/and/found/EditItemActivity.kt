package lost.and.found

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import lost.and.found.item.EditItemScreen
import lost.and.found.model.Model
import lost.and.found.ui.theme.LostFoundTheme

// The edit form of one item. It changes or deletes the item and tells the details screen.
class EditItemActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // The id before the edit. Save and Delete find the item by it.
        val originalId = intent.getStringExtra(ItemDetailsActivity.EXTRA_ID).orEmpty()
        // Read once: after a save or a delete the screen closes and must not change on the way out.
        val item = Model.find(originalId)
        setContent {
            LostFoundTheme {
                EditItemScreen(
                    item = item,
                    onSave = { updated ->
                        val saved = Model.update(originalId, updated)
                        if (saved) {
                            // The id may be new, so the details screen needs to get it.
                            val result = Intent().putExtra(ItemDetailsActivity.EXTRA_ID, updated.id)
                            setResult(RESULT_OK, result)
                            finish()
                        }
                        saved
                    },
                    onDelete = {
                        Model.delete(originalId)
                        setResult(RESULT_DELETED)
                        finish()
                    },
                    onCancel = { finish() }
                )
            }
        }
    }

    companion object {
        // Tells the details screen that the item is gone.
        const val RESULT_DELETED = Activity.RESULT_FIRST_USER
    }
}
