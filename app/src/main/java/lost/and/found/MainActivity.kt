package lost.and.found

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import lost.and.found.nav.LostFoundNavHost
import lost.and.found.ui.theme.LostFoundTheme

// The only Activity. The NavHost inside it shows the screens.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // The one repository, created by the Application.
        val repository = (application as LostFoundApplication).repository
        setContent {
            LostFoundTheme {
                // The window behind the screens is always light. Without the Surface it would
                // show through in dark mode while one screen fades into the next.
                Surface(modifier = Modifier.fillMaxSize()) {
                    LostFoundNavHost(repository)
                }
            }
        }
    }
}
