package dev.timray.messager.screens.accounts.onboarding

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.sizeIn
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import dev.timray.messager.components.accounts.NameTextField
import dev.timray.messager.components.accounts.PhoneNumberTextField
import dev.timray.messager.model.account.OnboardingScreenState
import dev.timray.messager.model.account.OnboardingScreenViewModel
import dev.timray.messager.navigation.dsl.NavDestinationProviderScope
import dev.timray.messager.navigation.keys.AccountNavDestinationKey
import dev.timray.messager.navigation.keys.AccountNavEntryGroup
import dev.timray.messager.screens.auth.AuthLayout
import dev.timray.messager.ui.theme.MessageRTheme
import dev.timray.messager.utils.dateFormatter
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.format
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant

private val itemModifier = Modifier.sizeIn(maxWidth = 460.dp).fillMaxWidth()

fun NavDestinationProviderScope.onboardingScreen() {
    destination<AccountNavEntryGroup, AccountNavDestinationKey.OnboardingNavDestination> {
        layout { content ->
            val viewModel = hiltViewModel<OnboardingScreenViewModel>()

            AuthLayout(
                title = "Create profile",
                actions = {
                    Button(
                        modifier = itemModifier ,
                        onClick = { viewModel.submit() }
                    ) {
                        Text("Submit")
                    }
                }
            ) {
                content()
            }
        }

        entry {
            val viewModel = hiltViewModel<OnboardingScreenViewModel>()

            OnboardingScreen(viewModel)
        }
    }
}

@Composable
private fun OnboardingScreen(viewModel: OnboardingScreenViewModel) {
    val state by viewModel.state.collectAsState()

    OnboardingScreenForm(
        state = state,
        onGivenNameChange = { viewModel.updateGivenName(it) },
        onFamilyNameChange = { viewModel.updateFamilyName(it) },
        onDisplayNameChange = { viewModel.updateDisplayName(it) },
        onPhoneNumberChange = { viewModel.updatePhoneNumber(it) },
        onBirthdateChange = { viewModel.updateBirthdate(it) }
    )
}

@Composable
private fun OnboardingScreenForm(
    state: OnboardingScreenState,
    onGivenNameChange: (String) -> Unit = {},
    onFamilyNameChange: (String) -> Unit = {},
    onDisplayNameChange: (String) -> Unit = {},
    onPhoneNumberChange: (String) -> Unit = {},
    onBirthdateChange: (LocalDate) -> Unit = {},
) {

    NameTextField(
        modifier = itemModifier,
        label = "First name",
        value = state.givenName,
        isError = state.givenNameHasError,
        errorText = state.givenNameError,
        onChange = onGivenNameChange
    )

    NameTextField(
        modifier = itemModifier,
        label = "Last name",
        value = state.familyName,
        isError = state.familyNameHasError,
        errorText = state.familyNameError,
        onChange = onFamilyNameChange
    )

    NameTextField(
        modifier = itemModifier,
        label = "Display name",
        value = state.displayName,
        isError = state.displayNameHasError,
        errorText = state.displayNameError,
        onChange = onDisplayNameChange
    )

    PhoneNumberTextField(
        modifier = itemModifier,
        label = "Phone number",
        value = state.phoneNumber,
        onChange = onPhoneNumberChange
    )

    DatePickerInput(
        modifier = itemModifier,
        label = "Birthdate",
        date = state.birthdate,
        onChange = onBirthdateChange
    )
}

object AllowedDateRange : SelectableDates {
    override fun isSelectableDate(utcTimeMillis: Long): Boolean {
        val selectedDate = Instant.fromEpochMilliseconds(utcTimeMillis)
            .toLocalDateTime(TimeZone.currentSystemDefault())
        val currentDate = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
        val maxAllowedYear = currentDate.year - 18

        return selectedDate.year < maxAllowedYear
                || (selectedDate.year == maxAllowedYear
                && (selectedDate.month < currentDate.month
                || (
                selectedDate.month == currentDate.month
                        && selectedDate.day <= currentDate.day
                )
                )
                )
    }

    override fun isSelectableYear(year: Int): Boolean {
        val firstPermittedYear =
            Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).year

        return year <= firstPermittedYear
    }
}


val initialDate = LocalDate(2000, 1, 1)
val initialDateMillis = initialDate
    .atStartOfDayIn(TimeZone.currentSystemDefault())
    .toEpochMilliseconds()
val initialFormattedDate = initialDate.format(dateFormatter)

@Composable
fun DatePickerInput(
    label: String,
    modifier: Modifier = Modifier,
    date: LocalDate?,
    onChange: (LocalDate) -> Unit
) {
    val datePickerState = rememberDatePickerState(
        selectableDates = AllowedDateRange,
        initialSelectedDateMillis = initialDateMillis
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
    )

    if (dialogIsOpen) {
        DatePickerDialog(
            onDismissRequest = { dialogIsOpen = false },
            confirmButton = {
                Button(onClick = {
                    val selectedDate = datePickerState.selectedDateMillis.let {
                        if (it !== null)
                            Instant.fromEpochMilliseconds(it).toLocalDateTime(
                                TimeZone.currentSystemDefault()
                            ).date
                        else initialDate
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
            }
        ) {
            DatePicker(datePickerState)
        }
    }
}


@Preview
@Composable
private fun Preview() {
    MessageRTheme() {
        AuthLayout(
            title = "Create profile",
            actions = {
                Button(onClick = { }) {
                    Text("Submit")
                }
            }
        ) {
            OnboardingScreenForm(state = OnboardingScreenState())
        }
    }
}