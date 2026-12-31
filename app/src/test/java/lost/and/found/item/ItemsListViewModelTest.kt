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
class ItemsListViewModelTest {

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
    fun aChangeInTheRepositoryArrivesByItself() = runTest {
        val viewModel = ItemsListViewModel(repository)
        // uiState works only while somebody reads it, as the screen does.
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

        repository.add(keys)

        assertEquals(listOf(keys), viewModel.uiState.value.items)
    }

    @Test
    fun returnedChangedSavesTheItem() {
        repository.add(keys)
        val viewModel = ItemsListViewModel(repository)

        viewModel.onEvent(ItemsListEvent.ReturnedChanged(keys.id, returned = true))

        assertEquals(listOf(keys.copy(returned = true)), repository.items.value)
    }
}
