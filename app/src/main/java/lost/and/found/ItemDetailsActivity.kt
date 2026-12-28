package lost.and.found

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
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
                val id by rememberSaveable { mutableStateOf(startId) }
                ItemDetailsScreen(
                    item = Model.find(id),
                    onBack = { finish() },
                    onEdit = {} // Will open the edit item screen.
                )
            }
        }
    }

    companion object {
        // The name under which the list puts the id in the Intent.
        const val EXTRA_ID = "item_id"
    }
}
