package dev.timray.messager.screens.onboarding

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.timray.messager.components.accounts.NameTextField
import dev.timray.messager.components.accounts.PhoneNumberTextField
import kotlinx.datetime.LocalDate

private val itemModifier = Modifier.sizeIn(maxWidth = 460.dp).fillMaxWidth()

@Composable
fun OnboardingScreenForm(
    state: OnboardingScreenState,
    onGivenNameChange: (String) -> Unit = {},
    onFamilyNameChange: (String) -> Unit = {},
    onDisplayNameChange: (String) -> Unit = {},
    onPhoneNumberChange: (String) -> Unit = {},
    onBirthdateChange: (LocalDate) -> Unit = {},
    onDone: (() -> Unit)? = null,
) {
    NameTextField(
        modifier = itemModifier,
        label = "First name",
        value = state.givenName,
        isError = state.givenNameHasError,
        errorText = state.givenNameError,
        onChange = onGivenNameChange,
    )

    NameTextField(
        modifier = itemModifier,
        label = "Last name",
        value = state.familyName,
        isError = state.familyNameHasError,
        errorText = state.familyNameError,
        onChange = onFamilyNameChange,
    )

    NameTextField(
        modifier = itemModifier,
        label = "Display name",
        value = state.displayName,
        isError = state.displayNameHasError,
        errorText = state.displayNameError,
        onChange = onDisplayNameChange,
    )

    PhoneNumberTextField(
        modifier = itemModifier,
        label = "Phone number",
        value = state.phoneNumber,
        onChange = onPhoneNumberChange,
    )

    DatePickerInput(
        modifier = itemModifier,
        label = "Birthdate",
        date = state.birthdate,
        onChange = onBirthdateChange,
        onDone = onDone,
        enableDone = state.isValid,
    )
}
