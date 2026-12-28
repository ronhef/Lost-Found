package lost.and.found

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
                    onItemClick = {}, // Will open the item details screen.
                    onReturnedChange = { item, returned ->
                        Model.update(item.id, item.copy(returned = returned))
                    },
                    onAddClick = {} // Will open the new item screen.
                )
            }
        }
    }
}
