package dev.timray.messager.screens.auth.signin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import dev.timray.messager.components.accounts.AuthLayout
import dev.timray.messager.components.accounts.EmailTextField
import dev.timray.messager.components.accounts.PasswordTextField
import dev.timray.messager.domains.accounts.SignInStage
import dev.timray.messager.navigation.BackstackAction
import dev.timray.messager.navigation.Screen
import dev.timray.messager.screens.auth.AuthScreen

data class SignInIdentityState(
    val email: String,
    val emailError: String?,
    val errorMessage: String?
) {
    val isError get() = emailError != null
}

data class SignInPasswordState(
    val password: String,
    val passwordError: String?,
    val errorMessage: String?
) {
    val isError get() = passwordError != null
}

@Composable
fun AuthScreen.SignIn.Content() {
    val viewModel = hiltViewModel<SignInScreenViewModel>()
    val state by viewModel.state.collectAsState()

    val identityState by remember {
        derivedStateOf {
            SignInIdentityState(
                email = state.email,
                emailError = state.emailError,
                errorMessage = state.errorMessage,
            )
        }
    }

    val passwordState by remember {
        derivedStateOf {
            SignInPasswordState(
                password = state.password,
                passwordError = state.passwordError,
                errorMessage = state.errorMessage
            )
        }
    }

    AuthLayout(title = "Sign in", subtitle = stage.name, actions = {
        when (stage) {
            SignInStage.Identity -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                    TextButton(onClick = {
                        viewModel.navigator.navigate(BackstackAction.Push(Screen.Auth(AuthScreen.Register())))
                    }) {
                        Text("Register")
                    }
                    Button(onClick = {
                        viewModel.submit()
                    }) {
                        Text("Continue")
                    }
                }
            }

            SignInStage.Password -> {
                FilledTonalButton(onClick = {
                    viewModel.navigator.navigate(BackstackAction.Pop)
                }) {
                    Text("Back")
                }

                Button(onClick = {
                    viewModel.submit()
                }) {
                    Text("Back")
                }
            }
        }
    }) {
        when (stage) {
            SignInStage.Identity -> IdentityScreen(
                state = identityState,
                onChange = { viewModel.updateEmail(it) }
            )

            SignInStage.Password -> PasswordScreen(
                state = passwordState,
                onChange = { viewModel.updatePassword(it) }
            )
        }
    }
}

@Composable
private fun IdentityScreen(
    state: SignInIdentityState,
    onChange: (String) -> Unit
) {
    EmailTextField(
        label = "Email",
        value = state.email,
        isError = state.isError,
        errorText = state.errorMessage,
        onChange = onChange
    )
}

@Composable
private fun PasswordScreen(state: SignInPasswordState, onChange: (String) -> Unit) {
    PasswordTextField(
        label = "Password",
        value = state.password,
        isError = state.isError,
        errorText = state.passwordError,
        onChange = onChange
    )
}


