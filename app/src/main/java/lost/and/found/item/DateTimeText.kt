package lost.and.found.item

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

// How a date and a time look on the screens, and how the date picker counts them.

// English on every phone, like the rest of the app. Otherwise AM could appear in another language.
private val dateFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.ENGLISH)
private val timeFormat = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH)

// 05/03/2026, day first.
fun LocalDate.toText(): String = format(dateFormat)

// 10:15 AM
fun LocalTime.toText(): String = format(timeFormat)

// The date picker works with milliseconds in UTC. With the phone's own time zone
// the date could move by a day.
fun LocalDate.toUtcMillis(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

fun utcMillisToDate(millis: Long): LocalDate =
    Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
