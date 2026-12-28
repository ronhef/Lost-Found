package lost.and.found.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ItemTest {
    private val item = Item(title = "Black backpack", id = "LF-1", phone = "050", location = "Library")

    @Test
    fun trimmedRemovesSpacesAtTheEndsOnly() {
        val typed = Item(
            title = " Black backpack ",
            id = "LF-1 ",
            phone = " 050",
            location = "Library  ",
            returned = true
        )
        assertEquals(item.copy(returned = true), typed.trimmed())
    }

    @Test
    fun isCompleteWhenEveryFieldHasText() {
        assertTrue(item.isComplete())
    }

    @Test
    fun isNotCompleteWhenAFieldIsEmptyOrOnlySpaces() {
        assertFalse(item.copy(title = "").isComplete())
        assertFalse(item.copy(id = "  ").isComplete())
        assertFalse(item.copy(phone = "").isComplete())
        assertFalse(item.copy(location = " ").isComplete())
    }
}
