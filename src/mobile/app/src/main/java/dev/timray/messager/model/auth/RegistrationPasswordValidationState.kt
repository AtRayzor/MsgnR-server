package dev.timray.messager.model.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

data class PasswordValidationState(
    val hasUppercase: Boolean = false,
    val hasLowerCase: Boolean = false,
    val hasDigit: Boolean = false,
    val hasSpecialChar: Boolean = false,
    val hasValidLength: Boolean = false,
    val hasNoInvalidChars: Boolean = false,
    val passwordsMatch: Boolean = false
) {
    val isValid =
        hasUppercase && hasLowerCase && hasDigit && hasSpecialChar && hasValidLength && hasNoInvalidChars && passwordsMatch
}

data class RegistrationIdentityState(
    val email: String?,
    val emailError: String?,
    val hasEmailError: Boolean
)

@Composable
fun rememberRegistrationIdentityState(): RegistrationIdentityState {
    val viewModel = hiltViewModel<RegistrationScreenViewModel>()
    val state by viewModel.state.collectAsState()

    val identityState by remember {
        derivedStateOf {
            RegistrationIdentityState(
                email = state.email,
                emailError = state.emailError,
                hasEmailError = state.hasEmailError
            )
        }
    }

    return identityState
}