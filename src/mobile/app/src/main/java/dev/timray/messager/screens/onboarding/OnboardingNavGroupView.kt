package dev.timray.messager.screens.onboarding

import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import dev.timray.messager.layout.AuthContentLayout
import dev.timray.messager.layout.AuthLayout
import dev.timray.messager.navigation.AccountOnboardingScreensKey
import dev.timray.messager.navigation.AppGroupKey
import dev.timray.messager.navigation.DestinationNavKey
import dev.timray.messager.navigation.localViewModel
import dev.timray.messager.screens.ScreenView
import dev.timray.messager.utils.dateFormatter
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.format
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<ScreenView<AppGroupKey>>())
class OnboardingNavGroupView : ScreenView<AppGroupKey> {
    override val entryProvider: EntryProviderScope<DestinationNavKey<AppGroupKey>>.() -> Unit = {
        entry(AccountOnboardingScreensKey) { key ->
            val viewModel = localViewModel<AppGroupKey, OnboardingScreenViewModel>(key)
            val state by viewModel.state.collectAsStateWithLifecycle()
            AuthLayout {
                AuthContentLayout(
                    title = "Onboarding",
                    actions = {
                        Button(
                            enabled = state.isValid,
                            onClick = {
                                viewModel.handle(OnboardingScreenIntent.Submit)
                            },
                        ) {
                            Text("Submit")
                        }
                    },
                ) {
                    OnboardingScreenForm(
                        state = state,
                        onGivenNameChange = { value ->
                            viewModel.handle(OnboardingScreenIntent.UpdateGivenName(value))
                        },
                        onFamilyNameChange = { value ->
                            viewModel.handle(OnboardingScreenIntent.UpdateFamilyName(value))
                        },
                        onDisplayNameChange = { value ->
                            viewModel.handle(OnboardingScreenIntent.UpdateDisplayName(value))
                        },
                        onPhoneNumberChange = { value ->
                            viewModel.handle(OnboardingScreenIntent.UpdatePhoneNumber(value))
                        },
                        onBirthdateChange = { value ->
                            viewModel.handle(OnboardingScreenIntent.UpdateBirthdate(value))
                        },
                        onDone = {
                            viewModel.handle(OnboardingScreenIntent.Submit)
                        },
                    )
                }
            }
        }
    }
}

object AllowedDateRange : SelectableDates {
    override fun isSelectableDate(utcTimeMillis: Long): Boolean {
        val selectedDate =
            Instant
                .fromEpochMilliseconds(utcTimeMillis)
                .toLocalDateTime(TimeZone.currentSystemDefault())
        val currentDate =
            Clock.System
                .now()
                .toLocalDateTime(TimeZone.currentSystemDefault())
                .date
        val maxAllowedYear = currentDate.year - 18

        return selectedDate.year < maxAllowedYear ||
            (
                selectedDate.year == maxAllowedYear &&
                    (
                        selectedDate.month < currentDate.month ||
                            (
                                selectedDate.month == currentDate.month &&
                                    selectedDate.day <= currentDate.day
                            )
                    )
            )
    }

    override fun isSelectableYear(year: Int): Boolean {
        val firstPermittedYear =
            Clock.System
                .now()
                .toLocalDateTime(TimeZone.currentSystemDefault())
                .year

        return year <= firstPermittedYear
    }
}

val initialDate = LocalDate(2000, 1, 1)
val initialDateMillis =
    initialDate
        .atStartOfDayIn(TimeZone.currentSystemDefault())
        .toEpochMilliseconds()
val initialFormattedDate = initialDate.format(dateFormatter)

@Composable
fun DatePickerInput(
    label: String,
    modifier: Modifier = Modifier,
    onChange: (LocalDate) -> Unit,
    enableDone: Boolean = false,
    onDone: (() -> Unit)? = null,
    date: LocalDate?,
) {
    val imeAction =
        when {
            enableDone && onDone != null -> ImeAction.None
            else -> ImeAction.None
        }

    val datePickerState =
        rememberDatePickerState(
            selectableDates = AllowedDateRange,
            initialSelectedDateMillis = initialDateMillis,
        )
    var dialogIsOpen by remember { mutableStateOf(false) }
    val dateText = date?.format(dateFormatter) ?: initialFormattedDate

    OutlinedTextField(
        modifier = modifier,
        label = { Text(label) },
        value = TextFieldValue(text = dateText, selection = TextRange.Zero),
        onValueChange = {
            val updatedDate = LocalDate.parse(it.text, dateFormatter)
            onChange(updatedDate)
        },
        trailingIcon = {
            IconButton(onClick = {
                dialogIsOpen = true
            }) {
                Icon(imageVector = Icons.Filled.CalendarMonth, contentDescription = "Select date")
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = imeAction),
        keyboardActions =
            KeyboardActions(
                onDone = {
                    onDone?.invoke()
                },
            ),
    )

    if (dialogIsOpen) {
        DatePickerDialog(
            onDismissRequest = { dialogIsOpen = false },
            confirmButton = {
                Button(onClick = {
                    val selectedDate =
                        datePickerState.selectedDateMillis.let {
                            if (it !== null) {
                                Instant
                                    .fromEpochMilliseconds(it)
                                    .toLocalDateTime(
                                        TimeZone.currentSystemDefault(),
                                    ).date
                            } else {
                                initialDate
                            }
                        }
                    onChange(selectedDate)
                    dialogIsOpen = false
                }) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { dialogIsOpen = false }) {
                    Text("Cancel")
                }
            },
        ) {
            DatePicker(datePickerState)
        }
    }
}
