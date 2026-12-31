package lost.and.found.item

import androidx.lifecycle.SavedStateHandle
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.test.runTest
import lost.and.found.data.InMemoryItemRepository
import lost.and.found.model.Item
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class NewItemViewModelTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val keys = Item(
        title = "Keys", id = "1", phone = "050", location = "Library",
        date = LocalDate.of(2026, 3, 5), time = LocalTime.of(10, 15)
    )
    private val repository = InMemoryItemRepository()
    private val saved = SavedStateHandle()
    private val viewModel = NewItemViewModel(repository, saved)

    // Fills the form with the item, field by field.
    private fun type(item: Item) {
        viewModel.onEvent(ItemFormEvent.TitleChanged(item.title))
        viewModel.onEvent(ItemFormEvent.IdChanged(item.id))
        viewModel.onEvent(ItemFormEvent.PhoneChanged(item.phone))
        viewModel.onEvent(ItemFormEvent.LocationChanged(item.location))
        viewModel.onEvent(ItemFormEvent.DateChanged(item.date))
        viewModel.onEvent(ItemFormEvent.TimeChanged(item.time))
    }

    @Test
    fun anEmptyFieldShowsAnErrorAndSavesNothing() {
        type(keys.copy(location = "   "))

        viewModel.onEvent(ItemFormEvent.Save)

        assertTrue(viewModel.uiState.value.showRequired)
        assertNull(viewModel.uiState.value.savedId)
        assertEquals(emptyList<Item>(), repository.items.value)
    }

    @Test
    fun aFormWithoutADateOrATimeSavesNothing() {
        viewModel.onEvent(ItemFormEvent.TitleChanged(keys.title))
        viewModel.onEvent(ItemFormEvent.IdChanged(keys.id))
        viewModel.onEvent(ItemFormEvent.PhoneChanged(keys.phone))
        viewModel.onEvent(ItemFormEvent.LocationChanged(keys.location))
        viewModel.onEvent(ItemFormEvent.Save)
        assertTrue(viewModel.uiState.value.showRequired)

        viewModel.onEvent(ItemFormEvent.DateChanged(keys.date))
        viewModel.onEvent(ItemFormEvent.Save)

        assertNull(viewModel.uiState.value.savedId)
        assertEquals(emptyList<Item>(), repository.items.value)
    }

    @Test
    fun aTakenIdShowsAnErrorUntilTheIdChanges() = runTest {
        repository.add(keys)
        type(keys.copy(title = "Bottle"))

        viewModel.onEvent(ItemFormEvent.Save)

        assertTrue(viewModel.uiState.value.idTaken)
        assertNull(viewModel.uiState.value.savedId)
        assertEquals(listOf(keys), repository.items.value)

        viewModel.onEvent(ItemFormEvent.IdChanged("2"))
        assertFalse(viewModel.uiState.value.idTaken)
    }

    @Test
    fun aSaveAddsTheTrimmedItemAndSaysSaved() {
        type(keys.copy(id = " 1 "))

        viewModel.onEvent(ItemFormEvent.Save)

        assertEquals(listOf(keys), repository.items.value)
        assertEquals("1", viewModel.uiState.value.savedId)
    }

    @Test
    fun aSecondSaveDoesNothing() {
        type(keys)

        viewModel.onEvent(ItemFormEvent.Save)
        viewModel.onEvent(ItemFormEvent.Save)

        assertFalse(viewModel.uiState.value.idTaken)
        assertEquals(listOf(keys), repository.items.value)
    }

    @Test
    fun whatWasTypedComesBackFromSavedStateHandle() {
        type(keys)

        val restored = NewItemViewModel(repository, saved)

        assertEquals(keys, restored.uiState.value.item)
    }
}
