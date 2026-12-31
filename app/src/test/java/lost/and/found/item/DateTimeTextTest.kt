package lost.and.found.item

import java.time.LocalDate
import java.time.LocalTime
import java.util.TimeZone
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test

class DateTimeTextTest {

    private val date = LocalDate.of(2026, 3, 5)
    private val zoneOfThisComputer = TimeZone.getDefault()

    @After
    fun restoreTheTimeZone() {
        TimeZone.setDefault(zoneOfThisComputer)
    }

    @Test
    fun theDateIsShownDayFirst() {
        assertEquals("05/03/2026", date.toText())
    }

    @Test
    fun theTimeIsShownWithAmAndPm() {
        assertEquals("10:15 AM", LocalTime.of(10, 15).toText())
        assertEquals("09:05 PM", LocalTime.of(21, 5).toText())
        assertEquals("12:00 AM", LocalTime.of(0, 0).toText())
    }

    // New York is behind UTC and Jerusalem is ahead of it. A wrong conversion moves the day in one of them.
    @Test
    fun aPickedDateIsTheSameDayInEveryTimeZone() {
        val midnightUtc = 1_772_668_800_000 // 5 March 2026, 00:00 in UTC, as the picker sends it.
        for (zone in listOf("America/New_York", "Asia/Jerusalem")) {
            TimeZone.setDefault(TimeZone.getTimeZone(zone))
            assertEquals(date, utcMillisToDate(midnightUtc))
            assertEquals(midnightUtc, date.toUtcMillis())
        }
    }
}
