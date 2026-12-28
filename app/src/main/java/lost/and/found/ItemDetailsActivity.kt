package lost.and.found

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import lost.and.found.item.ItemDetailsScreen
import lost.and.found.model.Model
import lost.and.found.ui.theme.LostFoundTheme

// The details of one item. It gets the item's id and reads the item from the model.
class ItemDetailsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // No id gives an empty string. No item has one, so the screen says "not found".
        val startId = intent.getStringExtra(EXTRA_ID).orEmpty()
        setContent {
            LostFoundTheme {
                // Saved here, because an edit can change the id and the Intent keeps the old one.
                var id by rememberSaveable { mutableStateOf(startId) }
                // Opens the edit screen and gets its answer when it closes.
                val editItem = rememberLauncherForActivityResult(StartActivityForResult()) { result ->
                    when (result.resultCode) {
                        // Saved: show the item under the id it has now.
                        RESULT_OK -> id = result.data?.getStringExtra(EXTRA_ID).orEmpty()
                        // Deleted: there is nothing to show, so go back to the list.
                        EditItemActivity.RESULT_DELETED -> finish()
                        // Cancel or Back: nothing changed.
                    }
                }
                ItemDetailsScreen(
                    item = Model.find(id),
                    onBack = { finish() },
                    onEdit = {
                        editItem.launch(
                            Intent(this, EditItemActivity::class.java).putExtra(EXTRA_ID, id)
                        )
                    }
                )
            }
        }
    }

    companion object {
        // The name under which the screens put the id in an Intent.
        const val EXTRA_ID = "item_id"
    }
}
