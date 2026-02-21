package dev.timray.messager.screens.auth.registration

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActionScope
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import dev.timray.messager.components.accounts.AuthLayout
import dev.timray.messager.components.accounts.EmailTextField
import dev.timray.messager.components.accounts.PasswordTextField
import dev.timray.messager.components.common.DataLoadingScreen
import dev.timray.messager.domains.accounts.RegistrationStage
import dev.timray.messager.screens.auth.AuthScreen


@Composable
fun AuthScreen.Register.Content() {
    val viewModel: RegistrationScreenViewModel = hiltViewModel()
    val state by viewModel.state.collectAsState()
    val identityState by remember {
        derivedStateOf {
            IdentityState(
                email = state.email,
                emailError = state.emailError,
                hasEmailError = state.hasEmailError
            )
        }
    }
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

    AuthLayout(
        title = "Register",
        subtitle = stage.name,
        actions = {
            when (stage) {
                RegistrationStage.Identity -> Button(onClick = {
                    viewModel.submit()
                }) { Text("Continue") }

                RegistrationStage.Password -> Button(onClick = {
                    viewModel.submit()
                }) { Text("Submit") }

                RegistrationStage.Verification -> {
                }

                RegistrationStage.Notification -> {}
            }
        }
    ) {
        when (stage) {
            RegistrationStage.Identity -> IdentityScreen(
                identityState,
                updateEmailField = { input -> viewModel.updateEmailField(input) },
                submit = {
                    viewModel.submit()
                }
            )

            RegistrationStage.Password -> PasswordScreen(
                state = passwordState,
                updatePassword = { input -> viewModel.updatePassword(input) },
                updateRepeatPassword = { input -> viewModel.updateRepeatedPassword(input) },
                submit = {
                    viewModel.submit()
                }
            )

            RegistrationStage.Verification -> DataLoadingScreen()
            RegistrationStage.Notification -> NotificationScreen(navigate = { option ->
                viewModel.handleRegistrationSuccess(option)
            }
            )
        }
    }
}

@Composable
private fun IdentityScreen(
    state: IdentityState,
    updateEmailField: (String) -> Unit,
    submit: KeyboardActionScope.() -> Unit
) {

    EmailTextField(
        value = state.email,
        label = "Email",
        isError = state.hasEmailError,
        errorText = state.emailError,
        onChange = { value -> updateEmailField(value) },
        onDone = {
            submit()
        },
        onNext = {
            submit()
        }
    )
}

@Composable
private fun PasswordScreen(
    state: RegistrationPasswordState,
    updatePassword: (String) -> Unit,
    updateRepeatPassword: (String) -> Unit,
    submit: KeyboardActionScope.() -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        PasswordTextField(
            value = state.password,
            label = "Password",
            isError = state.hasPasswordError,
            errorText = state.passwordError,
            onChange = { value -> updatePassword(value) },
        )
        PasswordTextField(
            value = state.repeatedPassword,
            label = "Repeat password",
            isError = !state.passwordsMatch,
            errorText = state.repeatedPasswordError,
            onChange = { value -> updateRepeatPassword(value) },
            onDone = submit
        )
    }
}

@Composable
private fun NotificationScreen(navigate: (RegistrationPostSuccessNavOptions) -> Unit) {
    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Success", style = MaterialTheme.typography.displaySmall)
                Text("Your account has been created.  Sign in to complete the onboarding process.")
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(modifier = Modifier.fillMaxWidth(), onClick = {
                    navigate(RegistrationPostSuccessNavOptions.SignIn)
                }) {
                    Text("Sign in")
                }
                TextButton(modifier = Modifier.fillMaxWidth(), onClick = {
                    navigate(
                        RegistrationPostSuccessNavOptions.Welcome
                    )
                }) {
                    Text("Return home")
                }
            }
        }
    }
}
