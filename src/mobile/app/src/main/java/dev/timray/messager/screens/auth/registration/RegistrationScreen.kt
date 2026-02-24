package dev.timray.messager.screens.auth.registration

import android.annotation.SuppressLint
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
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.timray.messager.components.accounts.AuthLayout
import dev.timray.messager.components.accounts.EmailTextField
import dev.timray.messager.components.accounts.PasswordTextField
import dev.timray.messager.components.common.DataLoadingScreen
import dev.timray.messager.domains.accounts.RegistrationStage
import dev.timray.messager.navigation.PublicBackStackKey
import dev.timray.messager.navigation.SignInBackStackKey
import dev.timray.messager.navigation.destinations.PublicNavDestination
import dev.timray.messager.navigation.destinations.RegistrationNavDestination
import dev.timray.messager.navigation.destinations.SignInNavDestination

@SuppressLint("ComposableNaming")
@Composable
fun EntryProviderScope<NavKey>.registrationScreens() {
    entry<RegistrationNavDestination.Identity> { key ->
        val viewModel = hiltViewModel<RegistrationScreenViewModel>()
        val state = rememberRegistrationIdentityState()

        RegistrationLayout(key.stage) {
            EmailTextField(
                value = state.email,
                label = "Email",
                isError = state.hasEmailError,
                errorText = state.emailError,
                onChange = { value -> viewModel.updateEmailField(value) },
                onDone = {
                    viewModel.submit()
                },
                onNext = {
                    viewModel.submit()
                }
            )
        }

    }

    entry<RegistrationNavDestination.Password> { key ->
        val viewModel = hiltViewModel<RegistrationScreenViewModel>()
        val state = rememberRegistrationPasswordState()

        RegistrationLayout(key.stage) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                PasswordTextField(
                    value = state.password,
                    label = "Password",
                    isError = state.hasPasswordError,
                    errorText = state.passwordError,
                    onChange = { value -> viewModel.updatePassword(value) },
                )
                PasswordTextField(
                    value = state.repeatedPassword,
                    label = "Repeat password",
                    isError = !state.passwordsMatch,
                    errorText = state.repeatedPasswordError,
                    onChange = { value -> viewModel.updateRepeatedPassword(value) },
                    onDone = { viewModel.submit() }
                )
            }
        }
    }

    entry<RegistrationNavDestination.Verification> {
        Text("Please verify your email address.")
    }

    entry<RegistrationNavDestination.Notification> { key ->
        val viewModel = hiltViewModel<RegistrationScreenViewModel>()

        RegistrationLayout(key.stage) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Success", style = MaterialTheme.typography.displaySmall)
                        Text("Your account has been created.  Sign in to complete the onboarding process.")
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(modifier = Modifier.fillMaxWidth(), onClick = {
                            viewModel.navigator.navigate {
                                updateStack(SignInBackStackKey) { push(SignInNavDestination.Identity) }
                            }

                        }) {
                            Text("Sign in")
                        }
                        TextButton(modifier = Modifier.fillMaxWidth(), onClick = {
                            viewModel.navigator.navigate {
                                updateStack(PublicBackStackKey) { push(PublicNavDestination.Welcome) }
                            }
                        }) {
                            Text("Return home")
                        }
                    }
                }
            }
        }
    }
}
