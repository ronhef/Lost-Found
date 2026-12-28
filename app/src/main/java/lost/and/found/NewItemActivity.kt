package lost.and.found

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import lost.and.found.item.NewItemScreen
import lost.and.found.model.Model
import lost.and.found.ui.theme.LostFoundTheme

// The new item form. It adds the item to the model and goes back to the list.
class NewItemActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LostFoundTheme {
                NewItemScreen(
                    onSave = { item ->
                        val added = Model.add(item)
                        // finish closes the form, so Back never opens it again.
                        if (added) finish()
                        added
                    },
                    onCancel = { finish() }
                )
            }
        }
    }
}
