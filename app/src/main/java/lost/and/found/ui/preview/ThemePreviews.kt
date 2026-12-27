package lost.and.found.ui.preview

import android.content.res.Configuration
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview

// One annotation that shows a composable in six setups inside Android Studio.
@Preview(name = "Light")
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Hebrew", locale = "he")
@Preview(name = "Font 200%", fontScale = 2f)
@Preview(name = "Small phone", widthDp = 320)
@Preview(name = "Tablet", device = Devices.TABLET)
annotation class ThemePreviews
