package lost.and.found.item

import androidx.lifecycle.SavedStateHandle
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import lost.and.found.data.InMemoryItemRepository
import lost.and.found.model.Item
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class EditItemViewModelTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val keys = Item(
        title = "Keys", id = "1", phone = "050", location = "Library",
        date = LocalDate.of(2026, 3, 5), time = LocalTime.of(10, 15)
    )
    private val bottle = Item(
        title = "Bottle", id = "2", phone = "052", location = "Gym",
        date = LocalDate.of(2026, 3, 5), time = LocalTime.of(10, 15)
    )
    private val repository = InMemoryItemRepository()

    // Two items, and the edit screen of the first one.
    private suspend fun TestScope.openKeys(): EditItemViewModel {
        repository.add(keys)
        repository.add(bottle)
        val viewModel = EditItemViewModel("1", repository, SavedStateHandle())
        read(viewModel.uiState)
        return viewModel
    }

    private fun EditItemViewModel.form() = (uiState.value as EditItemUiState.Form).form

    @Test
    fun startsWithTheValuesOfTheItem() = runTest {
        val viewModel = openKeys()

        assertEquals(keys, viewModel.form().item)
    }

    @Test
    fun anEmptyFieldSavesNothing() = runTest {
        val viewModel = openKeys()

        viewModel.onEvent(ItemFormEvent.TitleChanged(""))
        viewModel.onEvent(ItemFormEvent.Save)

        assertTrue(viewModel.form().showRequired)
        assertNull(viewModel.form().savedId)
        assertEquals(listOf(keys, bottle), repository.items.value)
    }

    @Test
    fun aNewIdChangesTheItemWithoutASecondOne() = runTest {
        val viewModel = openKeys()

        viewModel.onEvent(ItemFormEvent.IdChanged("9"))
        viewModel.onEvent(ItemFormEvent.Save)

        assertEquals("9", viewModel.form().savedId)
        assertEquals(listOf(keys.copy(id = "9"), bottle), repository.items.value)
    }

    @Test
    fun aNewDateAndTimeAreSaved() = runTest {
        val viewModel = openKeys()

        viewModel.onEvent(ItemFormEvent.DateChanged(LocalDate.of(2026, 4, 1)))
        viewModel.onEvent(ItemFormEvent.TimeChanged(LocalTime.of(18, 30)))
        viewModel.onEvent(ItemFormEvent.Save)

        val changed = keys.copy(date = LocalDate.of(2026, 4, 1), time = LocalTime.of(18, 30))
        assertEquals(listOf(changed, bottle), repository.items.value)
    }

    @Test
    fun aTakenIdSavesNothing() = runTest {
        val viewModel = openKeys()

        viewModel.onEvent(ItemFormEvent.IdChanged("2"))
        viewModel.onEvent(ItemFormEvent.Save)

        assertTrue(viewModel.form().idTaken)
        assertNull(viewModel.form().savedId)
        assertEquals(listOf(keys, bottle), repository.items.value)
    }

    @Test
    fun deleteRemovesTheItemAndSaysDeleted() = runTest {
        val viewModel = openKeys()

        viewModel.onEvent(ItemFormEvent.Delete)

        assertTrue(viewModel.form().deleted)
        assertEquals(listOf(bottle), repository.items.value)
    }

    @Test
    fun anUnknownIdIsNotFound() {
        val viewModel = EditItemViewModel("7", repository, SavedStateHandle())

        assertEquals(EditItemUiState.NotFound, viewModel.uiState.value)
    }
}
