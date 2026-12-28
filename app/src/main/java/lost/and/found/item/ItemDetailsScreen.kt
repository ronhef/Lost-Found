package lost.and.found.item

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import lost.and.found.R
import lost.and.found.model.Item
import lost.and.found.ui.preview.ThemePreviews
import lost.and.found.ui.theme.LostFoundTheme
import lost.and.found.ui.theme.Sizes
import lost.and.found.ui.theme.spacing

// The details of one item, read only. item is null when the id is not found.
@OptIn(ExperimentalMaterial3Api::class) // TopAppBar is still marked experimental.
@Composable
fun ItemDetailsScreen(
    item: Item?,
    onBack: () -> Unit,
    onEdit: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.item_details)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            if (item == null) {
                Text(
                    text = stringResource(R.string.item_not_found),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(MaterialTheme.spacing.l)
                )
            } else {
                // SpaceBetween puts the button at the bottom. On a short screen everything scrolls.
                Column(
                    modifier = Modifier
                        .widthIn(max = Sizes.contentMaxWidth)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(MaterialTheme.spacing.l),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.m)) {
                        // The picture is decoration, so a screen reader skips it.
                        Icon(
                            painter = painterResource(R.drawable.item_picture),
                            contentDescription = null,
                            modifier = Modifier.size(Sizes.formPicture)
                        )
                        DetailField(stringResource(R.string.title), item.title)
                        DetailField(stringResource(R.string.id), item.id)
                        DetailField(stringResource(R.string.phone), item.phone)
                        DetailField(stringResource(R.string.location), item.location)
                        DetailField(
                            label = stringResource(R.string.returned),
                            value = stringResource(if (item.returned) R.string.yes else R.string.no)
                        )
                    }
                    Button(
                        onClick = onEdit,
                        modifier = Modifier.fillMaxWidth().padding(top = MaterialTheme.spacing.s)
                    ) {
                        Text(stringResource(R.string.edit))
                    }
                }
            }
        }
    }
}

// One field: its name, and its value below it.
@Composable
private fun DetailField(label: String, value: String) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelMedium)
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
    }
}

@ThemePreviews
@Composable
private fun ItemDetailsPreview() {
    val item = Item(title = "Black backpack", id = "LF-1024", phone = "050", location = "Library")
    LostFoundTheme {
        ItemDetailsScreen(item, onBack = {}, onEdit = {})
    }
}

@ThemePreviews
@Composable
private fun ItemNotFoundPreview() {
    LostFoundTheme {
        ItemDetailsScreen(null, onBack = {}, onEdit = {})
    }
}
