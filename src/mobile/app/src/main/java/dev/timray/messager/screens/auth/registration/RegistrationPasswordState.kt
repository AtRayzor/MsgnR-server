package dev.timray.messager.screens.auth.registration

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

data class RegistrationPasswordState(
    val password: String?,
    val passwordError: String?,
    val repeatedPassword: String?,
    val repeatedPasswordError: String?,
    val hasPasswordError: Boolean,
    val hasUppercase: Boolean = false,
    val hasLowerCase: Boolean = false,
    val hasDigit: Boolean = false,
    val hasSpecialChar: Boolean = false,
    val hasValidLength: Boolean = false,
    val hasNoInvalidChars: Boolean = false,
    val passwordsMatch: Boolean = false,
    val isValid: Boolean = false
)


@Composable
fun rememberRegistrationPasswordState(): RegistrationPasswordState {
    val viewModel = hiltViewModel<RegistrationScreenViewModel>()
    val state by viewModel.state.collectAsState()

    val passwordState by remember {
        derivedStateOf {
            RegistrationPasswordState(
                password = state.password,
                passwordError = state.passwordError,
                repeatedPassword = state.repeatedPassword,
                repeatedPasswordError = state.repeatedPasswordError,
                hasPasswordError = state.hasPasswordError,
                hasUppercase = state.validationState.hasUppercase,
                hasLowerCase = state.validationState.hasLowerCase,
                hasDigit = state.validationState.hasDigit,
                hasSpecialChar = state.validationState.hasSpecialChar,
                hasNoInvalidChars = state.validationState.hasNoInvalidChars,
                hasValidLength = state.validationState.hasValidLength,
                passwordsMatch = state.validationState.passwordsMatch
            )
        }
    }

    return passwordState
}