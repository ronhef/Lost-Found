package lost.and.found.item

import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.test.runTest
import lost.and.found.data.InMemoryItemRepository
import lost.and.found.model.Item
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ItemsListViewModelTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val keys = Item(
        title = "Keys", id = "1", phone = "050", location = "Library",
        date = LocalDate.of(2026, 3, 5), time = LocalTime.of(10, 15)
    )
    private val repository = InMemoryItemRepository()

    @Test
    fun aChangeInTheRepositoryArrivesByItself() = runTest {
        val viewModel = ItemsListViewModel(repository)
        read(viewModel.uiState)

        repository.add(keys)

        assertEquals(listOf(keys), viewModel.uiState.value.items)
    }

    @Test
    fun returnedChangedSavesTheItem() = runTest {
        repository.add(keys)
        val viewModel = ItemsListViewModel(repository)

        viewModel.onEvent(ItemsListEvent.ReturnedChanged(keys.id, returned = true))

        assertEquals(listOf(keys.copy(returned = true)), repository.items.value)
    }
}
