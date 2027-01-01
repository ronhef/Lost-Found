package lost.and.found.item

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import java.time.LocalDate
import java.time.LocalTime
import lost.and.found.R
import lost.and.found.model.Item
import lost.and.found.ui.preview.ThemePreviews
import lost.and.found.ui.theme.LostFoundTheme
import lost.and.found.ui.theme.Sizes
import lost.and.found.ui.theme.spacing

// One row of the items list. It only shows the item and reports taps.
@Composable
fun ItemRow(
    item: Item,
    onClick: () -> Unit,
    onReturnedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(MaterialTheme.spacing.l),
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.m),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // The picture is decoration, so a screen reader skips it.
            Icon(
                painter = painterResource(R.drawable.item_picture),
                contentDescription = null,
                modifier = Modifier.size(Sizes.rowPicture)
            )
            // weight(1f): the texts take the width that is left.
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.item_id, item.id),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            val returnedLabel = stringResource(R.string.returned)
            Checkbox(
                checked = item.returned,
                onCheckedChange = onReturnedChange,
                modifier = Modifier.semantics { contentDescription = returnedLabel }
            )
        }
    }
}

@ThemePreviews
@Composable
private fun ItemRowPreview() {
    val short = Item(
        title = "Blue water bottle", id = "1", phone = "050", location = "Library",
        date = LocalDate.of(2026, 3, 5), time = LocalTime.of(10, 15)
    )
    val long = short.copy(
        title = "Grey hoodie with a university logo and a set of keys in the front pocket",
        id = "2",
        returned = true
    )
    LostFoundTheme {
        Surface {
            Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s)) {
                ItemRow(item = short, onClick = {}, onReturnedChange = {})
                ItemRow(item = long, onClick = {}, onReturnedChange = {})
            }
        }
    }
}
