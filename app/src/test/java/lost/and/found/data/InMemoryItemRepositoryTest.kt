package lost.and.found.data

import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.test.runTest
import lost.and.found.model.Item
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InMemoryItemRepositoryTest {

    private val keys = Item(
        title = "Keys", id = "1", phone = "050", location = "Library",
        date = LocalDate.of(2026, 3, 5), time = LocalTime.of(10, 15)
    )
    private val bottle = Item(
        title = "Bottle", id = "2", phone = "052", location = "Gym",
        date = LocalDate.of(2026, 3, 5), time = LocalTime.of(10, 15)
    )

    // JUnit creates a new instance of this class for every test, so each test starts empty.
    private val repository = InMemoryItemRepository()

    @Test
    fun addRefusesAnIdThatIsTaken() = runTest {
        assertTrue(repository.add(keys))
        assertFalse(repository.add(bottle.copy(id = "1")))
        assertEquals(listOf(keys), repository.items.value)
    }

    @Test
    fun updateChangesTheIdWithoutCreatingASecondItem() = runTest {
        repository.add(keys)
        assertTrue(repository.update("1", keys.copy(id = "9")))
        assertEquals(listOf(keys.copy(id = "9")), repository.items.value)
        assertNull(repository.find("1"))
    }

    @Test
    fun updateKeepsTheSameId() = runTest {
        repository.add(keys)
        assertTrue(repository.update("1", keys.copy(returned = true)))
        assertEquals(listOf(keys.copy(returned = true)), repository.items.value)
    }

    @Test
    fun updateRefusesTheIdOfAnotherItem() = runTest {
        repository.add(keys)
        repository.add(bottle)
        assertFalse(repository.update("1", keys.copy(id = "2")))
        assertEquals(listOf(keys, bottle), repository.items.value)
    }

    @Test
    fun updateOfAMissingItemChangesNothing() = runTest {
        repository.add(keys)
        assertFalse(repository.update("7", bottle))
        assertEquals(listOf(keys), repository.items.value)
    }

    @Test
    fun deleteRemovesOnlyThatItem() = runTest {
        repository.add(keys)
        repository.add(bottle)
        repository.delete("1")
        assertEquals(listOf(bottle), repository.items.value)
    }
}
