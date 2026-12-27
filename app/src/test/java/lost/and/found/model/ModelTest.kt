package lost.and.found.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ModelTest {

    private val keys = Item(title = "Keys", id = "1", phone = "050", location = "Library")
    private val bottle = Item(title = "Bottle", id = "2", phone = "052", location = "Gym")

    // The model is one object for all the tests, so each test starts by emptying it.
    @Before
    fun emptyTheModel() {
        Model.items.toList().forEach { Model.delete(it.id) }
    }

    @Test
    fun addRefusesAnIdThatIsTaken() {
        assertTrue(Model.add(keys))
        assertFalse(Model.add(bottle.copy(id = "1")))
        assertEquals(listOf(keys), Model.items)
    }

    @Test
    fun updateChangesTheIdWithoutCreatingASecondItem() {
        Model.add(keys)
        assertTrue(Model.update("1", keys.copy(id = "9")))
        assertEquals(listOf(keys.copy(id = "9")), Model.items)
        assertNull(Model.find("1"))
    }

    @Test
    fun updateKeepsTheSameId() {
        Model.add(keys)
        assertTrue(Model.update("1", keys.copy(returned = true)))
        assertEquals(listOf(keys.copy(returned = true)), Model.items)
    }

    @Test
    fun updateRefusesTheIdOfAnotherItem() {
        Model.add(keys)
        Model.add(bottle)
        assertFalse(Model.update("1", keys.copy(id = "2")))
        assertEquals(listOf(keys, bottle), Model.items)
    }

    @Test
    fun updateOfAMissingItemChangesNothing() {
        Model.add(keys)
        assertFalse(Model.update("7", bottle))
        assertEquals(listOf(keys), Model.items)
    }

    @Test
    fun deleteRemovesOnlyThatItem() {
        Model.add(keys)
        Model.add(bottle)
        Model.delete("1")
        assertEquals(listOf(bottle), Model.items)
    }
}
