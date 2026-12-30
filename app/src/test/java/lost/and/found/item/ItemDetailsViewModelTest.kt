package lost.and.found.item

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import lost.and.found.data.InMemoryItemRepository
import lost.and.found.model.Item
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class) // setMain and UnconfinedTestDispatcher.
class ItemDetailsViewModelTest {

    private val keys = Item(title = "Keys", id = "1", phone = "050", location = "Library")
    private val repository = InMemoryItemRepository()

    // viewModelScope runs on the main thread, which a unit test does not have.
    @Before
    fun replaceTheMainThread() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun restoreTheMainThread() {
        Dispatchers.resetMain()
    }

    @Test
    fun showsTheItemWithItsId() {
        repository.add(keys)

        val viewModel = ItemDetailsViewModel("1", repository)

        assertEquals(ItemDetailsUiState.Content(keys), viewModel.uiState.value)
    }

    @Test
    fun anUnknownIdIsNotFound() {
        repository.add(keys)

        val viewModel = ItemDetailsViewModel("7", repository)

        assertEquals(ItemDetailsUiState.NotFound, viewModel.uiState.value)
    }

    @Test
    fun aChangeInTheRepositoryArrivesByItself() = runTest {
        repository.add(keys)
        val viewModel = ItemDetailsViewModel("1", repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

        repository.update("1", keys.copy(returned = true))
        assertEquals(ItemDetailsUiState.Content(keys.copy(returned = true)), viewModel.uiState.value)

        repository.delete("1")
        assertEquals(ItemDetailsUiState.NotFound, viewModel.uiState.value)
    }
}
