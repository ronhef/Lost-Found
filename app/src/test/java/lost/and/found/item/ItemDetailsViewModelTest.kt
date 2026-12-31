package lost.and.found.item

import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.test.runTest
import lost.and.found.data.InMemoryItemRepository
import lost.and.found.model.Item
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ItemDetailsViewModelTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val keys = Item(
        title = "Keys", id = "1", phone = "050", location = "Library",
        date = LocalDate.of(2026, 3, 5), time = LocalTime.of(10, 15)
    )
    private val repository = InMemoryItemRepository()

    @Test
    fun showsTheItemWithItsId() = runTest {
        repository.add(keys)

        val viewModel = ItemDetailsViewModel("1", repository)

        assertEquals(ItemDetailsUiState.Content(keys), viewModel.uiState.value)
    }

    @Test
    fun anUnknownIdIsNotFound() = runTest {
        repository.add(keys)

        val viewModel = ItemDetailsViewModel("7", repository)

        assertEquals(ItemDetailsUiState.NotFound, viewModel.uiState.value)
    }

    @Test
    fun aChangeInTheRepositoryArrivesByItself() = runTest {
        repository.add(keys)
        val viewModel = ItemDetailsViewModel("1", repository)
        read(viewModel.uiState)

        repository.update("1", keys.copy(returned = true))
        assertEquals(ItemDetailsUiState.Content(keys.copy(returned = true)), viewModel.uiState.value)

        repository.delete("1")
        assertEquals(ItemDetailsUiState.NotFound, viewModel.uiState.value)
    }
}
