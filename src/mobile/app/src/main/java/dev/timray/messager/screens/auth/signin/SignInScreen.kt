package dev.timray.messager.screens.auth.signin

import android.annotation.SuppressLint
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
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.timray.messager.components.accounts.AuthLayout
import dev.timray.messager.components.accounts.EmailTextField
import dev.timray.messager.components.accounts.PasswordTextField
import dev.timray.messager.domains.accounts.SignInStage
import dev.timray.messager.navigation.SignInBackStackKey
import dev.timray.messager.navigation.destinations.SignInNavDestination
import dev.timray.messager.screens.auth.AuthScreen

@SuppressLint("ComposableNaming")
@Composable
fun EntryProviderScope<NavKey>.signInScreens() {
    entry<SignInNavDestination.Identity> {key ->
        val state = rememberSignInIdentityState()
        val viewModel = hiltViewModel<SignInScreenViewModel>()

        SignInLayout(key.stage) {
            EmailTextField(
                label = "Email",
                value = state.email,
                isError = state.isError,
                errorText = state.errorMessage,
                onChange = { viewModel.updateEmail(it) }
            )
        }
    }

    entry<SignInNavDestination.Password> {key ->
        val state = rememberSignInPasswordState()
        val viewModel = hiltViewModel<SignInScreenViewModel>()

        SignInLayout(key.stage) {
            PasswordTextField(
                label = "Password",
                value = state.password,
                isError = state.isError,
                errorText = state.passwordError,
                onChange = { viewModel.updatePassword(it) }
            )
        }
    }
}


/*@Composable
fun SignInScreen(stage: SignInStage) {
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
                        viewModel.navigator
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
                    viewModel.navigator.navigate {
                        updateStack(SignInBackStackKey) {
                            pop()
                        }
                    }
                }) {
                    Text("Back")
                }

                Button(onClick = {
                    viewModel.submit()
                }) {
                    Text("Submit")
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
}*/

