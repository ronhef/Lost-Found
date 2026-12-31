package lost.and.found.model

import java.time.LocalDate
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ItemTest {
    private val item = Item(
        title = "Black backpack", id = "LF-1", phone = "050", location = "Library",
        date = LocalDate.of(2026, 3, 5), time = LocalTime.of(10, 15)
    )

    @Test
    fun trimmedRemovesSpacesAtTheEndsOnly() {
        val typed = Item(
            title = " Black backpack ",
            id = "LF-1 ",
            phone = " 050",
            location = "Library  ",
            returned = true,
            date = LocalDate.of(2026, 3, 5),
            time = LocalTime.of(10, 15)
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
