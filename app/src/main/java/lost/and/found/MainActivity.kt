package lost.and.found

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import lost.and.found.item.ItemsListScreen
import lost.and.found.model.Model
import lost.and.found.ui.theme.LostFoundTheme

// The items list. It connects the screen to the model.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LostFoundTheme {
                ItemsListScreen(
                    items = Model.items,
                    onItemClick = { item ->
                        // Only the id goes to the next screen, never the whole item.
                        startActivity(
                            Intent(this, ItemDetailsActivity::class.java)
                                .putExtra(ItemDetailsActivity.EXTRA_ID, item.id)
                        )
                    },
                    onReturnedChange = { item, returned ->
                        Model.update(item.id, item.copy(returned = returned))
                    },
                    onAddClick = {
                        startActivity(Intent(this, NewItemActivity::class.java))
                    }
                )
            }
        }
    }
}
