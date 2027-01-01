package lost.and.found.item

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.TimePickerDialogDefaults
import androidx.compose.material3.TimePickerDisplayMode
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import java.time.LocalDate
import java.time.LocalTime
import lost.and.found.R

// The date field. A tap opens the date picker.
@Composable
fun DateField(date: LocalDate?, error: String?, onDateChange: (LocalDate) -> Unit) {
    // Only the drawing needs to know if the picker is open, so it stays here (lecture 7, slide 28).
    var pickerOpen by rememberSaveable { mutableStateOf(false) }

    PickerField(
        label = stringResource(R.string.date),
        icon = R.drawable.ic_date,
        value = date?.toText() ?: "",
        error = error,
        onClick = { pickerOpen = true }
    )
    if (pickerOpen) {
        DateDialog(
            date = date,
            onPick = { picked ->
                onDateChange(picked)
                pickerOpen = false
            },
            onClose = { pickerOpen = false }
        )
    }
}

// The time field. A tap opens the time picker.
@Composable
fun TimeField(time: LocalTime?, error: String?, onTimeChange: (LocalTime) -> Unit) {
    var pickerOpen by rememberSaveable { mutableStateOf(false) }

    PickerField(
        label = stringResource(R.string.time),
        icon = R.drawable.ic_time,
        value = time?.toText() ?: "",
        error = error,
        onClick = { pickerOpen = true }
    )
    if (pickerOpen) {
        TimeDialog(
            time = time,
            onPick = { picked ->
                onTimeChange(picked)
                pickerOpen = false
            },
            onClose = { pickerOpen = false }
        )
    }
}

// onClose is Cancel, Back or a tap outside: the old date stays.
@OptIn(ExperimentalMaterial3Api::class) // The pickers are still marked experimental.
@Composable
private fun DateDialog(date: LocalDate?, onPick: (LocalDate) -> Unit, onClose: () -> Unit) {
    val state = rememberDatePickerState(initialSelectedDateMillis = date?.toUtcMillis())
    val millis = state.selectedDateMillis // null while no day is selected.
    DatePickerDialog(
        onDismissRequest = onClose,
        confirmButton = {
            TextButton(
                onClick = { if (millis != null) onPick(utcMillisToDate(millis)) },
                enabled = millis != null
            ) {
                Text(stringResource(R.string.ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onClose) { Text(stringResource(R.string.cancel)) }
        }
    ) {
        // On a short screen the calendar scrolls. Without this it is drawn over the buttons.
        DatePicker(state = state, modifier = Modifier.verticalScroll(rememberScrollState()))
    }
}

// Starts at the time that was picked before, or at the time now.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimeDialog(time: LocalTime?, onPick: (LocalTime) -> Unit, onClose: () -> Unit) {
    val start = time ?: LocalTime.now()
    val state = rememberTimePickerState(
        initialHour = start.hour,
        initialMinute = start.minute,
        is24Hour = false // The app shows AM and PM.
    )
    TimePickerDialog(
        onDismissRequest = onClose,
        title = { TimePickerDialogDefaults.Title(displayMode = TimePickerDisplayMode.Picker) },
        confirmButton = {
            TextButton(onClick = { onPick(LocalTime.of(state.hour, state.minute)) }) {
                Text(stringResource(R.string.ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onClose) { Text(stringResource(R.string.cancel)) }
        }
    ) {
        TimePicker(state = state)
    }
}
